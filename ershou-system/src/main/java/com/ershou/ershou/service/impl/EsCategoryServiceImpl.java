package com.ershou.ershou.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ershou.common.exception.ServiceException;
import com.ershou.common.utils.StringUtils;
import com.ershou.ershou.constant.ErshouConstants;
import com.ershou.ershou.domain.EsCategory;
import com.ershou.ershou.mapper.EsCategoryMapper;
import com.ershou.ershou.service.IEsCategoryService;

@Service
public class EsCategoryServiceImpl implements IEsCategoryService
{
    @Autowired
    private EsCategoryMapper categoryMapper;

    @Override
    public EsCategory selectById(Long categoryId)
    {
        return categoryMapper.selectEsCategoryById(categoryId);
    }

    @Override
    public List<EsCategory> selectList(EsCategory query)
    {
        return categoryMapper.selectEsCategoryList(query);
    }

    @Override
    public List<EsCategory> selectListExcludeChild(Long categoryId)
    {
        List<EsCategory> categories = categoryMapper.selectEsCategoryList(new EsCategory());
        categories.removeIf(c -> c.getCategoryId().equals(categoryId) || isDescendant(c, categoryId));
        return categories;
    }

    @Override
    public List<EsCategory> selectEnabledTree()
    {
        return buildCategoryTree(categoryMapper.selectEnabledCategoryList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(EsCategory category)
    {
        normalizeParent(category);
        if (category.getOrderNum() == null)
        {
            category.setOrderNum(0);
        }
        if (StringUtils.isEmpty(category.getStatus()))
        {
            category.setStatus(ErshouConstants.CATEGORY_STATUS_NORMAL);
        }
        category.setAncestors(resolveAncestors(category.getParentId()));
        return categoryMapper.insertEsCategory(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(EsCategory category)
    {
        EsCategory db = categoryMapper.selectEsCategoryById(category.getCategoryId());
        if (db == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(db.getDelFlag()))
        {
            throw new ServiceException("分类不存在");
        }
        normalizeParent(category);
        if (category.getParentId().equals(category.getCategoryId()))
        {
            throw new ServiceException("上级分类不能选择自己");
        }
        if (!db.getParentId().equals(category.getParentId()))
        {
            String newAncestors = resolveAncestors(category.getParentId());
            if (StringUtils.isNotEmpty(newAncestors) && containsAncestor(newAncestors, category.getCategoryId()))
            {
                throw new ServiceException("上级分类不能选择当前分类的子分类");
            }
            category.setAncestors(newAncestors);
            updateChildrenAncestors(category.getCategoryId(), newAncestors, db.getAncestors());
        }
        return categoryMapper.updateEsCategory(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteByIds(Long[] ids)
    {
        for (Long id : ids)
        {
            if (categoryMapper.countChildrenCategoryById(id) > 0)
            {
                throw new ServiceException("存在子分类，不允许删除");
            }
            if (categoryMapper.countGoodsByCategoryId(id) > 0)
            {
                throw new ServiceException("分类下存在商品，不允许删除");
            }
        }
        return categoryMapper.deleteEsCategoryByIds(ids);
    }

    private void normalizeParent(EsCategory category)
    {
        if (category.getParentId() == null)
        {
            category.setParentId(0L);
        }
    }

    private String resolveAncestors(Long parentId)
    {
        if (parentId == null || parentId == 0L)
        {
            return "0";
        }
        EsCategory parent = categoryMapper.selectEsCategoryById(parentId);
        if (parent == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(parent.getDelFlag()))
        {
            throw new ServiceException("上级分类不存在");
        }
        return parent.getAncestors() + "," + parentId;
    }

    private void updateChildrenAncestors(Long categoryId, String newAncestors, String oldAncestors)
    {
        List<EsCategory> children = categoryMapper.selectChildrenCategoryById(categoryId);
        for (EsCategory child : children)
        {
            child.setAncestors(child.getAncestors().replaceFirst(oldAncestors, newAncestors));
        }
        if (!children.isEmpty())
        {
            categoryMapper.updateCategoryChildren(children);
        }
    }

    public List<EsCategory> buildCategoryTree(List<EsCategory> categories)
    {
        List<EsCategory> returnList = new ArrayList<>();
        Set<Long> idSet = new HashSet<>();
        for (EsCategory category : categories)
        {
            idSet.add(category.getCategoryId());
        }
        for (EsCategory category : categories)
        {
            if (!idSet.contains(category.getParentId()))
            {
                recursionFn(categories, category);
                returnList.add(category);
            }
        }
        return returnList.isEmpty() ? categories : returnList;
    }

    private void recursionFn(List<EsCategory> list, EsCategory category)
    {
        List<EsCategory> childList = getChildList(list, category);
        category.setChildren(childList);
        for (EsCategory child : childList)
        {
            recursionFn(list, child);
        }
    }

    private List<EsCategory> getChildList(List<EsCategory> list, EsCategory category)
    {
        List<EsCategory> children = new ArrayList<>();
        for (EsCategory item : list)
        {
            if (item.getParentId() != null && item.getParentId().longValue() == category.getCategoryId().longValue())
            {
                children.add(item);
            }
        }
        return children;
    }

    private boolean isDescendant(EsCategory category, Long categoryId)
    {
        return containsAncestor(category.getAncestors(), categoryId);
    }

    private boolean containsAncestor(String ancestors, Long categoryId)
    {
        if (StringUtils.isEmpty(ancestors) || categoryId == null)
        {
            return false;
        }
        for (String ancestor : ancestors.split(","))
        {
            if (String.valueOf(categoryId).equals(ancestor))
            {
                return true;
            }
        }
        return false;
    }
}
