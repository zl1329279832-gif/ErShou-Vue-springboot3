package com.ershou.web.controller.ershou;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ershou.common.core.controller.BaseController;
import com.ershou.common.core.domain.AjaxResult;
import com.ershou.common.core.page.TableDataInfo;
import com.ershou.common.utils.SecurityUtils;
import com.ershou.ershou.domain.EsOrder;
import com.ershou.ershou.service.IEsOrderService;

@RestController
@RequestMapping("/ershou/order")
public class ErshouOrderController extends BaseController
{
    @Autowired
    private IEsOrderService orderService;

    @PreAuthorize("@ss.hasRole('user')")
    @PostMapping("/create/{goodsId}")
    public AjaxResult create(@PathVariable Long goodsId)
    {
        EsOrder order = orderService.createOrder(goodsId, SecurityUtils.getUserId());
        return success(order);
    }

    @PreAuthorize("@ss.hasRole('user')")
    @GetMapping("/my/buy")
    public TableDataInfo myBuy(EsOrder query)
    {
        startPage();
        List<EsOrder> list = orderService.selectMyBuy(SecurityUtils.getUserId(), query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasRole('user')")
    @GetMapping("/my/sell")
    public TableDataInfo mySell(EsOrder query)
    {
        startPage();
        List<EsOrder> list = orderService.selectMySell(SecurityUtils.getUserId(), query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasRole('user')")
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

    @PreAuthorize("@ss.hasRole('user')")
    @PutMapping("/cancel/{orderId}")
    public AjaxResult cancel(@PathVariable Long orderId)
    {
        return toAjax(orderService.cancelOrder(orderId, SecurityUtils.getUserId()));
    }

    @PreAuthorize("@ss.hasRole('user')")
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