package com.yueshu.core.notification.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_user")
@Accessors(chain = true)
@Builder
public class Message extends BaseDO {

    @TableField("sender_id")
    @Meta(
            label = "发送者ID",
            visible = true,
            isSearchCondition = true
    )
    private Long senderId;

    @TableField("receiver_id")
    @Meta(
            label = "接收者ID",
            visible = true,
            isSearchCondition = true
    )
    private Long receiverId;

    @TableField("title")
    @Meta(
            label = "消息标题",
            visible = true,
            isSearchCondition = true
    )
    private String title;

    @TableField("content")
    @Meta(
            label = "消息内容",
            visible = true,
            width = 300
    )
    private String content;




    @TableField("biz_id")
    @Meta(
            label = "业务ID",
            visible = true
    )
    private Long bizId;
}
