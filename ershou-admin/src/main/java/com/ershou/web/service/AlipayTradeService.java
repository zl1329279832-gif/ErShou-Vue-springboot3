package com.ershou.web.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipayEncrypt;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.ershou.common.exception.ServiceException;
import com.ershou.common.utils.StringUtils;
import com.ershou.ershou.constant.ErshouConstants;
import com.ershou.ershou.domain.EsGoods;
import com.ershou.ershou.domain.EsOrder;
import com.ershou.ershou.service.IEsGoodsService;
import com.ershou.ershou.service.IEsOrderService;
import com.ershou.web.config.properties.AlipayProperties;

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

    public String buildPagePayHtml(Long orderId, Long buyerId, String returnUrl)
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
        if (goods == null)
        {
            throw new ServiceException("商品不存在，无法发起支付");
        }
        if (!ErshouConstants.GOODS_SALE_ON.equals(goods.getSaleStatus())
            && !ErshouConstants.GOODS_SALE_TRADING.equals(goods.getSaleStatus()))
        {
            throw new ServiceException("商品未在售，无法发起支付");
        }
        try
        {
            DefaultAlipayClient client = createClient();
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setNotifyUrl(alipayProperties.getNotifyUrl());
            request.setReturnUrl(resolveReturnUrl(returnUrl));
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
        return params;
    }

    public boolean rsaCheck(Map<String, String> params) throws AlipayApiException
    {
        return AlipaySignature.rsaCheckV1(params, alipayProperties.getPublicKey(), alipayProperties.getCharset(),
            alipayProperties.getSignType());
    }

    public void handleReturn(Map<String, String> params)
    {
        Map<String, String> businessParams = resolveBusinessParams(params);
        String orderNo = businessParams.get("out_trade_no");
        String tradeNo = businessParams.get("trade_no");
        String total = businessParams.get("total_amount");
        if (StringUtils.isEmpty(orderNo) || StringUtils.isEmpty(tradeNo) || StringUtils.isEmpty(total))
        {
            throw new ServiceException("同步返回参数不完整");
        }
        BigDecimal amount = new BigDecimal(total).setScale(2, RoundingMode.HALF_UP);
        orderService.applyPaySuccess(orderNo, tradeNo, amount);
    }

    public void handleNotify(Map<String, String> params)
    {
        Map<String, String> businessParams = resolveBusinessParams(params);
        String tradeStatus = businessParams.get("trade_status");
        if (!"TRADE_SUCCESS".equals(tradeStatus) && !"TRADE_FINISHED".equals(tradeStatus))
        {
            log.warn("ignore notify trade_status={}", tradeStatus);
            return;
        }
        String orderNo = businessParams.get("out_trade_no");
        String tradeNo = businessParams.get("trade_no");
        String total = businessParams.get("total_amount");
        if (StringUtils.isEmpty(orderNo) || StringUtils.isEmpty(tradeNo) || StringUtils.isEmpty(total))
        {
            throw new ServiceException("异步通知参数不完整");
        }
        BigDecimal amount = new BigDecimal(total).setScale(2, RoundingMode.HALF_UP);
        orderService.applyPaySuccess(orderNo, tradeNo, amount);
    }

    private DefaultAlipayClient createClient()
    {
        if (!StringUtils.isEmpty(alipayProperties.getEncryptKey()))
        {
            return new DefaultAlipayClient(
                alipayProperties.getServerUrl(),
                alipayProperties.getAppId(),
                alipayProperties.getPrivateKey(),
                alipayProperties.getFormat(),
                alipayProperties.getCharset(),
                alipayProperties.getPublicKey(),
                alipayProperties.getSignType(),
                alipayProperties.getEncryptKey(),
                alipayProperties.getEncryptType());
        }
        return new DefaultAlipayClient(
            alipayProperties.getServerUrl(),
            alipayProperties.getAppId(),
            alipayProperties.getPrivateKey(),
            alipayProperties.getFormat(),
            alipayProperties.getCharset(),
            alipayProperties.getPublicKey(),
            alipayProperties.getSignType());
    }

    private Map<String, String> resolveBusinessParams(Map<String, String> params)
    {
        String encryptedContent = params.get("biz_content");
        if (StringUtils.isEmpty(alipayProperties.getEncryptKey()) || StringUtils.isEmpty(encryptedContent))
        {
            return params;
        }
        try
        {
            String content = AlipayEncrypt.decryptContent(encryptedContent, alipayProperties.getEncryptType(),
                alipayProperties.getEncryptKey(), alipayProperties.getCharset());
            Map<String, String> businessParams = new HashMap<>(params);
            businessParams.putAll(parseBusinessContent(content));
            return businessParams;
        }
        catch (AlipayApiException e)
        {
            throw new ServiceException("支付宝回调内容解密失败：" + e.getMessage());
        }
    }

    private Map<String, String> parseBusinessContent(String content)
    {
        Map<String, String> result = new HashMap<>();
        if (StringUtils.isEmpty(content))
        {
            return result;
        }
        String text = content.trim();
        if (text.startsWith("{"))
        {
            JSONObject json = JSON.parseObject(text);
            json.forEach((key, value) -> {
                if (value != null)
                {
                    result.put(key, String.valueOf(value));
                }
            });
            return result;
        }
        for (String part : text.split("&"))
        {
            int index = part.indexOf('=');
            if (index > 0)
            {
                String key = decode(part.substring(0, index));
                String value = decode(part.substring(index + 1));
                result.put(key, value);
            }
        }
        return result;
    }

    private String decode(String value)
    {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private String resolveReturnUrl(String returnUrl)
    {
        if (StringUtils.isEmpty(returnUrl))
        {
            return alipayProperties.getReturnUrl();
        }
        try
        {
            URI uri = new URI(returnUrl);
            String scheme = uri.getScheme();
            if (("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) && uri.getHost() != null)
            {
                return returnUrl;
            }
        }
        catch (URISyntaxException e)
        {
            log.warn("invalid alipay returnUrl: {}", returnUrl);
        }
        return alipayProperties.getReturnUrl();
    }
}