package com.ershou.web.controller.ershou;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ershou.common.core.controller.BaseController;
import com.ershou.common.core.page.TableDataInfo;
import com.ershou.common.utils.SecurityUtils;
import com.ershou.ershou.domain.EsPayRecord;
import com.ershou.ershou.service.IEsPayRecordService;

@RestController
@RequestMapping("/ershou/payRecord")
public class ErshouPayRecordController extends BaseController
{
    @Autowired
    private IEsPayRecordService payRecordService;

    @PreAuthorize("@ss.hasPermi('ershou:pay:list')")
    @GetMapping("/admin/list")
    public TableDataInfo adminList(EsPayRecord query)
    {
        startPage();
        List<EsPayRecord> list = payRecordService.selectAdminList(query);
        return getDataTable(list);
    }

    @GetMapping("/my/list")
    public TableDataInfo myList(EsPayRecord query)
    {
        startPage();
        List<EsPayRecord> list = payRecordService.selectMyList(SecurityUtils.getUserId(), query);
        return getDataTable(list);
    }
}
