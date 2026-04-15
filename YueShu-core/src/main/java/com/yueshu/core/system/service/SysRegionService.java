package com.yueshu.core.system.service;

import com.yueshu.core.system.domain.vo.RegionCascaderNodeVO;

import java.util.List;

public interface SysRegionService {
    List<RegionCascaderNodeVO> getRegionCascaderTree();
}
