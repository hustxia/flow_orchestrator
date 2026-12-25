package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 表单版本绑定 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_form_binding")
public class WfFormBinding extends BaseEntity {
    /** 流程版本ID */
    @TableField("process_version_id")
    private Long processVersionId;
    /** 表单模板ID */
    @TableField("form_template_id")
    private Long formTemplateId;
    /** 绑定阶段 START/APPROVE */
    @TableField("bind_stage")
    private String bindStage;
    /** 字段映射JSON */
    @TableField("field_mapping_json")
    private String fieldMappingJson;
}
