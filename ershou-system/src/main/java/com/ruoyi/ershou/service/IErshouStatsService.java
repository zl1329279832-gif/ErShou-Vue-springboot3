package com.ruoyi.ershou.service;

import com.ruoyi.ershou.domain.vo.ErshouDashboardVo;

public interface IErshouStatsService
{
    ErshouDashboardVo dashboard(int recentDays);
}
