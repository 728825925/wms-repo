package com.yueshu.core.system.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.system.domain.entity.SysRegionDO;
import com.yueshu.core.system.domain.vo.RegionCascaderNodeVO;
import com.yueshu.core.system.mapper.SysRegionMapper;
import com.yueshu.core.system.service.SysRegionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

@Service
public class SysRegionServiceImpl implements SysRegionService {

    private static final String REGION_CASCADER_CACHE_KEY = "sys:region:cascader:all";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private SysRegionMapper sysRegionMapper;

    @Override
    public List<RegionCascaderNodeVO> getRegionCascaderTree() {
        Object cached = redisTemplate.opsForValue().get(REGION_CASCADER_CACHE_KEY);
        if (cached != null) {
            return JSON.parseArray(JSON.toJSONString(cached), RegionCascaderNodeVO.class);
        }

        List<RegionCascaderNodeVO> tree = buildTreeFromDb();
        redisTemplate.opsForValue().set(REGION_CASCADER_CACHE_KEY, tree, Duration.ofHours(24));
        return tree;
    }

    private List<RegionCascaderNodeVO> buildTreeFromDb() {
        List<SysRegionDO> regions = sysRegionMapper.selectList(
                new LambdaQueryWrapper<SysRegionDO>()
                        .orderByAsc(SysRegionDO::getCode)
        );
        if (regions == null || regions.isEmpty()) {
            return List.of();
        }

        Map<String, RegionCascaderNodeVO> nodeMap = new LinkedHashMap<>();
        List<SysRegionDO> sortedRows = regions.stream()
                .sorted(Comparator
                        .comparing((SysRegionDO r) -> Optional.ofNullable(r.getLevel()).orElse(999))
                        .thenComparing(r -> Optional.ofNullable(r.getCode()).orElse("")))
                .toList();

        for (SysRegionDO row : sortedRows) {
            String code = row.getCode();
            if (code == null) continue;
            nodeMap.put(code, new RegionCascaderNodeVO(
                    row.getCode(),
                    row.getName(),
                    new ArrayList<>()
            ));
        }

        List<RegionCascaderNodeVO> roots = new ArrayList<>();
        for (SysRegionDO row : sortedRows) {
            String code = row.getCode();
            if (code == null) continue;
            RegionCascaderNodeVO self = nodeMap.get(code);
            String parentCode = row.getPcode();
            Integer level = row.getLevel();

            boolean isRoot = (level != null && level == 1) || parentCode == null || "100000".equals(parentCode);
            if (isRoot) {
                roots.add(self);
                continue;
            }

            RegionCascaderNodeVO parent = nodeMap.get(parentCode);
            if (parent == null) {
                roots.add(self);
                continue;
            }
            parent.getChildren().add(self);
        }

        return roots;
    }
}
