package com.yueshu.core.context;

import com.yueshu.core.system.domain.entity.SysUserDO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class UserContext {
    private static final ThreadLocal<LoginUser> CURRENT_USER = new ThreadLocal<>();

    public static void setCurrentUser(LoginUser loginUser) {
        CURRENT_USER.set(loginUser);
    }

    public static LoginUser getCurrentUser() {
        return CURRENT_USER.get() == null ? new LoginUser(new SysUserDO()) : CURRENT_USER.get();
    }

    public static void clear() {
        CURRENT_USER.remove(); // 必须手动清理！
    }


    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LoginUser {
        private SysUserDO user;

        public Long getId() {
            return getUser().getId();
        }

        public Long getTenantId() {
            return getUser().getTenantId();
        }

        public Long getBindDeptId() {
            return getUser().getBindDeptId();
        }

        public String getUsername() {
            return getUser().getUsername() == null ? "未登录用户" : getUser().getUsername();
        }

        public String getRealName() {
            return getUser().getRealName() == null ? "未登录用户" : getUser().getRealName();
        }

        public String getUserNameAndRealName() {
            return getUser().getUserNameAndRealName();
        }
    }


}
