package com.ershou.ershou.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ershou.ershou.domain.vo.ErshouDashboardVo;
import com.ershou.ershou.mapper.ErshouStatsMapper;
import com.ershou.ershou.service.IErshouStatsService;

@Service
public class ErshouStatsServiceImpl implements IErshouStatsService
{
    @Autowired
    private ErshouStatsMapper statsMapper;

    @Override
    public ErshouDashboardVo dashboard(int recentDays)
    {
        int days = normalizeRecentDays(recentDays);
        ErshouDashboardVo dashboard = statsMapper.selectDashboard(days);
        dashboard.setGoodsStatus(statsMapper.selectGoodsStatus());
        dashboard.setOrderStatus(statsMapper.selectOrderStatus());
        dashboard.setCategoryGoods(statsMapper.selectCategoryGoods());
        dashboard.setRecentGoodsTrend(statsMapper.selectRecentGoodsTrend(days));
        dashboard.setRecentOrderTrend(statsMapper.selectRecentOrderTrend(days));
        dashboard.setTodoList(buildTodoList(dashboard));
        return dashboard;
    }

    private int normalizeRecentDays(int recentDays)
    {
        if (recentDays <= 0)
        {
            return 7;
        }
        return Math.min(recentDays, 30);
    }

    private List<ErshouDashboardVo.StatItem> buildTodoList(ErshouDashboardVo dashboard)
    {
        List<ErshouDashboardVo.StatItem> items = new ArrayList<>();
        items.add(item("待审核商品", dashboard.getGoodsPendingAudit(), "/ershou/audit"));
        items.add(item("待支付订单", dashboard.getOrderPendingPay(), "/ershou/order"));
        items.add(item("近期开售商品", dashboard.getGoodsRecentCount(), "/ershou/goods"));
        return items;
    }

    private ErshouDashboardVo.StatItem item(String name, long value, String extra)
    {
        ErshouDashboardVo.StatItem item = new ErshouDashboardVo.StatItem();
        item.setName(name);
        item.setValue(value);
        item.setExtra(extra);
        return item;
    }
}
