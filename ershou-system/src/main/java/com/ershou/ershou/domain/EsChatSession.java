package com.ershou.ershou.domain;

import com.ershou.common.core.domain.BaseEntity;

/**
 * 商品咨询会话
 */
public class EsChatSession extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long sessionId;
    private Long goodsId;
    private Long buyerId;
    private Long sellerId;
    private Long lastMessageId;
    private String lastMessageContent;
    private Long lastSenderId;
    private Integer buyerUnread;
    private Integer sellerUnread;

    private EsGoods goods;
    private String buyerNickName;
    private String sellerNickName;

    public Long getSessionId()
    {
        return sessionId;
    }

    public void setSessionId(Long sessionId)
    {
        this.sessionId = sessionId;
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

    public Long getLastMessageId()
    {
        return lastMessageId;
    }

    public void setLastMessageId(Long lastMessageId)
    {
        this.lastMessageId = lastMessageId;
    }

    public String getLastMessageContent()
    {
        return lastMessageContent;
    }

    public void setLastMessageContent(String lastMessageContent)
    {
        this.lastMessageContent = lastMessageContent;
    }

    public Long getLastSenderId()
    {
        return lastSenderId;
    }

    public void setLastSenderId(Long lastSenderId)
    {
        this.lastSenderId = lastSenderId;
    }

    public Integer getBuyerUnread()
    {
        return buyerUnread;
    }

    public void setBuyerUnread(Integer buyerUnread)
    {
        this.buyerUnread = buyerUnread;
    }

    public Integer getSellerUnread()
    {
        return sellerUnread;
    }

    public void setSellerUnread(Integer sellerUnread)
    {
        this.sellerUnread = sellerUnread;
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
}
