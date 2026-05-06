package com.ershou.ershou.service;

import java.util.List;
import com.ershou.ershou.domain.EsFavorite;

public interface IEsFavoriteService
{
    int addFavorite(Long userId, Long goodsId);

    int removeFavorite(Long userId, Long goodsId);

    boolean isFavorited(Long userId, Long goodsId);

    List<EsFavorite> listByUser(Long userId);
}
