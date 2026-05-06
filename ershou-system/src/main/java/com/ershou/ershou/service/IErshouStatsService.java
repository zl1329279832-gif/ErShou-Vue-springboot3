package com.ershou.ershou.service;

import com.ershou.ershou.domain.vo.ErshouDashboardVo;

public interface IErshouStatsService
{
    ErshouDashboardVo dashboard(int recentDays);
}
