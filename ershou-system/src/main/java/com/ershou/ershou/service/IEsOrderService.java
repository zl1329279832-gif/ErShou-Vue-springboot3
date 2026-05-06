package com.ershou.ershou.service;

import java.math.BigDecimal;
import java.util.List;
import com.ershou.ershou.domain.EsOrder;

public interface IEsOrderService
{
    EsOrder selectById(Long orderId);

    EsOrder selectByIdForUser(Long orderId, Long userId, boolean admin);

    EsOrder selectByOrderNo(String orderNo);

    List<EsOrder> selectMyBuy(Long buyerId, EsOrder query);

    List<EsOrder> selectMySell(Long sellerId, EsOrder query);

    List<EsOrder> selectAdminList(EsOrder query);

    EsOrder createOrder(Long goodsId, Long buyerId);

    int cancelOrder(Long orderId, Long buyerId);

    int confirmComplete(Long orderId, Long buyerId);

    /**
     * 支付宝异步通知幂等更新：已支付则返回 true。
     *
     * @param orderNo 商户订单号
     * @param tradeNo 支付宝交易号
     * @param totalAmount 支付金额（与订单一致）
     */
    boolean applyPaySuccess(String orderNo, String tradeNo, BigDecimal totalAmount);
}