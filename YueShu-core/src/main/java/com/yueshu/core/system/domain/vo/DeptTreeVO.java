package com.yueshu.core.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author yuetao
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeptTreeVO {
    private Long id;
    private Long parentId;
    private List<DeptTreeVO> children = new ArrayList<>();
    private Long rootId;
    private Integer level;
    private String deptCode;
    //虚拟字段 给前端解构的时候还能保留deptName;
    private String title;
    private String deptName;
    private Integer seq;

    public String getTitle() {
        return deptName;
    }
}
