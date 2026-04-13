package com.yueshu.core.notification;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum MessageStatus implements BaseEnum {

    WITHDRAW("WITHDRAW", "撤回"),
    READ("READ", "已读");


    @EnumValue
    private final String value;
    private final String label;

    MessageStatus(String value, String label) {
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
        return "message_status";
    }

    @Override
    public String getDictName() {
        return "私信消息状态";
    }


}
