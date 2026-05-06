package com.ershou.ershou.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ershou.ershou.domain.vo.ErshouDashboardVo;

public interface ErshouStatsMapper
{
    ErshouDashboardVo selectDashboard(@Param("recentDays") Integer recentDays);

    List<ErshouDashboardVo.StatItem> selectGoodsStatus();

    List<ErshouDashboardVo.StatItem> selectOrderStatus();

    List<ErshouDashboardVo.StatItem> selectCategoryGoods();

    List<ErshouDashboardVo.StatItem> selectRecentGoodsTrend(@Param("recentDays") Integer recentDays);

    List<ErshouDashboardVo.StatItem> selectRecentOrderTrend(@Param("recentDays") Integer recentDays);
}
