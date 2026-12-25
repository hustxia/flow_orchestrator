package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 流程实例业务主档 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_instance")
public class WfInstance extends BaseEntity {
    /** 流程定义ID */
    @TableField("process_definition_id")
    private Long processDefinitionId;
    /** 流程版本ID(版本锁定) */
    @TableField("process_version_id")
    private Long processVersionId;
    /** Activiti实例ID */
    @TableField("activiti_instance_id")
    private String activitiInstanceId;
    /** 业务关联键 */
    @TableField("business_key")
    private String businessKey;
    /** 业务类型 */
    @TableField("biz_type")
    private String bizType;
    /** 业务单据ID */
    @TableField("biz_id")
    private String bizId;
    /** 发起人ID */
    @TableField("starter_id")
    private String starterId;
    /** 实例标题 */
    @TableField("title")
    private String title;
    /** 状态 RUNNING/COMPLETED/REJECTED/WITHDRAWN */
    @TableField("status")
    private String status;
    /** 当前节点键 */
    @TableField("current_node_key")
    private String currentNodeKey;
    /** SLA截止时间 */
    @TableField("sla_deadline")
    private LocalDateTime slaDeadline;
    /** 结束时间 */
    @TableField("end_time")
    private LocalDateTime endTime;
    /** 幂等键 */
    @TableField("idempotency_key")
    private String idempotencyKey;
}
