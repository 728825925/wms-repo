package com.yueshu.system.vo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeptTreeVO {
    private Long id;
    private Long parentId;
    private String name;
    private Integer orderNum;
    private List<DeptTreeVO> children;
}
