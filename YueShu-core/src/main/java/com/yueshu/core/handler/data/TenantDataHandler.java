package com.yueshu.core.handler.data;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.yueshu.core.context.TenantContext;
import com.yueshu.core.context.UserContext;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TenantDataHandler implements TenantLineHandler {

    @Override
    public Expression getTenantId() {
        var user = UserContext.getCurrentUser();
        if (user == null) {
            return null;
        }
        Long tenantId = user.getTenantId();
        if (tenantId == null || tenantId == 0L) {
            // 跳过多租户过滤
            return null;
        }
        return new LongValue(tenantId);
    }

    @Override
    public String getTenantIdColumn() {
        return "tenant_id";
    }

    @Override
    public boolean ignoreTable(String tableName) {
        // 上下文获取忽略租户id标识
        if (TenantContext.isIgnoreTenant()) {
            return true;
        }

        List<String> sysTenantTable = List.of(
                "sys_menu",
                "sys_role_menu",
                "sys_column_config",
//                "sys_user_role",
                "sys_dict_type",
                "sys_dict_item",
                "sys_region"
        );
        var user = UserContext.getCurrentUser();
        // 登录情况 或者没有租户 或者是平台管理员情况
        if (user == null || user.getTenantId() == null || user.getTenantId() == 0L) {
            return true;
        }

        // 系统表、租户表、字典表等全局表，不加 tenant_id 过滤
        return sysTenantTable.contains(tableName);
    }
}
