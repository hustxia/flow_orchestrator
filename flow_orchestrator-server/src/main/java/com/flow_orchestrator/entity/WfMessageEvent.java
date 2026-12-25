package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 消息事件记录 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_message_event")
public class WfMessageEvent extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 消息名 */
    @TableField("message_name")
    private String messageName;
    /** 业务关联键 */
    @TableField("biz_key")
    private String bizKey;
    /** 载荷JSON */
    @TableField("payload_json")
    private String payloadJson;
    /** 消费状态 PENDING/CONSUMED/FAILED */
    @TableField("consume_status")
    private String consumeStatus;
    /** 消费时间 */
    @TableField("consume_time")
    private LocalDateTime consumeTime;
    /** 幂等键 */
    @TableField("idempotency_key")
    private String idempotencyKey;
}
