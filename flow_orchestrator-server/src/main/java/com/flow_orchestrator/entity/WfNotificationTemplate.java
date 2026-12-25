package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 通知模板 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_notification_template")
public class WfNotificationTemplate extends BaseEntity {
    /** 模板编码 */
    @TableField("template_code")
    private String templateCode;
    /** 模板名称 */
    @TableField("template_name")
    private String templateName;
    /** 渠道 INBOX/EMAIL/SMS/WECOM */
    @TableField("channel")
    private String channel;
    /** 标题模板 */
    @TableField("title_template")
    private String titleTemplate;
    /** 正文模板 */
    @TableField("content_template")
    private String contentTemplate;
    /** 触发事件 TASK_ARRIVE/OVERDUE/FINISHED */
    @TableField("trigger_event")
    private String triggerEvent;
    /** 启用状态 */
    @TableField("enabled")
    private Integer enabled;
}
