package com.ruoyi.ershou.service;

import java.util.List;
import com.ruoyi.ershou.domain.EsChatMessage;
import com.ruoyi.ershou.domain.EsChatSession;

public interface IEsChatService
{
    EsChatSession createOrGetSession(Long goodsId, Long buyerId);

    List<EsChatSession> selectMySessions(Long userId);

    List<EsChatMessage> selectMessages(Long sessionId, Long userId);

    EsChatMessage sendMessage(Long userId, Long sessionId, String content);

    int markRead(Long sessionId, Long userId);
}
