package com.ruoyi.ershou.mapper;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.ershou.domain.vo.ErshouDashboardVo;

public interface ErshouStatsMapper
{
    ErshouDashboardVo selectDashboard(@Param("recentDays") Integer recentDays);
}
