package com.yueshu.core.system.service.impl;

import com.yueshu.core.common.LogFormat;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.domain.base.BaseDO;
import com.yueshu.core.system.domain.entity.SysColumnConfigDO;
import com.yueshu.core.system.mapper.SysColumnConfigMapper;
import com.yueshu.core.system.service.SysColumnConfigService;
import com.yueshu.core.util.ColumnConfigGenerator;
import com.yueshu.core.util.PageUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import org.reflections.util.ConfigurationBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SysColumnConfigServiceImpl implements SysColumnConfigService {
    @Autowired
    private SysColumnConfigMapper sysColumnConfigMapper;

    @Autowired
    @Qualifier("initTaskExecutor")
    private Executor taskExecutor;

    private static final Reflections REFLECTIONS = new Reflections(new ConfigurationBuilder()
            .forPackages("") // 空字符串扫描整个类路径
            .addScanners(Scanners.SubTypes));

    public static Set<Class<? extends BaseDO>> scanAllSubclassesOfBaseDO() {
        return REFLECTIONS.getSubTypesOf(BaseDO.class);
    }

    @Override
    @PostConstruct
    public void initColumnConfig() {
        CompletableFuture.runAsync(() -> {
            try {
                SysColumnConfigDO columnConfig = new SysColumnConfigDO();
                List<SysColumnConfigDO> columnConfigs = columnConfig.selectAll();
                Map<String, List<SysColumnConfigDO>> columnConfigMap = columnConfigs.stream().collect(Collectors.groupingBy(SysColumnConfigDO::getClassName));

                Set<Class<? extends BaseDO>> entityClasses = scanAllSubclassesOfBaseDO();
                List<SysColumnConfigDO> columnConfigList = entityClasses.stream().filter(item -> {
                            String packagePath = item.getName();
                            String[] packagePathArr = packagePath.split("\\.");
                            return !columnConfigMap.containsKey(packagePathArr[packagePathArr.length - 1]);
                        })
                        .flatMap(item -> {
                            List<SysColumnConfigDO> configs = ColumnConfigGenerator.generateFromEntity(item);
                            return configs.stream();
                        }).toList();
                sysColumnConfigMapper.insert(columnConfigList);
                log.info(LogFormat.buildSysInfo("更新表格字段配置成功"));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, taskExecutor);
    }

    @Override
    public PageResult<SysColumnConfigDO> listSysColumnConfig(PageQuery<SysColumnConfigDO> query) {
        return PageUtils.buildPage(query, sysColumnConfigMapper::selectPage);
    }

    @Override
    public void batchUpdateSysColumnConfig(List<SysColumnConfigDO> sysColumnConfigDOList) {
        sysColumnConfigMapper.insertOrUpdate(sysColumnConfigDOList);
    }
}
