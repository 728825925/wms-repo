package com.yueshu.core.handler.data;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.yueshu.core.context.UserContext;
import com.yueshu.core.system.domain.entity.SysUserDO;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AuditMetaObjectHandler implements MetaObjectHandler {
    private final String tenantId = "tenantId";
    private final String deptId = "deptId";
    private final String createBy = "createBy";
    private final String updateBy = "updateBy";
    private final String createTime = "createTime";
    private final String updateTime = "updateTime";

    private final String system = "system";

    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, deptId, Long.class, getCurrentUser().getBindDeptId());
        this.strictInsertFill(metaObject, tenantId, Long.class, getCurrentUser().getTenantId());
        this.strictInsertFill(metaObject, createBy, String.class, getCurrentUser().getUserNameAndRealName());
        this.strictInsertFill(metaObject, updateBy, String.class, getCurrentUser().getUserNameAndRealName());
        this.strictInsertFill(metaObject, createTime, LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, updateTime, LocalDateTime.class, LocalDateTime.now());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.setFieldValByName(updateTime, LocalDateTime.now(), metaObject);
        this.setFieldValByName(updateBy, getCurrentUser().getUserNameAndRealName(), metaObject);
    }

    private UserContext.LoginUser getCurrentUser() {
        return UserContext.getCurrentUser() == null ? new UserContext.LoginUser(new SysUserDO()) : UserContext.getCurrentUser();
    }

}
