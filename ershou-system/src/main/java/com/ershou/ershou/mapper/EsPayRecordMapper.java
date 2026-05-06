package com.ershou.ershou.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ershou.ershou.domain.EsPayRecord;

public interface EsPayRecordMapper
{
    int insertEsPayRecord(EsPayRecord record);

    int updateEsPayRecord(EsPayRecord record);

    List<EsPayRecord> selectEsPayRecordList(EsPayRecord query);

    List<EsPayRecord> selectMyPayRecords(@Param("userId") Long userId, EsPayRecord query);

    EsPayRecord selectByOrderIdAndTradeNo(@Param("orderId") Long orderId, @Param("tradeNo") String tradeNo);
}
