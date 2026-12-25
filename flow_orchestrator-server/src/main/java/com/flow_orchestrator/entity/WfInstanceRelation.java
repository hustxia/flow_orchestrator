package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 父子实例关联 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_instance_relation")
public class WfInstanceRelation extends BaseEntity {
    /** 父实例ID */
    @TableField("parent_instance_id")
    private Long parentInstanceId;
    /** 子实例ID */
    @TableField("child_instance_id")
    private Long childInstanceId;
    /** 关联类型 SUB_PROCESS/TRIGGER/COMPENSATION */
    @TableField("relation_type")
    private String relationType;
    /** 关联键 */
    @TableField("relation_key")
    private String relationKey;
}
