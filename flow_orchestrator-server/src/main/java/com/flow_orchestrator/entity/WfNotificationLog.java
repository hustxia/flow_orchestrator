package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 通知发送日志 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_notification_log")
public class WfNotificationLog extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 任务ID */
    @TableField("task_id")
    private Long taskId;
    /** 接收人ID */
    @TableField("receiver_id")
    private String receiverId;
    /** 模板ID */
    @TableField("template_id")
    private Long templateId;
    /** 渠道 */
    @TableField("channel")
    private String channel;
    /** 发送状态 PENDING/SUCCESS/FAILED */
    @TableField("send_status")
    private String sendStatus;
    /** 失败原因 */
    @TableField("fail_reason")
    private String failReason;
    /** 发送时间 */
    @TableField("send_time")
    private LocalDateTime sendTime;
    /** 幂等键 */
    @TableField("idempotency_key")
    private String idempotencyKey;
}
