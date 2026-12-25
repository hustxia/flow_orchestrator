package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 流程参与人映射 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_actor")
public class WfActor extends BaseEntity {
    /** 用户ID */
    @TableField("user_id")
    private String userId;
    /** 显示姓名(冗余展示) */
    @TableField("actor_name")
    private String actorName;
    /** 参与人类型 USER/DELEGATE */
    @TableField("actor_type")
    private String actorType;
    /** 默认租户 */
    @TableField("default_tenant")
    private String defaultTenant;
    /** 状态 0停用 1启用 */
    @TableField("status")
    private Integer status;
}
