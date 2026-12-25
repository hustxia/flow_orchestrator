package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 分级审批矩阵 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_approval_matrix")
public class WfApprovalMatrix extends BaseEntity {
    /** 流程定义ID */
    @TableField("process_definition_id")
    private Long processDefinitionId;
    /** 业务域 */
    @TableField("biz_domain")
    private String bizDomain;
    /** 条件字段 */
    @TableField("condition_field")
    private String conditionField;
    /** 比较运算符 GT/GTE/LT/LTE/EQ */
    @TableField("operator")
    private String operator;
    /** 阈值 */
    @TableField("threshold")
    private BigDecimal threshold;
    /** 目标节点键 */
    @TableField("target_node_key")
    private String targetNodeKey;
    /** 审批组ID */
    @TableField("approval_group_id")
    private String approvalGroupId;
    /** 优先级(小优先) */
    @TableField("priority")
    private Integer priority;
    /** 启用状态 */
    @TableField("enabled")
    private Integer enabled;
}
