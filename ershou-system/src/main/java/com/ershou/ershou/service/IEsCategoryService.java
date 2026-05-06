package com.ershou.ershou.service;

import java.util.List;
import com.ershou.ershou.domain.EsCategory;

public interface IEsCategoryService
{
    EsCategory selectById(Long categoryId);

    List<EsCategory> selectList(EsCategory query);

    List<EsCategory> selectListExcludeChild(Long categoryId);

    List<EsCategory> selectEnabledTree();

    int insert(EsCategory category);

    int update(EsCategory category);

    int deleteByIds(Long[] ids);
}
