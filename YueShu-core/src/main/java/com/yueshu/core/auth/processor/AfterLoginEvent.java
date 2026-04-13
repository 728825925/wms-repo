package com.yueshu.core.auth.processor;

import com.yueshu.core.system.domain.entity.SysUserDO;

public interface AfterLoginEvent {
    void afterLogin(SysUserDO user);
}
