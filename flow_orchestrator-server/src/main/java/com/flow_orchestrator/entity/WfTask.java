package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 业务任务视图 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_task")
public class WfTask extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** Activiti任务ID */
    @TableField("activiti_task_id")
    private String activitiTaskId;
    /** 节点键 */
    @TableField("node_key")
    private String nodeKey;
    /** 节点名称 */
    @TableField("node_name")
    private String nodeName;
    /** 任务标题 */
    @TableField("task_title")
    private String taskTitle;
    /** 状态 PENDING/COMPLETED/CANCELLED/TRANSFERRED */
    @TableField("task_status")
    private String taskStatus;
    /** 签收人ID */
    @TableField("assignee_id")
    private String assigneeId;
    /** 到达时间 */
    @TableField("arrive_time")
    private LocalDateTime arriveTime;
    /** 完成时间 */
    @TableField("finish_time")
    private LocalDateTime finishTime;
    /** SLA截止时间 */
    @TableField("sla_deadline")
    private LocalDateTime slaDeadline;
    /** 幂等键 */
    @TableField("idempotency_key")
    private String idempotencyKey;
}
