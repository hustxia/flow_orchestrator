package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 任务附件 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_task_attachment")
public class WfTaskAttachment extends BaseEntity {
    /** 任务ID */
    @TableField("task_id")
    private Long taskId;
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 文件名 */
    @TableField("file_name")
    private String fileName;
    /** 对象存储键 */
    @TableField("object_key")
    private String objectKey;
    /** 文件大小(字节) */
    @TableField("file_size")
    private Long fileSize;
    /** 上传者ID */
    @TableField("uploader_id")
    private String uploaderId;
}
