package com.ruoyi.ershou.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.ershou.domain.EsPayRecord;
import com.ruoyi.ershou.mapper.EsPayRecordMapper;
import com.ruoyi.ershou.service.IEsPayRecordService;

@Service
public class EsPayRecordServiceImpl implements IEsPayRecordService
{
    @Autowired
    private EsPayRecordMapper payRecordMapper;

    @Override
    public List<EsPayRecord> selectAdminList(EsPayRecord query)
    {
        return payRecordMapper.selectEsPayRecordList(query);
    }

    @Override
    public List<EsPayRecord> selectMyList(Long userId, EsPayRecord query)
    {
        return payRecordMapper.selectMyPayRecords(userId, query);
    }
}
