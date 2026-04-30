package com.ruoyi.web.controller.ershou;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.web.service.AlipayTradeService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/ershou/pay/alipay")
public class ErshouPayController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(ErshouPayController.class);

    @Autowired
    private AlipayTradeService alipayTradeService;

    @GetMapping("/page/{orderId}")
    public AjaxResult pagePay(@PathVariable Long orderId)
    {
        String form = alipayTradeService.buildPagePayHtml(orderId, SecurityUtils.getUserId());
        AjaxResult r = AjaxResult.success();
        r.put("payForm", form);
        return r;
    }

    @Anonymous
    @PostMapping(value = "/notify", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public String notify(HttpServletRequest request)
    {
        try
        {
            java.util.Map<String, String> params = alipayTradeService.toMap(request);
            if (!alipayTradeService.rsaCheck(params))
            {
                log.warn("alipay notify sign fail");
                return "failure";
            }
            alipayTradeService.handleNotify(params);
            return "success";
        }
        catch (Exception e)
        {
            log.error("alipay notify error", e);
            return "failure";
        }
    }
}
