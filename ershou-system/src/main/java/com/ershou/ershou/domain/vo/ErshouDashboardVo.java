package com.ershou.ershou.domain.vo;

import java.util.List;

/**
 * 二手交易后台统计
 */
public class ErshouDashboardVo
{
    private long userTotal;
    private long goodsTotal;
    private long goodsPendingAudit;
    private long orderTotal;
    private long orderPendingPay;
    private long orderCompleted;
    private long orderPaySuccess;
    private long categoryTotal;
    private long goodsRecentCount;
    private List<StatItem> goodsStatus;
    private List<StatItem> orderStatus;
    private List<StatItem> categoryGoods;
    private List<StatItem> recentGoodsTrend;
    private List<StatItem> recentOrderTrend;
    private List<StatItem> todoList;

    public static class StatItem
    {
        private String name;
        private long value;
        private String extra;

        public String getName()
        {
            return name;
        }

        public void setName(String name)
        {
            this.name = name;
        }

        public long getValue()
        {
            return value;
        }

        public void setValue(long value)
        {
            this.value = value;
        }

        public String getExtra()
        {
            return extra;
        }

        public void setExtra(String extra)
        {
            this.extra = extra;
        }
    }

    public long getUserTotal()
    {
        return userTotal;
    }

    public void setUserTotal(long userTotal)
    {
        this.userTotal = userTotal;
    }

    public long getGoodsTotal()
    {
        return goodsTotal;
    }

    public void setGoodsTotal(long goodsTotal)
    {
        this.goodsTotal = goodsTotal;
    }

    public long getGoodsPendingAudit()
    {
        return goodsPendingAudit;
    }

    public void setGoodsPendingAudit(long goodsPendingAudit)
    {
        this.goodsPendingAudit = goodsPendingAudit;
    }

    public long getOrderTotal()
    {
        return orderTotal;
    }

    public void setOrderTotal(long orderTotal)
    {
        this.orderTotal = orderTotal;
    }

    public long getOrderPendingPay()
    {
        return orderPendingPay;
    }

    public void setOrderPendingPay(long orderPendingPay)
    {
        this.orderPendingPay = orderPendingPay;
    }

    public long getOrderCompleted()
    {
        return orderCompleted;
    }

    public void setOrderCompleted(long orderCompleted)
    {
        this.orderCompleted = orderCompleted;
    }

    public long getOrderPaySuccess()
    {
        return orderPaySuccess;
    }

    public void setOrderPaySuccess(long orderPaySuccess)
    {
        this.orderPaySuccess = orderPaySuccess;
    }

    public long getCategoryTotal()
    {
        return categoryTotal;
    }

    public void setCategoryTotal(long categoryTotal)
    {
        this.categoryTotal = categoryTotal;
    }

    public long getGoodsRecentCount()
    {
        return goodsRecentCount;
    }

    public void setGoodsRecentCount(long goodsRecentCount)
    {
        this.goodsRecentCount = goodsRecentCount;
    }

    public List<StatItem> getGoodsStatus()
    {
        return goodsStatus;
    }

    public void setGoodsStatus(List<StatItem> goodsStatus)
    {
        this.goodsStatus = goodsStatus;
    }

    public List<StatItem> getOrderStatus()
    {
        return orderStatus;
    }

    public void setOrderStatus(List<StatItem> orderStatus)
    {
        this.orderStatus = orderStatus;
    }

    public List<StatItem> getCategoryGoods()
    {
        return categoryGoods;
    }

    public void setCategoryGoods(List<StatItem> categoryGoods)
    {
        this.categoryGoods = categoryGoods;
    }

    public List<StatItem> getRecentGoodsTrend()
    {
        return recentGoodsTrend;
    }

    public void setRecentGoodsTrend(List<StatItem> recentGoodsTrend)
    {
        this.recentGoodsTrend = recentGoodsTrend;
    }

    public List<StatItem> getRecentOrderTrend()
    {
        return recentOrderTrend;
    }

    public void setRecentOrderTrend(List<StatItem> recentOrderTrend)
    {
        this.recentOrderTrend = recentOrderTrend;
    }

    public List<StatItem> getTodoList()
    {
        return todoList;
    }

    public void setTodoList(List<StatItem> todoList)
    {
        this.todoList = todoList;
    }
}