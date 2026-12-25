package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 网关条件规则 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_condition_rule")
public class WfConditionRule extends BaseEntity {
    /** 流程版本ID */
    @TableField("process_version_id")
    private Long processVersionId;
    /** BPMN网关节点ID */
    @TableField("bpmn_node_id")
    private String bpmnNodeId;
    /** 分支ID */
    @TableField("branch_id")
    private String branchId;
    /** 条件表达式 */
    @TableField("condition_expr")
    private String conditionExpr;
    /** 说明 */
    @TableField("description")
    private String description;
    /** 优先级 */
    @TableField("priority")
    private Integer priority;
}
