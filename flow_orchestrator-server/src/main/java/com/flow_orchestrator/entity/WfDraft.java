package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 发起草稿 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_draft")
public class WfDraft extends BaseEntity {
    /** 流程定义ID */
    @TableField("process_definition_id")
    private Long processDefinitionId;
    /** 发起人ID */
    @TableField("starter_id")
    private String starterId;
    /** 草稿标题 */
    @TableField("title")
    private String title;
    /** 表单数据JSON */
    @TableField("form_data_json")
    private String formDataJson;
    /** 业务类型 */
    @TableField("biz_type")
    private String bizType;
    /** 业务单据ID */
    @TableField("biz_id")
    private String bizId;
}
