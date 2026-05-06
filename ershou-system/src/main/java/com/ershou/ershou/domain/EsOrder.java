package com.ershou.ershou.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 二手订单
 */
public class EsOrder
{
    private Long orderId;
    private String orderNo;
    private Long goodsId;
    private Long buyerId;
    private Long sellerId;
    private BigDecimal totalAmount;
    private String orderStatus;
    private String payStatus;
    private String payChannel;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payDeadline;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    private String remark;

    private EsGoods goods;
    private String buyerNickName;
    private String sellerNickName;

    /** 买家用户名（管理端列表筛选） */
    private String buyerNameSearch;
    /** 商品标题（管理端列表筛选） */
    private String goodsTitleSearch;

    public Long getOrderId()
    {
        return orderId;
    }

    public void setOrderId(Long orderId)
    {
        this.orderId = orderId;
    }

    public String getOrderNo()
    {
        return orderNo;
    }

    public void setOrderNo(String orderNo)
    {
        this.orderNo = orderNo;
    }

    public Long getGoodsId()
    {
        return goodsId;
    }

    public void setGoodsId(Long goodsId)
    {
        this.goodsId = goodsId;
    }

    public Long getBuyerId()
    {
        return buyerId;
    }

    public void setBuyerId(Long buyerId)
    {
        this.buyerId = buyerId;
    }

    public Long getSellerId()
    {
        return sellerId;
    }

    public void setSellerId(Long sellerId)
    {
        this.sellerId = sellerId;
    }

    public BigDecimal getTotalAmount()
    {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public String getOrderStatus()
    {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus)
    {
        this.orderStatus = orderStatus;
    }

    public String getPayStatus()
    {
        return payStatus;
    }

    public void setPayStatus(String payStatus)
    {
        this.payStatus = payStatus;
    }

    public String getPayChannel()
    {
        return payChannel;
    }

    public void setPayChannel(String payChannel)
    {
        this.payChannel = payChannel;
    }

    public Date getPayTime()
    {
        return payTime;
    }

    public void setPayTime(Date payTime)
    {
        this.payTime = payTime;
    }

    public Date getPayDeadline()
    {
        return payDeadline;
    }

    public void setPayDeadline(Date payDeadline)
    {
        this.payDeadline = payDeadline;
    }

    public Date getFinishTime()
    {
        return finishTime;
    }

    public void setFinishTime(Date finishTime)
    {
        this.finishTime = finishTime;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }

    public String getRemark()
    {
        return remark;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public EsGoods getGoods()
    {
        return goods;
    }

    public void setGoods(EsGoods goods)
    {
        this.goods = goods;
    }

    public String getBuyerNickName()
    {
        return buyerNickName;
    }

    public void setBuyerNickName(String buyerNickName)
    {
        this.buyerNickName = buyerNickName;
    }

    public String getSellerNickName()
    {
        return sellerNickName;
    }

    public void setSellerNickName(String sellerNickName)
    {
        this.sellerNickName = sellerNickName;
    }

    public String getBuyerNameSearch()
    {
        return buyerNameSearch;
    }

    public void setBuyerNameSearch(String buyerNameSearch)
    {
        this.buyerNameSearch = buyerNameSearch;
    }

    public String getGoodsTitleSearch()
    {
        return goodsTitleSearch;
    }

    public void setGoodsTitleSearch(String goodsTitleSearch)
    {
        this.goodsTitleSearch = goodsTitleSearch;
    }
}