package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 流程定义主档 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_process_definition")
public class WfProcessDefinition extends BaseEntity {
    /** 流程编码 */
    @TableField("process_code")
    private String processCode;
    /** 流程名称 */
    @TableField("process_name")
    private String processName;
    /** 分类ID */
    @TableField("category_id")
    private Long categoryId;
    /** 图标 */
    @TableField("icon")
    private String icon;
    /** 负责人ID */
    @TableField("owner_id")
    private String ownerId;
    /** 绑定表单模板ID */
    @TableField("form_template_id")
    private Long formTemplateId;
    /** 默认SLA策略ID(逻辑引用) */
    @TableField("sla_policy_id")
    private Long slaPolicyId;
    /** 启用状态 0停用 1启用 */
    @TableField("enabled")
    private Integer enabled;
    /** 说明 */
    @TableField("description")
    private String description;
}
