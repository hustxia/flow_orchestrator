package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** SLA 策略 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_sla_policy")
public class WfSlaPolicy extends BaseEntity {
    /** 策略编码 */
    @TableField("policy_code")
    private String policyCode;
    /** 策略名称 */
    @TableField("policy_name")
    private String policyName;
    /** 流程定义ID(空=全局) */
    @TableField("process_definition_id")
    private Long processDefinitionId;
    /** 节点键(空=全流程) */
    @TableField("node_key")
    private String nodeKey;
    /** 预警分钟 */
    @TableField("warn_minutes")
    private Integer warnMinutes;
    /** 超时分钟 */
    @TableField("timeout_minutes")
    private Integer timeoutMinutes;
    /** 超时动作 REMIND/AUTO_TRANSFER/ESCALATE */
    @TableField("timeout_action")
    private String timeoutAction;
    /** 升级对象来源 */
    @TableField("escalate_source")
    private String escalateSource;
    /** 启用状态 */
    @TableField("enabled")
    private Integer enabled;
}
