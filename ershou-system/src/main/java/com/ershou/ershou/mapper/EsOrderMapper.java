package com.ershou.ershou.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ershou.ershou.domain.EsOrder;

public interface EsOrderMapper
{
    EsOrder selectEsOrderById(Long orderId);

    EsOrder selectEsOrderByOrderNo(String orderNo);

    List<EsOrder> selectMyBuyOrders(@Param("buyerId") Long buyerId, @Param("query") EsOrder query);

    List<EsOrder> selectMySellOrders(@Param("sellerId") Long sellerId, @Param("query") EsOrder query);

    List<EsOrder> selectAdminOrderList(EsOrder query);

    int insertEsOrder(EsOrder order);

    int updateEsOrderCancel(@Param("orderId") Long orderId, @Param("buyerId") Long buyerId);

    int updateEsOrderPaySuccess(@Param("orderId") Long orderId, @Param("payChannel") String payChannel);

    int updateEsOrderComplete(@Param("orderId") Long orderId, @Param("buyerId") Long buyerId);

    int countPendingOrderByGoodsId(@Param("goodsId") Long goodsId);

    long countOrderTotal();

    long countOrderPendingPay();

    long countOrderCompleted();

    long countOrderPaySuccess();
}
