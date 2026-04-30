package com.ruoyi.ershou.service;

import java.util.List;
import com.ruoyi.ershou.domain.EsPayRecord;

public interface IEsPayRecordService
{
    List<EsPayRecord> selectAdminList(EsPayRecord query);

    List<EsPayRecord> selectMyList(Long userId, EsPayRecord query);
}
