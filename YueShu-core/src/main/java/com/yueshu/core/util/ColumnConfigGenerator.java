package com.yueshu.core.util;

import com.yueshu.core.system.domain.entity.SysColumnConfigDO;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class ColumnConfigGenerator {
    public static List<Field> getAllFields(Class<?> clazz) {
        return new ArrayList<>(Arrays.asList(clazz.getDeclaredFields()));
    }

    public static List<SysColumnConfigDO> generateFromEntity(Class<?> entityClass) {
        List<Field> fields = Stream.concat(
                getAllFields(BaseDO.class).stream(),
                getAllFields(entityClass).stream()
        ).toList();

        return fields.stream().map(field -> {
            String[] packages = entityClass.getName().split("\\.");
            String entityName = packages[packages.length - 1];
            SysColumnConfigDO config = new SysColumnConfigDO();
            config.setTableCode(entityName);
            config.setClassName(entityName);
            config.setField(field.getName());
            config.setLabel(field.getName());
            config.setType(resolveColumnType(field.getType()));
            // 新增：反射获取@Tag注解
            Meta meta = field.getAnnotation(Meta.class);
            if (meta != null) {
                if (StringUtils.hasText(meta.dictCode())) {
                    config.setType("select");
                }
                if (StringUtils.hasText(meta.type())) {
                    config.setType(meta.type());
                }
                config.setLabel(meta.label());
                config.setVisible(meta.visible());
                config.setSort(meta.sort());
                config.setWidth(meta.width());
                config.setAlign(meta.align());
                config.setDictCode(meta.dictCode());
                config.setIsSearchCondition(meta.isSearchCondition());
                config.setSearchSort(meta.searchSort());
                config.setIsAddForm(meta.isAddForm());
                config.setAddSort(meta.addSort());
                config.setIsEditForm(meta.isEditForm());
                config.setEditSort(meta.editSort());
                config.setAddRequired(meta.addRequired());
                config.setEditRequired(meta.editRequired());
                config.setRegex(StringUtils.hasText(meta.regex()) ? meta.regex() : null);
                config.setValidFailMsg(meta.validFailMsg());
                config.setSelectApi(meta.selectApi());
                config.setSelectLabel(meta.selectLabel());
                config.setSelectValue(meta.selectValue());
            }
            return config;
        }).toList();

    }

    private static String resolveColumnType(Class<?> type) {
        // 1. 基本数值类型
        if (type.isPrimitive() && type != boolean.class) {
            return "input-number";
        }
        // 2. 继承自 Number 的包装类和大数类型
        if (Number.class.isAssignableFrom(type)) {
            return "input-number";
        }
        // 3. 字符串
        if (String.class == type) {
            return "input";
        }
        // 4. 布尔类型
        if (Boolean.class == type || boolean.class == type) {
            return "boolean";
        }
        // 5. 时间类型
        if (type.getName().startsWith("java.time")) {
            return "dateRange";
        }
        // 6. 其他对象
        return "object";
    }
}
