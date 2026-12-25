package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 转办/加签记录 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_task_transfer")
public class WfTaskTransfer extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 原任务ID */
    @TableField("from_task_id")
    private Long fromTaskId;
    /** 新任务ID */
    @TableField("to_task_id")
    private Long toTaskId;
    /** 操作类型 TRANSFER/ADD_SIGN */
    @TableField("op_type")
    private String opType;
    /** 原处理人ID */
    @TableField("from_user_id")
    private String fromUserId;
    /** 目标处理人ID */
    @TableField("to_user_id")
    private String toUserId;
    /** 原因 */
    @TableField("reason")
    private String reason;
}
