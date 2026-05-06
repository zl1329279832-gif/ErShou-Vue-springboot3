package com.ershou.ershou.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ershou.ershou.domain.EsChatMessage;

public interface EsChatMessageMapper
{
    EsChatMessage selectMessageById(Long messageId);

    List<EsChatMessage> selectMessagesBySessionId(@Param("sessionId") Long sessionId);

    int insertMessage(EsChatMessage message);

    int markSessionMessagesRead(@Param("sessionId") Long sessionId, @Param("userId") Long userId);
}
