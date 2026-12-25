package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 操作审计(不可变) */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_process_audit")
public class WfProcessAudit extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 任务ID */
    @TableField("task_id")
    private Long taskId;
    /** 操作人ID */
    @TableField("operator_id")
    private String operatorId;
    /** 操作类型 */
    @TableField("action_type")
    private String actionType;
    /** 操作前快照JSON */
    @TableField("before_snapshot")
    private String beforeSnapshot;
    /** 操作后快照JSON */
    @TableField("after_snapshot")
    private String afterSnapshot;
    /** 请求追踪ID */
    @TableField("trace_id")
    private String traceId;
    /** 操作时间 */
    @TableField("action_time")
    private LocalDateTime actionTime;
}
