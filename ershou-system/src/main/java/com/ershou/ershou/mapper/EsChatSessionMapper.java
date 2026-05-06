package com.ershou.ershou.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ershou.ershou.domain.EsChatSession;

public interface EsChatSessionMapper
{
    EsChatSession selectSessionById(Long sessionId);

    EsChatSession selectSessionByGoodsBuyerSeller(@Param("goodsId") Long goodsId, @Param("buyerId") Long buyerId,
        @Param("sellerId") Long sellerId);

    List<EsChatSession> selectSessionListByUserId(@Param("userId") Long userId);

    int insertSession(EsChatSession session);

    int updateLastMessage(@Param("sessionId") Long sessionId, @Param("messageId") Long messageId,
        @Param("content") String content, @Param("senderId") Long senderId, @Param("receiverId") Long receiverId);

    int clearUnread(@Param("sessionId") Long sessionId, @Param("userId") Long userId);
}
