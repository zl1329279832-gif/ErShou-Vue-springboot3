package com.ershou.web.controller.ershou;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ershou.common.annotation.Anonymous;
import com.ershou.common.core.controller.BaseController;
import com.ershou.common.core.domain.AjaxResult;
import com.ershou.common.utils.SecurityUtils;
import com.ershou.web.service.AlipayTradeService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/ershou/pay/alipay")
public class ErshouPayController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(ErshouPayController.class);

    @Autowired
    private AlipayTradeService alipayTradeService;

    @PreAuthorize("@ss.hasRole('user')")
    @GetMapping("/page/{orderId}")
    public AjaxResult pagePay(@PathVariable Long orderId, @RequestParam(required = false) String returnUrl)
    {
        String form = alipayTradeService.buildPagePayHtml(orderId, SecurityUtils.getUserId(), returnUrl);
        AjaxResult r = AjaxResult.success();
        r.put("payForm", form);
        return r;
    }

    @Anonymous
    @GetMapping("/return")
    public AjaxResult returnConfirm(HttpServletRequest request)
    {
        try
        {
            java.util.Map<String, String> params = alipayTradeService.toMap(request);
            if (!alipayTradeService.rsaCheck(params))
            {
                return AjaxResult.error("支付宝同步返回验签失败");
            }
            alipayTradeService.handleReturn(params);
            return AjaxResult.success("支付结果已同步");
        }
        catch (Exception e)
        {
            log.error("alipay return confirm error", e);
            return AjaxResult.error(e.getMessage());
        }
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
