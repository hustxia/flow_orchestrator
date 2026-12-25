package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 委托代理 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_delegation")
public class WfDelegation extends BaseEntity {
    /** 委托人ID */
    @TableField("delegator_id")
    private String delegatorId;
    /** 代理人ID */
    @TableField("delegate_id")
    private String delegateId;
    /** 流程定义ID(NULL=全部) */
    @TableField("process_definition_id")
    private Long processDefinitionId;
    /** 开始时间 */
    @TableField("start_time")
    private LocalDateTime startTime;
    /** 结束时间 */
    @TableField("end_time")
    private LocalDateTime endTime;
    /** 状态 ACTIVE/EXPIRED/REVOKED */
    @TableField("status")
    private String status;
    /** 委托原因 */
    @TableField("reason")
    private String reason;
}
