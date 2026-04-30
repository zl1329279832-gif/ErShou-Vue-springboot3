package com.ruoyi.framework.websocket;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.service.TokenService;

@Component
public class ChatHandshakeInterceptor implements HandshakeInterceptor
{
    public static final String ATTR_USER_ID = "userId";

    @Autowired
    private TokenService tokenService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
        Map<String, Object> attributes)
    {
        String token = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().getFirst("token");
        if (StringUtils.isEmpty(token))
        {
            return false;
        }
        LoginUser loginUser = tokenService.getLoginUserByToken(token);
        if (loginUser == null || loginUser.getUserId() == null)
        {
            return false;
        }
        tokenService.verifyToken(loginUser);
        attributes.put(ATTR_USER_ID, loginUser.getUserId());
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
        Exception exception)
    {
    }
}
