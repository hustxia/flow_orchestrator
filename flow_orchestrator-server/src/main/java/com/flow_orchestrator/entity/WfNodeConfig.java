package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 节点扩展配置 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_node_config")
public class WfNodeConfig extends BaseEntity {
    /** 流程版本ID */
    @TableField("process_version_id")
    private Long processVersionId;
    /** BPMN节点ID */
    @TableField("bpmn_node_id")
    private String bpmnNodeId;
    /** 节点名称 */
    @TableField("node_name")
    private String nodeName;
    /** 节点类型 USER_TASK/SERVICE_TASK/GATEWAY */
    @TableField("node_type")
    private String nodeType;
    /** 审批人策略 USER/GROUP/EXPRESSION/INITIATOR_LEADER */
    @TableField("assignee_strategy")
    private String assigneeStrategy;
    /** 候选人表达式或组编码 */
    @TableField("candidate_expr")
    private String candidateExpr;
    /** 会签通过比例 */
    @TableField("sign_ratio")
    private BigDecimal signRatio;
    /** 超时分钟 */
    @TableField("timeout_minutes")
    private Integer timeoutMinutes;
    /** 允许动作 */
    @TableField("allowed_actions")
    private String allowedActions;
    /** 驳回目标节点 */
    @TableField("reject_target_node")
    private String rejectTargetNode;
    /** 通知模板ID */
    @TableField("notify_template_id")
    private Long notifyTemplateId;
    /** 字段权限JSON */
    @TableField("field_permissions")
    private String fieldPermissions;
    /** 允许加签 */
    @TableField("allow_add_sign")
    private Integer allowAddSign;
    /** 允许转办 */
    @TableField("allow_transfer")
    private Integer allowTransfer;
}
