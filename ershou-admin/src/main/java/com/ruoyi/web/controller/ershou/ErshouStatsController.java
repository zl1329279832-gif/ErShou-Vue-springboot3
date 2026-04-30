package com.ruoyi.web.controller.ershou;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.ershou.service.IErshouStatsService;

@RestController
@RequestMapping("/ershou/stats")
public class ErshouStatsController extends BaseController
{
    @Autowired
    private IErshouStatsService statsService;

    @PreAuthorize("@ss.hasPermi('ershou:stats:view')")
    @GetMapping("/dashboard")
    public AjaxResult dashboard(@RequestParam(defaultValue = "7") int recentDays)
    {
        return success(statsService.dashboard(recentDays));
    }
}
