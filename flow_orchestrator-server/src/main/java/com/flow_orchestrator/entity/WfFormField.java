package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 表单字段 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_form_field")
public class WfFormField extends BaseEntity {
    /** 表单模板ID */
    @TableField("form_template_id")
    private Long formTemplateId;
    /** 字段编码 */
    @TableField("field_code")
    private String fieldCode;
    /** 字段名称 */
    @TableField("field_name")
    private String fieldName;
    /** 字段类型 STRING/NUMBER/DECIMAL/DATE/SELECT/TEXTAREA */
    @TableField("field_type")
    private String fieldType;
    /** 是否必填 */
    @TableField("required")
    private Integer required;
    /** 默认值 */
    @TableField("default_value")
    private String defaultValue;
    /** 校验规则JSON */
    @TableField("validate_rules")
    private String validateRules;
    /** 字典编码 */
    @TableField("dict_code")
    private String dictCode;
    /** 排序号 */
    @TableField("sort_no")
    private Integer sortNo;
}
