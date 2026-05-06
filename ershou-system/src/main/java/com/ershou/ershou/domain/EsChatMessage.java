package com.ershou.ershou.domain;

import com.ershou.common.core.domain.BaseEntity;

/**
 * 商品咨询消息
 */
public class EsChatMessage extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long messageId;
    private Long sessionId;
    private Long goodsId;
    private Long senderId;
    private Long receiverId;
    private String content;
    private String readFlag;

    private String senderNickName;
    private String receiverNickName;

    public Long getMessageId()
    {
        return messageId;
    }

    public void setMessageId(Long messageId)
    {
        this.messageId = messageId;
    }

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

    public Long getSenderId()
    {
        return senderId;
    }

    public void setSenderId(Long senderId)
    {
        this.senderId = senderId;
    }

    public Long getReceiverId()
    {
        return receiverId;
    }

    public void setReceiverId(Long receiverId)
    {
        this.receiverId = receiverId;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public String getReadFlag()
    {
        return readFlag;
    }

    public void setReadFlag(String readFlag)
    {
        this.readFlag = readFlag;
    }

    public String getSenderNickName()
    {
        return senderNickName;
    }

    public void setSenderNickName(String senderNickName)
    {
        this.senderNickName = senderNickName;
    }

    public String getReceiverNickName()
    {
        return receiverNickName;
    }

    public void setReceiverNickName(String receiverNickName)
    {
        this.receiverNickName = receiverNickName;
    }
}
