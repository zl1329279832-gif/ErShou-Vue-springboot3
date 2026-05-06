package com.ershou.ershou.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ershou.common.core.domain.entity.SysUser;
import com.ershou.common.exception.ServiceException;
import com.ershou.common.utils.StringUtils;
import com.ershou.ershou.constant.ErshouConstants;
import com.ershou.ershou.domain.EsCategory;
import com.ershou.ershou.domain.EsGoods;
import com.ershou.ershou.mapper.EsCategoryMapper;
import com.ershou.ershou.mapper.EsFavoriteMapper;
import com.ershou.ershou.mapper.EsGoodsMapper;
import com.ershou.ershou.service.IEsGoodsService;
import com.ershou.system.mapper.SysUserMapper;

@Service
public class EsGoodsServiceImpl implements IEsGoodsService
{
    private static final String FRONT_REGISTER_ROLE_KEY = "user";

    @Autowired
    private EsGoodsMapper goodsMapper;

    @Autowired
    private EsCategoryMapper categoryMapper;

    @Autowired
    private EsFavoriteMapper favoriteMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public EsGoods selectById(Long goodsId)
    {
        return goodsMapper.selectEsGoodsById(goodsId);
    }

    @Override
    public EsGoods selectByIdForUpdate(Long goodsId)
    {
        return goodsMapper.selectEsGoodsByIdForUpdate(goodsId);
    }

    @Override
    public List<EsGoods> selectFrontList(EsGoods query, Long currentUserId)
    {
        List<EsGoods> list = goodsMapper.selectFrontGoodsList(query);
        if (currentUserId != null)
        {
            for (EsGoods goods : list)
            {
                goods.setFavorited(favoriteMapper.countFavorite(currentUserId, goods.getGoodsId()) > 0);
            }
        }
        return list;
    }

    @Override
    public List<EsGoods> selectAdminList(EsGoods query)
    {
        return goodsMapper.selectEsGoodsList(query);
    }

    @Override
    public List<EsGoods> selectMyGoods(Long sellerUserId, EsGoods query)
    {
        return goodsMapper.selectMyGoodsList(sellerUserId, query);
    }

    @Override
    public List<SysUser> selectSellerCandidates(String keyword)
    {
        return sysUserMapper.selectUsersExcludeRoleKey(keyword, FRONT_REGISTER_ROLE_KEY);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int publish(EsGoods goods)
    {
        checkCategoryVisible(goods.getCategoryId());
        goods.setAuditStatus(ErshouConstants.GOODS_AUDIT_PENDING);
        goods.setSaleStatus(ErshouConstants.GOODS_SALE_OFF);
        if (goods.getStock() == null || goods.getStock() < 1)
        {
            goods.setStock(1);
        }
        return goodsMapper.insertEsGoods(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateMyGoods(EsGoods goods, Long sellerUserId)
    {
        EsGoods db = goodsMapper.selectEsGoodsById(goods.getGoodsId());
        if (db == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(db.getDelFlag()))
        {
            throw new ServiceException("商品不存在");
        }
        if (!db.getSellerUserId().equals(sellerUserId))
        {
            throw new ServiceException("无权修改该商品");
        }
        if (ErshouConstants.GOODS_AUDIT_PASS.equals(db.getAuditStatus()) && ErshouConstants.GOODS_SALE_TRADING.equals(db.getSaleStatus()))
        {
            throw new ServiceException("交易中商品不可编辑");
        }
        if (ErshouConstants.GOODS_SALE_SOLD.equals(db.getSaleStatus()))
        {
            throw new ServiceException("已售出商品不可编辑");
        }
        if (goods.getCategoryId() != null)
        {
            checkCategoryVisible(goods.getCategoryId());
        }
        goods.setAuditStatus(ErshouConstants.GOODS_AUDIT_PENDING);
        goods.setSaleStatus(ErshouConstants.GOODS_SALE_OFF);
        return goodsMapper.updateEsGoods(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int offlineMyGoods(Long goodsId, Long sellerUserId)
    {
        EsGoods db = goodsMapper.selectEsGoodsById(goodsId);
        if (db == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(db.getDelFlag()))
        {
            throw new ServiceException("商品不存在");
        }
        if (!db.getSellerUserId().equals(sellerUserId))
        {
            throw new ServiceException("无权下架该商品");
        }
        if (ErshouConstants.GOODS_SALE_TRADING.equals(db.getSaleStatus()))
        {
            throw new ServiceException("交易中商品不可下架");
        }
        return goodsMapper.updateEsGoodsSaleStatus(goodsId, ErshouConstants.GOODS_SALE_OFF);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int auditPass(Long goodsId, String auditRemark)
    {
        EsGoods db = goodsMapper.selectEsGoodsById(goodsId);
        if (db == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(db.getDelFlag()))
        {
            throw new ServiceException("商品不存在");
        }
        String remark = StringUtils.isNotEmpty(auditRemark) ? auditRemark : "";
        return goodsMapper.updateEsGoodsAudit(goodsId, ErshouConstants.GOODS_AUDIT_PASS, remark, ErshouConstants.GOODS_SALE_ON);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int auditReject(Long goodsId, String auditRemark)
    {
        String remark = StringUtils.isNotEmpty(auditRemark) ? auditRemark : "未填写驳回原因";
        return goodsMapper.updateEsGoodsAudit(goodsId, ErshouConstants.GOODS_AUDIT_REJECT, remark, ErshouConstants.GOODS_SALE_OFF);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int forceOffline(Long goodsId)
    {
        EsGoods db = goodsMapper.selectEsGoodsById(goodsId);
        if (db == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(db.getDelFlag()))
        {
            throw new ServiceException("商品不存在");
        }
        if (ErshouConstants.GOODS_SALE_SOLD.equals(db.getSaleStatus()))
        {
            throw new ServiceException("已售出商品不可强制下架");
        }
        if (ErshouConstants.GOODS_SALE_OFF.equals(db.getSaleStatus()))
        {
            return 1;
        }
        return goodsMapper.updateEsGoodsSaleStatus(goodsId, ErshouConstants.GOODS_SALE_OFF);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int adminPutOnShelf(Long goodsId)
    {
        EsGoods db = goodsMapper.selectEsGoodsById(goodsId);
        if (db == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(db.getDelFlag()))
        {
            throw new ServiceException("商品不存在");
        }
        if (!ErshouConstants.GOODS_AUDIT_PASS.equals(db.getAuditStatus()))
        {
            throw new ServiceException("仅审核通过的商品可上架");
        }
        if (ErshouConstants.GOODS_SALE_SOLD.equals(db.getSaleStatus()))
        {
            throw new ServiceException("已售出商品不可上架");
        }
        if (!ErshouConstants.GOODS_SALE_OFF.equals(db.getSaleStatus()))
        {
            throw new ServiceException("当前商品已在售或交易中，无需上架");
        }
        if (db.getStock() == null || db.getStock() < 1)
        {
            throw new ServiceException("库存至少为1才可上架，请先编辑商品补充库存");
        }
        return goodsMapper.updateEsGoodsSaleStatus(goodsId, ErshouConstants.GOODS_SALE_ON);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int adminPublish(EsGoods goods)
    {
        if (goods.getSellerUserId() == null)
        {
            throw new ServiceException("请指定卖家用户ID");
        }
        SysUser seller = sysUserMapper.selectUserById(goods.getSellerUserId());
        if (seller == null || !"0".equals(seller.getDelFlag()))
        {
            throw new ServiceException("卖家用户不存在或已删除");
        }
        return publish(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int adminUpdate(EsGoods goods)
    {
        EsGoods db = goodsMapper.selectEsGoodsById(goods.getGoodsId());
        if (db == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(db.getDelFlag()))
        {
            throw new ServiceException("商品不存在");
        }
        if (ErshouConstants.GOODS_SALE_TRADING.equals(db.getSaleStatus()))
        {
            throw new ServiceException("交易中商品不可后台编辑，请通过订单与强制下架处理");
        }
        if (ErshouConstants.GOODS_SALE_SOLD.equals(db.getSaleStatus()))
        {
            throw new ServiceException("已售出商品不可编辑");
        }
        if (goods.getSellerUserId() != null && !goods.getSellerUserId().equals(db.getSellerUserId()))
        {
            SysUser seller = sysUserMapper.selectUserById(goods.getSellerUserId());
            if (seller == null || !"0".equals(seller.getDelFlag()))
            {
                throw new ServiceException("卖家用户不存在或已删除");
            }
        }
        if (goods.getCategoryId() != null)
        {
            checkCategoryVisible(goods.getCategoryId());
        }
        goods.setAuditStatus(ErshouConstants.GOODS_AUDIT_PENDING);
        goods.setSaleStatus(ErshouConstants.GOODS_SALE_OFF);
        return goodsMapper.updateEsGoods(goods);
    }

    private void checkCategoryVisible(Long categoryId)
    {
        EsCategory category = categoryMapper.selectEsCategoryById(categoryId);
        if (category == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(category.getDelFlag()))
        {
            throw new ServiceException("分类不存在");
        }
        if (!ErshouConstants.CATEGORY_STATUS_NORMAL.equals(category.getStatus()) || categoryMapper.selectVisibleCategoryById(categoryId) == null)
        {
            throw new ServiceException("分类已停用");
        }
    }
}
