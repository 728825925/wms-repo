package com.yueshu.core.auth.processor;

import com.yueshu.core.system.domain.entity.SysUserDO;

@FunctionalInterface
public interface LoginPreProcessor {
    void process(SysUserDO user);
}
