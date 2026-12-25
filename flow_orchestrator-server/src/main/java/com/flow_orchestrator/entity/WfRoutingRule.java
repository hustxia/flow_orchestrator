package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 动态审批人路由 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_routing_rule")
public class WfRoutingRule extends BaseEntity {
    /** 流程版本ID */
    @TableField("process_version_id")
    private Long processVersionId;
    /** BPMN节点ID */
    @TableField("bpmn_node_id")
    private String bpmnNodeId;
    /** 规则名称 */
    @TableField("rule_name")
    private String ruleName;
    /** 条件表达式 */
    @TableField("expression")
    private String expression;
    /** 候选人来源 GROUP/USER/EXPRESSION */
    @TableField("candidate_source_type")
    private String candidateSourceType;
    /** 候选人组ID */
    @TableField("candidate_group_id")
    private String candidateGroupId;
    /** 回退策略 ADMIN/REJECT */
    @TableField("fallback_strategy")
    private String fallbackStrategy;
    /** 优先级 */
    @TableField("priority")
    private Integer priority;
    /** 启用状态 */
    @TableField("enabled")
    private Integer enabled;
}
