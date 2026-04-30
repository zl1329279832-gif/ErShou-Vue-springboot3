package com.ruoyi.web.controller.ershou;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.ershou.domain.EsOrder;
import com.ruoyi.ershou.service.IEsOrderService;

@RestController
@RequestMapping("/ershou/order")
public class ErshouOrderController extends BaseController
{
    @Autowired
    private IEsOrderService orderService;

    @PostMapping("/create/{goodsId}")
    public AjaxResult create(@PathVariable Long goodsId)
    {
        EsOrder order = orderService.createOrder(goodsId, SecurityUtils.getUserId());
        return success(order);
    }

    @GetMapping("/my/buy")
    public TableDataInfo myBuy(EsOrder query)
    {
        startPage();
        List<EsOrder> list = orderService.selectMyBuy(SecurityUtils.getUserId(), query);
        return getDataTable(list);
    }

    @GetMapping("/my/sell")
    public TableDataInfo mySell(EsOrder query)
    {
        startPage();
        List<EsOrder> list = orderService.selectMySell(SecurityUtils.getUserId(), query);
        return getDataTable(list);
    }

    @GetMapping("/detail/{orderId}")
    public AjaxResult detail(@PathVariable Long orderId)
    {
        EsOrder o = orderService.selectByIdForUser(orderId, SecurityUtils.getUserId(), SecurityUtils.isAdmin());
        if (o == null)
        {
            return error("订单不存在");
        }
        return success(o);
    }

    @PutMapping("/cancel/{orderId}")
    public AjaxResult cancel(@PathVariable Long orderId)
    {
        return toAjax(orderService.cancelOrder(orderId, SecurityUtils.getUserId()));
    }

    @PutMapping("/complete/{orderId}")
    public AjaxResult complete(@PathVariable Long orderId)
    {
        return toAjax(orderService.confirmComplete(orderId, SecurityUtils.getUserId()));
    }

    @PreAuthorize("@ss.hasPermi('ershou:order:list')")
    @GetMapping("/admin/list")
    public TableDataInfo adminList(EsOrder query)
    {
        startPage();
        List<EsOrder> list = orderService.selectAdminList(query);
        return getDataTable(list);
    }
}