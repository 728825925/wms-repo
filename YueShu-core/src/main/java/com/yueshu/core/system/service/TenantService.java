package com.yueshu.core.system.service;

import com.yueshu.core.system.domain.dto.TenantCreateDTO;

public interface TenantService {
    void initTenant(TenantCreateDTO dto);
}
