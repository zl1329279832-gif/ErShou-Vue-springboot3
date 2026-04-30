package com.ruoyi.web.controller.ershou;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.ershou.domain.EsChatMessage;
import com.ruoyi.ershou.domain.EsChatSendRequest;
import com.ruoyi.ershou.domain.EsChatSession;
import com.ruoyi.ershou.service.IEsChatService;

@RestController
@RequestMapping("/ershou/chat")
public class ErshouChatController extends BaseController
{
    @Autowired
    private IEsChatService chatService;

    @PostMapping("/session/{goodsId}")
    public AjaxResult createSession(@PathVariable Long goodsId)
    {
        EsChatSession session = chatService.createOrGetSession(goodsId, SecurityUtils.getUserId());
        return success(session);
    }

    @GetMapping("/sessions")
    public AjaxResult sessions()
    {
        List<EsChatSession> list = chatService.selectMySessions(SecurityUtils.getUserId());
        return success(list);
    }

    @GetMapping("/messages/{sessionId}")
    public TableDataInfo messages(@PathVariable Long sessionId)
    {
        startPage();
        List<EsChatMessage> list = chatService.selectMessages(sessionId, SecurityUtils.getUserId());
        return getDataTable(list);
    }

    @PostMapping("/message")
    public AjaxResult sendMessage(@Validated @RequestBody EsChatSendRequest request)
    {
        EsChatMessage message = chatService.sendMessage(SecurityUtils.getUserId(), request.getSessionId(), request.getContent());
        return success(message);
    }

    @PutMapping("/read/{sessionId}")
    public AjaxResult read(@PathVariable Long sessionId)
    {
        return toAjax(chatService.markRead(sessionId, SecurityUtils.getUserId()));
    }
}
