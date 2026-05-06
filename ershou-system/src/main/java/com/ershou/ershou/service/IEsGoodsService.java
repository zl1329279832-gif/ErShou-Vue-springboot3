package com.ershou.ershou.service;

import java.util.List;
import com.ershou.common.core.domain.entity.SysUser;
import com.ershou.ershou.domain.EsGoods;

public interface IEsGoodsService
{
    EsGoods selectById(Long goodsId);

    EsGoods selectByIdForUpdate(Long goodsId);

    List<EsGoods> selectFrontList(EsGoods query, Long currentUserId);

    List<EsGoods> selectAdminList(EsGoods query);

    List<EsGoods> selectMyGoods(Long sellerUserId, EsGoods query);

    List<SysUser> selectSellerCandidates(String keyword);

    int publish(EsGoods goods);

    int updateMyGoods(EsGoods goods, Long sellerUserId);

    int offlineMyGoods(Long goodsId, Long sellerUserId);

    int auditPass(Long goodsId, String auditRemark);

    int auditReject(Long goodsId, String auditRemark);

    int forceOffline(Long goodsId);

    int adminPutOnShelf(Long goodsId);

    int adminPublish(EsGoods goods);

    int adminUpdate(EsGoods goods);
}
