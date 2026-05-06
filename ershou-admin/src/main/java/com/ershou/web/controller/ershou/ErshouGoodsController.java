package com.ershou.web.controller.ershou;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ershou.common.annotation.Anonymous;
import com.ershou.common.annotation.Log;
import com.ershou.common.core.controller.BaseController;
import com.ershou.common.core.domain.AjaxResult;
import com.ershou.common.core.domain.entity.SysUser;
import com.ershou.common.core.page.TableDataInfo;
import com.ershou.common.enums.BusinessType;
import com.ershou.common.utils.SecurityUtils;
import com.ershou.ershou.domain.EsGoods;
import com.ershou.ershou.service.IEsFavoriteService;
import com.ershou.ershou.service.IEsGoodsService;

@RestController
@RequestMapping("/ershou/goods")
public class ErshouGoodsController extends BaseController
{
    @Autowired
    private IEsGoodsService goodsService;

    @Autowired
    private IEsFavoriteService favoriteService;

    @Anonymous
    @GetMapping("/public/list")
    public TableDataInfo publicList(EsGoods query)
    {
        startPage();
        Long uid = null;
        try
        {
            uid = SecurityUtils.getUserId();
        }
        catch (Exception ignored)
        {
        }
        List<EsGoods> list = goodsService.selectFrontList(query, uid);
        return getDataTable(list);
    }

    @Anonymous
    @GetMapping("/public/{goodsId}")
    public AjaxResult publicDetail(@PathVariable Long goodsId)
    {
        EsGoods g = goodsService.selectById(goodsId);
        if (g == null)
        {
            return error("获取商品为空");
        }
        Long uid = null;
        try
        {
            uid = SecurityUtils.getUserId();
        }
        catch (Exception ignored)
        {
        }
        if (uid != null)
        {
            g.setFavorited(favoriteService.isFavorited(uid, goodsId));
        }
        return success(g);
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:list')")
    @GetMapping("/admin/list")
    public TableDataInfo adminList(EsGoods query)
    {
        startPage();
        List<EsGoods> list = goodsService.selectAdminList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:list')")
    @GetMapping("/admin/sellers")
    public AjaxResult sellerCandidates(String keyword)
    {
        List<SysUser> list = goodsService.selectSellerCandidates(keyword);
        return success(list);
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:query')")
    @GetMapping("/admin/{goodsId}")
    public AjaxResult adminDetail(@PathVariable Long goodsId)
    {
        EsGoods g = goodsService.selectById(goodsId);
        return g != null ? success(g) : error("商品不存在");
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:add')")
    @Log(title = "商品后台新增", businessType = BusinessType.INSERT)
    @PostMapping("/admin")
    public AjaxResult adminPublish(@Validated @RequestBody EsGoods goods)
    {
        goods.setCreateBy(getUsername());
        goodsService.adminPublish(goods);
        return success(goods.getGoodsId());
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:edit')")
    @Log(title = "商品后台修改", businessType = BusinessType.UPDATE)
    @PutMapping("/admin")
    public AjaxResult adminUpdate(@Validated @RequestBody EsGoods goods)
    {
        if (goods.getGoodsId() == null)
        {
            return error("商品ID不能为空");
        }
        goods.setUpdateBy(getUsername());
        return toAjax(goodsService.adminUpdate(goods));
    }

    @PreAuthorize("@ss.hasRole('user')")
    @GetMapping("/my/list")
    public TableDataInfo myList(EsGoods query)
    {
        startPage();
        List<EsGoods> list = goodsService.selectMyGoods(SecurityUtils.getUserId(), query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasRole('user')")
    @PostMapping
    public AjaxResult publish(@Validated @RequestBody EsGoods goods)
    {
        goods.setSellerUserId(SecurityUtils.getUserId());
        goods.setCreateBy(getUsername());
        goodsService.publish(goods);
        return success(goods.getGoodsId());
    }

    @PreAuthorize("@ss.hasRole('user')")
    @PutMapping
    public AjaxResult editMine(@Validated @RequestBody EsGoods goods)
    {
        goods.setUpdateBy(getUsername());
        return toAjax(goodsService.updateMyGoods(goods, SecurityUtils.getUserId()));
    }

    @Log(title = "商品下架", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasRole('user')")
    @PutMapping("/offline/{goodsId}")
    public AjaxResult offlineMine(@PathVariable Long goodsId)
    {
        return toAjax(goodsService.offlineMyGoods(goodsId, SecurityUtils.getUserId()));
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:audit')")
    @Log(title = "商品审核通过", businessType = BusinessType.UPDATE)
    @PutMapping("/audit/pass/{goodsId}")
    public AjaxResult auditPass(@PathVariable Long goodsId, String auditRemark)
    {
        return toAjax(goodsService.auditPass(goodsId, auditRemark));
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:audit')")
    @Log(title = "商品审核驳回", businessType = BusinessType.UPDATE)
    @PutMapping("/audit/reject/{goodsId}")
    public AjaxResult auditReject(@PathVariable Long goodsId, String auditRemark)
    {
        return toAjax(goodsService.auditReject(goodsId, auditRemark));
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:offline')")
    @Log(title = "商品强制下架", businessType = BusinessType.UPDATE)
    @PutMapping("/admin/forceOffline/{goodsId}")
    public AjaxResult forceOffline(@PathVariable Long goodsId)
    {
        return toAjax(goodsService.forceOffline(goodsId));
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:edit')")
    @Log(title = "商品后台上架", businessType = BusinessType.UPDATE)
    @PutMapping("/admin/online/{goodsId}")
    public AjaxResult adminOnline(@PathVariable Long goodsId)
    {
        return toAjax(goodsService.adminPutOnShelf(goodsId));
    }
}
