package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 表单模板 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_form_template")
public class WfFormTemplate extends BaseEntity {
    /** 表单编码 */
    @TableField("form_code")
    private String formCode;
    /** 表单名称 */
    @TableField("form_name")
    private String formName;
    /** 表单类型 START/APPROVE */
    @TableField("form_type")
    private String formType;
    /** 布局JSON */
    @TableField("layout_json")
    private String layoutJson;
    /** 启用状态 */
    @TableField("enabled")
    private Integer enabled;
}
