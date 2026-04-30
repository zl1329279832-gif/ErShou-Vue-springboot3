package com.ruoyi.ershou.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.ershou.constant.ErshouConstants;
import com.ruoyi.ershou.domain.EsCategory;
import com.ruoyi.ershou.domain.EsGoods;
import com.ruoyi.ershou.mapper.EsCategoryMapper;
import com.ruoyi.ershou.mapper.EsFavoriteMapper;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.ershou.mapper.EsGoodsMapper;
import com.ruoyi.ershou.service.IEsGoodsService;
import com.ruoyi.system.mapper.SysUserMapper;

@Service
public class EsGoodsServiceImpl implements IEsGoodsService
{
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
            for (EsGoods g : list)
            {
                g.setFavorited(favoriteMapper.countFavorite(currentUserId, g.getGoodsId()) > 0);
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
    @Transactional(rollbackFor = Exception.class)
    public int publish(EsGoods goods)
    {
        EsCategory cat = categoryMapper.selectEsCategoryById(goods.getCategoryId());
        if (cat == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(cat.getDelFlag()))
        {
            throw new ServiceException("????????");
        }
        if (!ErshouConstants.CATEGORY_STATUS_NORMAL.equals(cat.getStatus()))
        {
            throw new ServiceException("?????????");
        }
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
            throw new ServiceException("?????????");
        }
        if (!db.getSellerUserId().equals(sellerUserId))
        {
            throw new ServiceException("??????????");
        }
        if (ErshouConstants.GOODS_AUDIT_PASS.equals(db.getAuditStatus()) && ErshouConstants.GOODS_SALE_TRADING.equals(db.getSaleStatus()))
        {
            throw new ServiceException("?????????????");
        }
        if (ErshouConstants.GOODS_SALE_SOLD.equals(db.getSaleStatus()))
        {
            throw new ServiceException("???????????????");
        }
        if (goods.getCategoryId() != null)
        {
            EsCategory c = categoryMapper.selectEsCategoryById(goods.getCategoryId());
            if (c == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(c.getDelFlag()))
            {
                throw new ServiceException("????????");
            }
        }
        if (ErshouConstants.GOODS_AUDIT_REJECT.equals(db.getAuditStatus()) || ErshouConstants.GOODS_AUDIT_PENDING.equals(db.getAuditStatus()))
        {
            goods.setAuditStatus(ErshouConstants.GOODS_AUDIT_PENDING);
            goods.setSaleStatus(ErshouConstants.GOODS_SALE_OFF);
        }
        return goodsMapper.updateEsGoods(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int offlineMyGoods(Long goodsId, Long sellerUserId)
    {
        EsGoods db = goodsMapper.selectEsGoodsById(goodsId);
        if (db == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(db.getDelFlag()))
        {
            throw new ServiceException("?????????");
        }
        if (!db.getSellerUserId().equals(sellerUserId))
        {
            throw new ServiceException("???????");
        }
        if (ErshouConstants.GOODS_SALE_TRADING.equals(db.getSaleStatus()))
        {
            throw new ServiceException("?????????????");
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
            throw new ServiceException("?????????");
        }
        String remark = StringUtils.isNotEmpty(auditRemark) ? auditRemark : "";
        return goodsMapper.updateEsGoodsAudit(goodsId, ErshouConstants.GOODS_AUDIT_PASS, remark, ErshouConstants.GOODS_SALE_ON);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int auditReject(Long goodsId, String auditRemark)
    {
        String remark = StringUtils.isNotEmpty(auditRemark) ? auditRemark : "????????";
        return goodsMapper.updateEsGoodsAudit(goodsId, ErshouConstants.GOODS_AUDIT_REJECT, remark, ErshouConstants.GOODS_SALE_OFF);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int forceOffline(Long goodsId)
    {
        return goodsMapper.updateEsGoodsSaleStatus(goodsId, ErshouConstants.GOODS_SALE_OFF);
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
            EsCategory c = categoryMapper.selectEsCategoryById(goods.getCategoryId());
            if (c == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(c.getDelFlag()))
            {
                throw new ServiceException("分类不存在");
            }
            if (!ErshouConstants.CATEGORY_STATUS_NORMAL.equals(c.getStatus()))
            {
                throw new ServiceException("分类已停用");
            }
        }
        if (ErshouConstants.GOODS_AUDIT_PASS.equals(db.getAuditStatus()) && ErshouConstants.GOODS_SALE_ON.equals(db.getSaleStatus()))
        {
            goods.setAuditStatus(ErshouConstants.GOODS_AUDIT_PENDING);
            goods.setSaleStatus(ErshouConstants.GOODS_SALE_OFF);
        }
        else if (ErshouConstants.GOODS_AUDIT_REJECT.equals(db.getAuditStatus()) || ErshouConstants.GOODS_AUDIT_PENDING.equals(db.getAuditStatus()))
        {
            goods.setAuditStatus(ErshouConstants.GOODS_AUDIT_PENDING);
            goods.setSaleStatus(ErshouConstants.GOODS_SALE_OFF);
        }
        return goodsMapper.updateEsGoods(goods);
    }
}