package com.ershou.framework.websocket;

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
import com.alibaba.fastjson2.JSONObject;
import com.ershou.common.utils.StringUtils;
import com.ershou.ershou.domain.EsChatMessage;
import com.ershou.ershou.domain.EsChatSendRequest;
import com.ershou.ershou.service.IEsChatService;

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
            JSONObject requestPayload = JSON.parseObject(textMessage.getPayload());
            if (requestPayload == null)
            {
                throw new IllegalArgumentException("消息格式不正确");
            }
            if ("ping".equalsIgnoreCase(requestPayload.getString("type")))
            {
                sendToSession(session, buildPayload("pong", null, "pong"));
                return;
            }
            EsChatSendRequest request = requestPayload.toJavaObject(EsChatSendRequest.class);
            validateRequest(request);
            EsChatMessage message = chatService.sendMessage(userId, request.getSessionId(), request.getContent());
            Map<String, Object> payload = buildPayload("message", message, "发送成功");
            sendToUser(message.getSenderId(), payload);
            sendToUser(message.getReceiverId(), payload);
        }
        catch (Exception e)
        {
            log.warn("WebSocket 聊天消息发送失败: {}", e.getMessage());
            sendToSession(session, buildPayload("error", null, e.getMessage(), 500));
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

    private void validateRequest(EsChatSendRequest request)
    {
        if (request == null)
        {
            throw new IllegalArgumentException("消息格式不正确");
        }
        if (request.getSessionId() == null)
        {
            throw new IllegalArgumentException("会话ID不能为空");
        }
        if (StringUtils.isEmpty(StringUtils.trim(request.getContent())))
        {
            throw new IllegalArgumentException("消息内容不能为空");
        }
    }

    private Map<String, Object> buildPayload(String type, Object data, String msg)
    {
        return buildPayload(type, data, msg, 200);
    }

    private Map<String, Object> buildPayload(String type, Object data, String msg, int code)
    {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", type);
        payload.put("code", code);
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
