package com.ershou.ershou.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ershou.ershou.domain.EsGoods;

public interface EsGoodsMapper
{
    EsGoods selectEsGoodsById(Long goodsId);

    EsGoods selectEsGoodsByIdForUpdate(Long goodsId);

    List<EsGoods> selectFrontGoodsList(EsGoods query);

    List<EsGoods> selectEsGoodsList(EsGoods query);

    List<EsGoods> selectMyGoodsList(@Param("sellerUserId") Long sellerUserId, EsGoods query);

    int insertEsGoods(EsGoods goods);

    int updateEsGoods(EsGoods goods);

    int updateEsGoodsAudit(@Param("goodsId") Long goodsId, @Param("auditStatus") String auditStatus,
        @Param("auditRemark") String auditRemark, @Param("saleStatus") String saleStatus);

    int updateEsGoodsSaleStatus(@Param("goodsId") Long goodsId, @Param("saleStatus") String saleStatus);

    /** 创建订单时锁定商品，避免重复购买 */
    int lockGoodsForOrder(@Param("goodsId") Long goodsId);

    /** 支付成功时确认商品进入交易中并扣减库存 */
    int updateGoodsToTrading(@Param("goodsId") Long goodsId);

    /** 取消待支付订单后释放商品锁 */
    int unlockGoodsAfterOrderCancel(@Param("goodsId") Long goodsId);

    int countPendingOrderByGoodsId(@Param("goodsId") Long goodsId);

    long countGoodsPendingAudit();

    long countGoodsTotal();

    long countGoodsRecent();
}