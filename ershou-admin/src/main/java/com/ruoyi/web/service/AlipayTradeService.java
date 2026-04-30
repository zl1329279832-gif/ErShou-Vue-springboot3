package com.ruoyi.web.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.ershou.constant.ErshouConstants;
import com.ruoyi.ershou.domain.EsGoods;
import com.ruoyi.ershou.domain.EsOrder;
import com.ruoyi.ershou.service.IEsGoodsService;
import com.ruoyi.ershou.service.IEsOrderService;
import com.ruoyi.web.config.properties.AlipayProperties;

/**
 * 支付宝电脑网站支付（沙箱）
 */
@Service
public class AlipayTradeService
{
    private static final Logger log = LoggerFactory.getLogger(AlipayTradeService.class);

    @Autowired
    private AlipayProperties alipayProperties;

    @Autowired
    private IEsOrderService orderService;

    @Autowired
    private IEsGoodsService goodsService;

    public String buildPagePayHtml(Long orderId, Long buyerId)
    {
        if (!alipayProperties.isEnabled() || StringUtils.isEmpty(alipayProperties.getAppId())
            || StringUtils.isEmpty(alipayProperties.getPrivateKey()) || StringUtils.isEmpty(alipayProperties.getPublicKey()))
        {
            throw new ServiceException("支付宝沙箱未启用或未配置完整（见 application.yml 中 alipay.*）");
        }
        EsOrder order = orderService.selectByIdForUser(orderId, buyerId, false);
        if (order == null)
        {
            throw new ServiceException("订单不存在");
        }
        if (!ErshouConstants.ORDER_STATUS_PENDING_PAY.equals(order.getOrderStatus()))
        {
            throw new ServiceException("订单非待支付状态");
        }
        if (ErshouConstants.PAY_STATUS_PAID.equals(order.getPayStatus()))
        {
            throw new ServiceException("订单已支付");
        }
        EsGoods goods = goodsService.selectById(order.getGoodsId());
        if (goods == null || !ErshouConstants.GOODS_SALE_ON.equals(goods.getSaleStatus()))
        {
            throw new ServiceException("商品未在售，无法发起支付");
        }
        try
        {
            DefaultAlipayClient client = new DefaultAlipayClient(
                alipayProperties.getServerUrl(),
                alipayProperties.getAppId(),
                alipayProperties.getPrivateKey(),
                alipayProperties.getFormat(),
                alipayProperties.getCharset(),
                alipayProperties.getPublicKey(),
                alipayProperties.getSignType());
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setNotifyUrl(alipayProperties.getNotifyUrl());
            request.setReturnUrl(alipayProperties.getReturnUrl());
            JSONObject biz = new JSONObject();
            biz.put("out_trade_no", order.getOrderNo());
            biz.put("total_amount", order.getTotalAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
            String subject = goods.getTitle();
            if (subject != null && subject.length() > 120)
            {
                subject = subject.substring(0, 120);
            }
            biz.put("subject", subject != null ? subject : "校园二手订单");
            biz.put("product_code", "FAST_INSTANT_TRADE_PAY");
            request.setBizContent(biz.toJSONString());
            return client.pageExecute(request).getBody();
        }
        catch (AlipayApiException e)
        {
            log.error("alipay page pay", e);
            throw new ServiceException("支付宝请求失败：" + e.getMessage());
        }
    }

    public Map<String, String> toMap(HttpServletRequest request)
    {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet())
        {
            String[] values = requestParams.get(name);
            String v = "";
            if (values != null && values.length > 0)
            {
                v = values[0];
            }
            params.put(name, v);
        }
        return Collections.unmodifiableMap(params);
    }

    public boolean rsaCheck(Map<String, String> params) throws AlipayApiException
    {
        return AlipaySignature.rsaCheckV1(params, alipayProperties.getPublicKey(), alipayProperties.getCharset(),
            alipayProperties.getSignType());
    }

    public void handleNotify(Map<String, String> params)
    {
        String tradeStatus = params.get("trade_status");
        if (!"TRADE_SUCCESS".equals(tradeStatus) && !"TRADE_FINISHED".equals(tradeStatus))
        {
            log.warn("ignore notify trade_status={}", tradeStatus);
            return;
        }
        String orderNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        String total = params.get("total_amount");
        if (StringUtils.isEmpty(orderNo) || StringUtils.isEmpty(tradeNo) || StringUtils.isEmpty(total))
        {
            throw new ServiceException("异步通知参数不完整");
        }
        BigDecimal amount = new BigDecimal(total).setScale(2, RoundingMode.HALF_UP);
        orderService.applyPaySuccess(orderNo, tradeNo, amount);
    }
}