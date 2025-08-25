package com.yueshu.core.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.yueshu.core.context.UserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AuditMetaObjectHandler implements MetaObjectHandler {
    private final String createBy = "createBy";
    private final String updateBy = "updateBy";
    private final String createTime = "createTime";
    private final String updateTime = "updateTime";
    private final String system = "system";

    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, createBy, String.class, getCurrentUsername());
        this.strictInsertFill(metaObject, updateBy, String.class, getCurrentUsername());
        this.strictInsertFill(metaObject, createTime, LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, updateTime, LocalDateTime.class, LocalDateTime.now());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, updateBy, String.class, getCurrentUsername());
        this.strictUpdateFill(metaObject, updateTime, LocalDateTime.class, LocalDateTime.now());
    }

    private String getCurrentUsername() {
        String username = UserContext.getCurrentUser();
        return username == null ? system : username;
    }
}
