package com.yueshu.core.system.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

import java.util.List;
import java.util.Objects;

public enum DataScope implements BaseEnum {
    DEPT_ALL("DEPT_ALL", "全部部门数据权限"),
    DEPT_WITH_CHILDREN("DEPT_WITH_CHILDREN", "本部门及子部门数据权限"),
    DEPT_ONLY("DEPT_ONLY", "仅本部门数据权限"),
    SELF_ONLY("SELF_ONLY", "仅本人数据权限");
    // mybatis识别value 数据库存字符串
    @EnumValue
    private final String value;
    private final String label;

    DataScope(String value, String label) {
        this.value = value;
        this.label = label;
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public String getDictCode() {
        return "data_scope";
    }
    @Override
    public String getDictName() {
        return "数据范围";
    }

    public static DataScope getMaxDataScope(List<DataScope> scopes) {
        if ((scopes == null) || scopes.isEmpty()) {
            return null;
        }
        // 过滤掉 null 值，然后比较 ordinal (索引越小，权限越大)
        return scopes.stream()
                .filter(Objects::nonNull)
                .min((s1, s2) -> Integer.compare(s1.ordinal(), s2.ordinal()))
                .orElse(null);
    }

}
