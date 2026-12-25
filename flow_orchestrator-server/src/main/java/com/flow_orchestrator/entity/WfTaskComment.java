package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 审批意见 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_task_comment")
public class WfTaskComment extends BaseEntity {
    /** 任务ID */
    @TableField("task_id")
    private Long taskId;
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 操作人ID */
    @TableField("operator_id")
    private String operatorId;
    /** 动作 APPROVE/REJECT/TRANSFER/ADD_SIGN/WITHDRAW/COMMENT */
    @TableField("action")
    private String action;
    /** 意见内容 */
    @TableField("comment_content")
    private String commentContent;
    /** 附件IDs JSON */
    @TableField("attachment_ids")
    private String attachmentIds;
}
