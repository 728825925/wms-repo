package com.yueshu.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckEL;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import com.yueshu.core.system.domain.dto.TenantCreateDTO;
import com.yueshu.core.system.domain.dto.TenantUpdateDTO;
import com.yueshu.core.system.domain.entity.TenantDO;
import com.yueshu.core.system.service.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author yuetao
 */
@RestController
@RequestMapping("/system/tenant")
public class TenantController extends BaseController<TenantDO, TenantCreateDTO, TenantUpdateDTO> {
    @Autowired
    private TenantService tenantService;

    @Override
    public String getPermissionPrefix() {
        return "tenant";
    }

    @Override
    public List<SFunction<TenantDO, ?>> uniqueField() {
        return List.of(TenantDO::getTenantCode);
    }

    @PostMapping("/base-add")
    @SaCheckEL("stp.checkPermission(this.getPermissionPrefix()+':add')")
    @Operation(summary = "初始化租户 管理员")
    @Override
    public Result<Void> create(@Valid @RequestBody TenantCreateDTO createDTO) {
        tenantService.initTenant(createDTO);
        return Result.success();
    }
}
