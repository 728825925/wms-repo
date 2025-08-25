package com.yueshu.system.vo;

import com.yueshu.system.entity.SysMenuDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuTreeVO {
    private Long id;
    private Long parentId;
    private String title;
    private String path;
    private String name;
    private SysMenuDO.MenuType menuType;
    private String component;
    private String perms;
    private String icon;
    private Integer order;
    private Integer visible;

    private List<MenuTreeVO> children;
}