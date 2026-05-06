package com.ershou.ershou.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ershou.ershou.domain.EsFavorite;

public interface EsFavoriteMapper
{
    EsFavorite selectByUserAndGoods(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    int insertEsFavorite(EsFavorite favorite);

    int deleteEsFavorite(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    List<EsFavorite> selectFavoriteListByUserId(@Param("userId") Long userId);

    int countFavorite(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
}
