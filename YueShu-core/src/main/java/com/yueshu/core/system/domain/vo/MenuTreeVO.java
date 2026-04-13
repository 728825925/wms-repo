package com.yueshu.core.system.domain.vo;

import com.yueshu.core.system.enumclass.MenuType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MenuTreeVO {
    private Long id;
    private Long parentId;
    private String title;
    private String path;
    private MenuType menuType;
    private String perms;
    private Integer order;
    private List<MenuTreeVO> children = new ArrayList<>();
}
