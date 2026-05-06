package com.ershou.web.controller.ershou;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ershou.common.core.controller.BaseController;
import com.ershou.common.core.domain.AjaxResult;
import com.ershou.common.utils.SecurityUtils;
import com.ershou.ershou.domain.EsFavorite;
import com.ershou.ershou.service.IEsFavoriteService;

@RestController
@PreAuthorize("@ss.hasRole('user')")
@RequestMapping("/ershou/favorite")
public class ErshouFavoriteController extends BaseController
{
    @Autowired
    private IEsFavoriteService favoriteService;

    @PostMapping("/{goodsId}")
    public AjaxResult add(@PathVariable Long goodsId)
    {
        return toAjax(favoriteService.addFavorite(SecurityUtils.getUserId(), goodsId));
    }

    @DeleteMapping("/{goodsId}")
    public AjaxResult remove(@PathVariable Long goodsId)
    {
        return toAjax(favoriteService.removeFavorite(SecurityUtils.getUserId(), goodsId));
    }

    @GetMapping("/exists/{goodsId}")
    public AjaxResult exists(@PathVariable Long goodsId)
    {
        return success(favoriteService.isFavorited(SecurityUtils.getUserId(), goodsId));
    }

    @GetMapping("/list")
    public AjaxResult list()
    {
        List<EsFavorite> list = favoriteService.listByUser(SecurityUtils.getUserId());
        return success(list);
    }
}
