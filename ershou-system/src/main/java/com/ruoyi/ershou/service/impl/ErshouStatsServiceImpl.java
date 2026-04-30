package com.ruoyi.ershou.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.ershou.domain.vo.ErshouDashboardVo;
import com.ruoyi.ershou.mapper.ErshouStatsMapper;
import com.ruoyi.ershou.service.IErshouStatsService;

@Service
public class ErshouStatsServiceImpl implements IErshouStatsService
{
    @Autowired
    private ErshouStatsMapper statsMapper;

    @Override
    public ErshouDashboardVo dashboard(int recentDays)
    {
        return statsMapper.selectDashboard(recentDays <= 0 ? 7 : recentDays);
    }
}
