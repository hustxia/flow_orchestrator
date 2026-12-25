package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 流程发起权限 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_process_grant")
public class WfProcessGrant extends BaseEntity {
    /** 流程定义ID */
    @TableField("process_definition_id")
    private Long processDefinitionId;
    /** 授权对象类型 USER/GROUP/ALL */
    @TableField("grant_type")
    private String grantType;
    /** 授权对象ID */
    @TableField("grant_target_id")
    private String grantTargetId;
    /** 权限类型 START/VIEW_ALL/MANAGE */
    @TableField("permission_type")
    private String permissionType;
    /** 生效时间 */
    @TableField("effective_from")
    private LocalDateTime effectiveFrom;
    /** 失效时间 */
    @TableField("effective_to")
    private LocalDateTime effectiveTo;
}
