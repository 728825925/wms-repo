package com.yueshu.core.system.controller;


import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.entity.SysColumnConfigDO;
import com.yueshu.core.system.service.SysColumnConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/system/column-config")
public class SysColumnConfigController {

    @Autowired
    private SysColumnConfigService columnConfigService;

    //    @SaCheckPermission("system:column-config:list")
    @PostMapping
    public Result<PageResult<SysColumnConfigDO>> listSysColumnConfig(@RequestBody PageQuery<SysColumnConfigDO> sysUserQuery) {
        return Result.success(columnConfigService.listSysColumnConfig(sysUserQuery));
    }

    @PostMapping("batch-update")
    public Result<Void> listSysColumnConfig(@RequestBody List<SysColumnConfigDO> list) {
        columnConfigService.batchUpdateSysColumnConfig(list);
        return Result.success();
    }
}
