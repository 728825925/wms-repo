package com.yueshu.core.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegionCascaderNodeVO {
    private String value;
    private String label;
    private List<RegionCascaderNodeVO> children = new ArrayList<>();
}
