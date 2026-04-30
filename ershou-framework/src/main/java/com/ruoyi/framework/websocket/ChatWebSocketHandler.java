package com.ruoyi.framework.websocket;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.ershou.domain.EsChatMessage;
import com.ruoyi.ershou.domain.EsChatSendRequest;
import com.ruoyi.ershou.service.IEsChatService;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler
{
    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketHandler.class);

    private final Map<Long, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();

    @Autowired
    private IEsChatService chatService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
    {
        Long userId = getUserId(session);
        if (userId == null)
        {
            return;
        }
        userSessions.computeIfAbsent(userId, key -> new CopyOnWriteArraySet<>()).add(session);
        sendToSession(session, buildPayload("connected", null, "连接成功"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage textMessage)
    {
        Long userId = getUserId(session);
        if (userId == null)
        {
            sendToSession(session, buildPayload("error", null, "未登录或登录已过期"));
            return;
        }
        try
        {
            EsChatSendRequest request = JSON.parseObject(textMessage.getPayload(), EsChatSendRequest.class);
            EsChatMessage message = chatService.sendMessage(userId, request.getSessionId(), request.getContent());
            Map<String, Object> payload = buildPayload("message", message, "发送成功");
            sendToUser(message.getSenderId(), payload);
            sendToUser(message.getReceiverId(), payload);
        }
        catch (Exception e)
        {
            log.warn("WebSocket 聊天消息发送失败: {}", e.getMessage());
            sendToSession(session, buildPayload("error", null, e.getMessage()));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status)
    {
        removeSession(session);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception)
    {
        log.warn("WebSocket 聊天连接异常: {}", exception.getMessage());
        removeSession(session);
    }

    private Long getUserId(WebSocketSession session)
    {
        Object value = session.getAttributes().get(ChatHandshakeInterceptor.ATTR_USER_ID);
        return value instanceof Long ? (Long) value : null;
    }

    private void sendToUser(Long userId, Map<String, Object> payload)
    {
        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null || sessions.isEmpty())
        {
            return;
        }
        for (WebSocketSession session : sessions)
        {
            sendToSession(session, payload);
        }
    }

    private void sendToSession(WebSocketSession session, Map<String, Object> payload)
    {
        if (session == null || !session.isOpen())
        {
            return;
        }
        try
        {
            session.sendMessage(new TextMessage(JSON.toJSONString(payload)));
        }
        catch (IOException e)
        {
            log.warn("WebSocket 聊天消息推送失败: {}", e.getMessage());
        }
    }

    private Map<String, Object> buildPayload(String type, Object data, String msg)
    {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", type);
        payload.put("code", 200);
        payload.put("msg", msg);
        payload.put("data", data);
        return payload;
    }

    private void removeSession(WebSocketSession session)
    {
        Long userId = getUserId(session);
        if (userId == null)
        {
            return;
        }
        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions != null)
        {
            sessions.remove(session);
            if (sessions.isEmpty())
            {
                userSessions.remove(userId);
            }
        }
    }
}
