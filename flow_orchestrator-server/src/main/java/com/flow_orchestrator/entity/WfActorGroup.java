package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 参与人组映射 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_actor_group")
public class WfActorGroup extends BaseEntity {
    /** 分组编码 */
    @TableField("group_code")
    private String groupCode;
    /** 分组名称 */
    @TableField("group_name")
    private String groupName;
    /** 组类型 ORG/ROLE/POSITION */
    @TableField("group_type")
    private String groupType;
    /** 来源系统 */
    @TableField("source_system")
    private String sourceSystem;
    /** 外部主键 */
    @TableField("external_id")
    private String externalId;
}
