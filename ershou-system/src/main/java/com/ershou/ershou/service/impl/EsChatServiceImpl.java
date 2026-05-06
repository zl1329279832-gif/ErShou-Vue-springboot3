package com.ershou.ershou.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ershou.common.exception.ServiceException;
import com.ershou.common.utils.StringUtils;
import com.ershou.ershou.constant.ErshouConstants;
import com.ershou.ershou.domain.EsChatMessage;
import com.ershou.ershou.domain.EsChatSession;
import com.ershou.ershou.domain.EsGoods;
import com.ershou.ershou.mapper.EsChatMessageMapper;
import com.ershou.ershou.mapper.EsChatSessionMapper;
import com.ershou.ershou.mapper.EsGoodsMapper;
import com.ershou.ershou.service.IEsChatService;

@Service
public class EsChatServiceImpl implements IEsChatService
{
    private static final int MAX_MESSAGE_LENGTH = 1000;

    @Autowired
    private EsChatSessionMapper sessionMapper;

    @Autowired
    private EsChatMessageMapper messageMapper;

    @Autowired
    private EsGoodsMapper goodsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EsChatSession createOrGetSession(Long goodsId, Long buyerId)
    {
        EsGoods goods = goodsMapper.selectEsGoodsById(goodsId);
        if (goods == null || !ErshouConstants.DEL_FLAG_NORMAL.equals(goods.getDelFlag()))
        {
            throw new ServiceException("商品不存在");
        }
        if (goods.getSellerUserId() == null)
        {
            throw new ServiceException("商品卖家不存在");
        }
        if (goods.getSellerUserId().equals(buyerId))
        {
            throw new ServiceException("不能联系自己发布的商品");
        }
        EsChatSession exist = sessionMapper.selectSessionByGoodsBuyerSeller(goodsId, buyerId, goods.getSellerUserId());
        if (exist != null)
        {
            return exist;
        }
        EsChatSession session = new EsChatSession();
        session.setGoodsId(goodsId);
        session.setBuyerId(buyerId);
        session.setSellerId(goods.getSellerUserId());
        sessionMapper.insertSession(session);
        return sessionMapper.selectSessionById(session.getSessionId());
    }

    @Override
    public List<EsChatSession> selectMySessions(Long userId)
    {
        return sessionMapper.selectSessionListByUserId(userId);
    }

    @Override
    public List<EsChatMessage> selectMessages(Long sessionId, Long userId)
    {
        assertSessionParticipant(sessionId, userId);
        return messageMapper.selectMessagesBySessionId(sessionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EsChatMessage sendMessage(Long userId, Long sessionId, String content)
    {
        EsChatSession session = assertSessionParticipant(sessionId, userId);
        String safeContent = StringUtils.trim(content);
        if (StringUtils.isEmpty(safeContent))
        {
            throw new ServiceException("消息内容不能为空");
        }
        if (safeContent.length() > MAX_MESSAGE_LENGTH)
        {
            throw new ServiceException("消息内容不能超过1000个字符");
        }
        Long receiverId = session.getBuyerId().equals(userId) ? session.getSellerId() : session.getBuyerId();
        EsChatMessage message = new EsChatMessage();
        message.setSessionId(sessionId);
        message.setGoodsId(session.getGoodsId());
        message.setSenderId(userId);
        message.setReceiverId(receiverId);
        message.setContent(safeContent);
        message.setReadFlag("0");
        messageMapper.insertMessage(message);
        sessionMapper.updateLastMessage(sessionId, message.getMessageId(), safeContent, userId, receiverId);
        return messageMapper.selectMessageById(message.getMessageId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int markRead(Long sessionId, Long userId)
    {
        assertSessionParticipant(sessionId, userId);
        messageMapper.markSessionMessagesRead(sessionId, userId);
        return sessionMapper.clearUnread(sessionId, userId);
    }

    private EsChatSession assertSessionParticipant(Long sessionId, Long userId)
    {
        if (sessionId == null)
        {
            throw new ServiceException("会话ID不能为空");
        }
        EsChatSession session = sessionMapper.selectSessionById(sessionId);
        if (session == null)
        {
            throw new ServiceException("会话不存在");
        }
        if (!session.getBuyerId().equals(userId) && !session.getSellerId().equals(userId))
        {
            throw new ServiceException("无权访问该会话");
        }
        return session;
    }
}
