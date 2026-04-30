package com.ruoyi.ershou.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.ershou.constant.ErshouConstants;
import com.ruoyi.ershou.domain.EsCategory;
import com.ruoyi.ershou.mapper.EsCategoryMapper;
import com.ruoyi.ershou.service.IEsCategoryService;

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
    public List<EsCategory> selectEnabledList()
    {
        return categoryMapper.selectEnabledCategoryList();
    }

    @Override
    public int insert(EsCategory category)
    {
        if (category.getOrderNum() == null)
        {
            category.setOrderNum(0);
        }
        if (StringUtils.isEmpty(category.getStatus()))
        {
            category.setStatus(ErshouConstants.CATEGORY_STATUS_NORMAL);
        }
        return categoryMapper.insertEsCategory(category);
    }

    @Override
    public int update(EsCategory category)
    {
        return categoryMapper.updateEsCategory(category);
    }

    @Override
    public int deleteByIds(Long[] ids)
    {
        return categoryMapper.deleteEsCategoryByIds(ids);
    }
}
