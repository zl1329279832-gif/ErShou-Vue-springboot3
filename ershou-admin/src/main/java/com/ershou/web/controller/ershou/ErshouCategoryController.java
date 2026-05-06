package com.ershou.web.controller.ershou;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import com.ershou.common.enums.BusinessType;
import com.ershou.ershou.domain.EsCategory;
import com.ershou.ershou.service.IEsCategoryService;

@RestController
@RequestMapping("/ershou/category")
public class ErshouCategoryController extends BaseController
{
    @Autowired
    private IEsCategoryService categoryService;

    @Anonymous
    @GetMapping("/public/list")
    public AjaxResult publicList()
    {
        List<EsCategory> list = categoryService.selectEnabledTree();
        return success(list);
    }

    @PreAuthorize("@ss.hasPermi('ershou:category:list')")
    @GetMapping("/list")
    public AjaxResult list(EsCategory query)
    {
        List<EsCategory> list = categoryService.selectList(query);
        return success(list);
    }

    @PreAuthorize("@ss.hasPermi('ershou:category:list')")
    @GetMapping("/list/exclude/{categoryId}")
    public AjaxResult excludeChild(@PathVariable Long categoryId)
    {
        return success(categoryService.selectListExcludeChild(categoryId));
    }

    @PreAuthorize("@ss.hasPermi('ershou:category:query')")
    @GetMapping("/get/{categoryId}")
    public AjaxResult getInfo(@PathVariable Long categoryId)
    {
        return success(categoryService.selectById(categoryId));
    }

    @PreAuthorize("@ss.hasPermi('ershou:category:add')")
    @Log(title = "二手分类", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody EsCategory category)
    {
        category.setCreateBy(getUsername());
        return toAjax(categoryService.insert(category));
    }

    @PreAuthorize("@ss.hasPermi('ershou:category:edit')")
    @Log(title = "二手分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody EsCategory category)
    {
        category.setUpdateBy(getUsername());
        return toAjax(categoryService.update(category));
    }

    @PreAuthorize("@ss.hasPermi('ershou:category:remove')")
    @Log(title = "二手分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{categoryIds}")
    public AjaxResult remove(@PathVariable Long[] categoryIds)
    {
        return toAjax(categoryService.deleteByIds(categoryIds));
    }
}
