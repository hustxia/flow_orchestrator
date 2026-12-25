package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 任务候选人/候选组 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_task_candidate")
public class WfTaskCandidate extends BaseEntity {
    /** 任务ID */
    @TableField("task_id")
    private Long taskId;
    /** 候选类型 USER/GROUP */
    @TableField("candidate_type")
    private String candidateType;
    /** 候选对象ID */
    @TableField("candidate_id")
    private String candidateId;
    /** 分派方式 ANY/ALL/DELEGATE */
    @TableField("assign_mode")
    private String assignMode;
}
