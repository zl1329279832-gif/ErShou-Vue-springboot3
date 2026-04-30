package com.ruoyi.ershou.domain.vo;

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
}