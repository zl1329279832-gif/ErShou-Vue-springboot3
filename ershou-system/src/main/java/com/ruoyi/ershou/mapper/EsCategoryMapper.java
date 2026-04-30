package com.ruoyi.ershou.mapper;

import java.util.List;
import com.ruoyi.ershou.domain.EsCategory;

public interface EsCategoryMapper
{
    EsCategory selectEsCategoryById(Long categoryId);

    List<EsCategory> selectEsCategoryList(EsCategory category);

    List<EsCategory> selectEnabledCategoryList();

    int insertEsCategory(EsCategory category);

    int updateEsCategory(EsCategory category);

    int deleteEsCategoryById(Long categoryId);

    int deleteEsCategoryByIds(Long[] categoryIds);
}
