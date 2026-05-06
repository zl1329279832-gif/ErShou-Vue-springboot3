package com.ershou.ershou.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ershou.common.exception.ServiceException;
import com.ershou.ershou.constant.ErshouConstants;
import com.ershou.ershou.domain.EsGoods;
import com.ershou.ershou.domain.EsFavorite;
import com.ershou.ershou.mapper.EsFavoriteMapper;
import com.ershou.ershou.mapper.EsGoodsMapper;
import com.ershou.ershou.service.IEsFavoriteService;

@Service
public class EsFavoriteServiceImpl implements IEsFavoriteService
{
    @Autowired
    private EsFavoriteMapper favoriteMapper;

    @Autowired
    private EsGoodsMapper goodsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addFavorite(Long userId, Long goodsId)
    {
        EsGoods g = goodsMapper.selectEsGoodsById(goodsId);
        if (g == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(g.getDelFlag()))
        {
            throw new ServiceException("商品不存在");
        }
        if (favoriteMapper.countFavorite(userId, goodsId) > 0)
        {
            return 1;
        }
        EsFavorite f = new EsFavorite();
        f.setUserId(userId);
        f.setGoodsId(goodsId);
        return favoriteMapper.insertEsFavorite(f);
    }

    @Override
    public int removeFavorite(Long userId, Long goodsId)
    {
        return favoriteMapper.deleteEsFavorite(userId, goodsId);
    }

    @Override
    public boolean isFavorited(Long userId, Long goodsId)
    {
        return userId != null && favoriteMapper.countFavorite(userId, goodsId) > 0;
    }

    @Override
    public List<EsFavorite> listByUser(Long userId)
    {
        return favoriteMapper.selectFavoriteListByUserId(userId);
    }
}