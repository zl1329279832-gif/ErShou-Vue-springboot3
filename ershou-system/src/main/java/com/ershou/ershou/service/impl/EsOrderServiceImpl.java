package com.ershou.ershou.service.impl;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ershou.common.exception.ServiceException;
import com.ershou.common.utils.uuid.IdUtils;
import com.ershou.ershou.constant.ErshouConstants;
import com.ershou.ershou.domain.EsGoods;
import com.ershou.ershou.domain.EsOrder;
import com.ershou.ershou.domain.EsPayRecord;
import com.ershou.ershou.mapper.EsGoodsMapper;
import com.ershou.ershou.mapper.EsOrderMapper;
import com.ershou.ershou.mapper.EsPayRecordMapper;
import com.ershou.ershou.service.IEsOrderService;

@Service
public class EsOrderServiceImpl implements IEsOrderService
{
    private static final int PAY_DEADLINE_MINUTES = 30;

    @Autowired
    private EsOrderMapper orderMapper;

    @Autowired
    private EsGoodsMapper goodsMapper;

    @Autowired
    private EsPayRecordMapper payRecordMapper;

    @Override
    public EsOrder selectById(Long orderId)
    {
        return orderMapper.selectEsOrderById(orderId);
    }

    @Override
    public EsOrder selectByIdForUser(Long orderId, Long userId, boolean admin)
    {
        EsOrder o = orderMapper.selectEsOrderById(orderId);
        if (o == null)
        {
            return null;
        }
        if (!admin && !o.getBuyerId().equals(userId) && !o.getSellerId().equals(userId))
        {
            throw new ServiceException("无权查看该订单");
        }
        return o;
    }

    @Override
    public EsOrder selectByOrderNo(String orderNo)
    {
        return orderMapper.selectEsOrderByOrderNo(orderNo);
    }

    @Override
    public List<EsOrder> selectMyBuy(Long buyerId, EsOrder query)
    {
        return orderMapper.selectMyBuyOrders(buyerId, query);
    }

    @Override
    public List<EsOrder> selectMySell(Long sellerId, EsOrder query)
    {
        return orderMapper.selectMySellOrders(sellerId, query);
    }

    @Override
    public List<EsOrder> selectAdminList(EsOrder query)
    {
        return orderMapper.selectAdminOrderList(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EsOrder createOrder(Long goodsId, Long buyerId)
    {
        EsGoods goods = goodsMapper.selectEsGoodsByIdForUpdate(goodsId);
        if (goods == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(goods.getDelFlag()))
        {
            throw new ServiceException("商品不存在");
        }
        if (goods.getSellerUserId().equals(buyerId))
        {
            throw new ServiceException("不能购买自己的商品");
        }
        if (!ErshouConstants.GOODS_AUDIT_PASS.equals(goods.getAuditStatus()))
        {
            throw new ServiceException("商品不可购买");
        }
        if (!ErshouConstants.GOODS_SALE_ON.equals(goods.getSaleStatus()))
        {
            throw new ServiceException("商品未在售");
        }
        if (goods.getStock() == null || goods.getStock() < 1)
        {
            throw new ServiceException("库存不足");
        }
        int activeOrderCount = orderMapper.countPendingOrderByGoodsId(goodsId);
        if (activeOrderCount > 0)
        {
            throw new ServiceException("该商品已有进行中的订单");
        }
        EsOrder order = new EsOrder();
        order.setOrderNo("ES" + IdUtils.fastSimpleUUID());
        order.setGoodsId(goodsId);
        order.setBuyerId(buyerId);
        order.setSellerId(goods.getSellerUserId());
        order.setTotalAmount(goods.getPrice());
        order.setOrderStatus(ErshouConstants.ORDER_STATUS_PENDING_PAY);
        order.setPayStatus(ErshouConstants.PAY_STATUS_UNPAID);
        order.setPayChannel("");
        order.setPayDeadline(Date.from(Instant.now().plus(PAY_DEADLINE_MINUTES, ChronoUnit.MINUTES)));
        orderMapper.insertEsOrder(order);
        int locked = goodsMapper.lockGoodsForOrder(goodsId);
        if (locked == 0)
        {
            throw new ServiceException("商品已被购买或锁定");
        }
        return orderMapper.selectEsOrderById(order.getOrderId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelOrder(Long orderId, Long buyerId)
    {
        EsOrder o = orderMapper.selectEsOrderById(orderId);
        if (o == null)
        {
            throw new ServiceException("订单不存在");
        }
        if (!o.getBuyerId().equals(buyerId))
        {
            throw new ServiceException("无权操作");
        }
        if (!ErshouConstants.ORDER_STATUS_PENDING_PAY.equals(o.getOrderStatus()))
        {
            throw new ServiceException("仅待支付订单可取消");
        }
        int rows = orderMapper.updateEsOrderCancel(orderId, buyerId);
        if (rows > 0)
        {
            goodsMapper.unlockGoodsAfterOrderCancel(o.getGoodsId());
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int confirmComplete(Long orderId, Long buyerId)
    {
        EsOrder o = orderMapper.selectEsOrderById(orderId);
        if (o == null)
        {
            throw new ServiceException("订单不存在");
        }
        if (!o.getBuyerId().equals(buyerId))
        {
            throw new ServiceException("仅买家可确认完成");
        }
        if (!ErshouConstants.ORDER_STATUS_TRADING.equals(o.getOrderStatus()))
        {
            throw new ServiceException("订单状态不允许此操作");
        }
        int rows = orderMapper.updateEsOrderComplete(orderId, buyerId);
        if (rows > 0)
        {
            goodsMapper.updateEsGoodsSaleStatus(o.getGoodsId(), ErshouConstants.GOODS_SALE_SOLD);
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyPaySuccess(String orderNo, String tradeNo, BigDecimal totalAmount)
    {
        EsOrder order = orderMapper.selectEsOrderByOrderNo(orderNo);
        if (order == null)
        {
            return false;
        }
        if (ErshouConstants.PAY_STATUS_PAID.equals(order.getPayStatus()))
        {
            return true;
        }
        if (order.getTotalAmount().compareTo(totalAmount) != 0)
        {
            throw new ServiceException("支付金额与订单不一致");
        }
        if (payRecordMapper.selectByOrderIdAndTradeNo(order.getOrderId(), tradeNo) != null)
        {
            return true;
        }
        int updated = orderMapper.updateEsOrderPaySuccess(order.getOrderId(), "alipay");
        if (updated == 0)
        {
            EsOrder again = orderMapper.selectEsOrderByOrderNo(orderNo);
            return again != null && ErshouConstants.PAY_STATUS_PAID.equals(again.getPayStatus());
        }
        goodsMapper.updateGoodsToTrading(order.getGoodsId());
        Date now = new Date();
        EsPayRecord rec = new EsPayRecord();
        rec.setOrderId(order.getOrderId());
        rec.setOrderNo(order.getOrderNo());
        rec.setAmount(order.getTotalAmount());
        rec.setPayChannel("alipay");
        rec.setPayStatus(ErshouConstants.RECORD_STATUS_SUCCESS);
        rec.setTradeNo(tradeNo);
        rec.setPayTime(now);
        payRecordMapper.insertEsPayRecord(rec);
        return true;
    }
}