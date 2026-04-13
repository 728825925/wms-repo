package com.yueshu.core.system.enumclass;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.system.constant.BaseEnum;
import com.yueshu.core.system.domain.entity.DictItemDO;
import com.yueshu.core.system.domain.entity.DictTypeDO;
import com.yueshu.core.system.mapper.DictItemMapper;
import com.yueshu.core.system.mapper.DictTypeMapper;
import com.yueshu.core.system.service.impl.DictItemServiceImpl;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
public class InitRunner implements ApplicationRunner {

    @Autowired
    private DictTypeMapper dictTypeMapper;

    @Autowired
    private DictItemMapper dictItemMapper;

    @Autowired
    private DictItemServiceImpl dictItemServiceImpl;
    @Override
    public void run(ApplicationArguments args) throws Exception {
        initDict();
        dictItemServiceImpl.preloadAllDictItemsToRedis();
    }

    @Transactional(rollbackFor = Exception.class)
    public void initDict() {
        // 1. 扫描所有 BaseEnum 的枚举实现
        Reflections reflections = new Reflections("com.yueshu", Scanners.SubTypes);
        Set<Class<? extends BaseEnum>> enumClasses = reflections.getSubTypesOf(BaseEnum.class);

        // 2. 按 dictCode 分组：Map<dictCode, List<BaseEnum>>
        Map<String, List<BaseEnum>> dictCodeToEnums = new HashMap<>();
        for (Class<? extends BaseEnum> enumClass : enumClasses) {
            if (!enumClass.isEnum()) continue;

            BaseEnum[] constants = enumClass.getEnumConstants();
            if (constants == null || constants.length == 0) continue;

            String dictCode = constants[0].getDictCode();
            dictCodeToEnums.computeIfAbsent(dictCode, k -> new ArrayList<>())
                    .addAll(Arrays.asList(constants));
        }

        // 3. 遍历每个 dictCode，检查并初始化
        for (Map.Entry<String, List<BaseEnum>> entry : dictCodeToEnums.entrySet()) {
            String dictCode = entry.getKey();
            List<BaseEnum> enumItems = entry.getValue();

            LambdaQueryWrapper<DictTypeDO> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DictTypeDO::getTypeCode, dictCode);
            // 查询是否已存在该字典类型
            List<DictTypeDO> existingType = dictTypeMapper.selectList(wrapper);
            if (!existingType.isEmpty()) {
                System.out.println("字典类型已存在，跳过: " + dictCode);
                continue;
            }

            // 获取字典名称（可从任意一个枚举项获取，或约定第一个）
            String dictName = enumItems.get(0).getDictName();
            // 插入字典类型
            DictTypeDO newType = new DictTypeDO();
            newType.setTypeCode(dictCode);
            newType.setTypeName(dictName);

            dictTypeMapper.insert(newType);

            // 插入字典项
            List<DictItemDO> items = new ArrayList<>();
            for (BaseEnum e : enumItems) {
                DictItemDO item = new DictItemDO();
                item.setTypeId(newType.getId());
                item.setItemValue(e.getValue());
                item.setItemCode(e.getValue());
                item.setItemName(e.getLabel());
                item.setSort(0);
                items.add(item);
            }
            dictItemMapper.insert(items);
        }
    }
}