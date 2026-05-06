package com.ershou.ershou.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ershou.ershou.domain.EsCategory;

public interface EsCategoryMapper
{
    EsCategory selectEsCategoryById(Long categoryId);

    List<EsCategory> selectEsCategoryList(EsCategory category);

    List<EsCategory> selectEnabledCategoryList();

    EsCategory selectVisibleCategoryById(Long categoryId);

    List<EsCategory> selectChildrenCategoryById(Long categoryId);

    int insertEsCategory(EsCategory category);

    int updateEsCategory(EsCategory category);

    int updateCategoryChildren(@Param("categories") List<EsCategory> categories);

    int deleteEsCategoryById(Long categoryId);

    int deleteEsCategoryByIds(Long[] categoryIds);

    int countChildrenCategoryById(Long categoryId);

    int countGoodsByCategoryId(Long categoryId);
}
