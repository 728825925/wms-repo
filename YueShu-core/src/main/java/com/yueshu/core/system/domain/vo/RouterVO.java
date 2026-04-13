package com.yueshu.core.system.domain.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.yueshu.core.system.enumclass.MenuType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
public class RouterVO {
    @JSONField(serialize = false)
    private Long id;
    @JSONField(serialize = false)
    private Long parentId;
    private String path;
    private String name;
    private String component;
    private MenuType menuType;
    private Meta meta = new Meta();
    private String createBy;
    private LocalDateTime createTime;
    private String updateBy;
    private LocalDateTime updateTime;
    private Boolean hasPerm;
    // 乐观锁
    private List<RouterVO> children = new ArrayList<>();

    public String getTitle() {
        return meta.title;
    }

    public String getIcon() {
        return meta.icon;
    }

    public Integer getVisible() {
        return meta.visible;
    }

    public String getPerms() {
        return meta.perms;
    }

    public Integer order() {
        return meta.order;
    }


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Accessors(chain = true)
    public static class Meta {
        private String title;
        private String icon;
        private Integer visible;
        private String perms;
        private Integer order = 1;
        private Boolean requiresLayout = false;
        private Boolean keepAlive = false;
    }
}
