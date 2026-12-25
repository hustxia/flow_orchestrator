package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 流程资源文件 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_process_resource")
public class WfProcessResource extends BaseEntity {
    /** 流程版本ID */
    @TableField("process_version_id")
    private Long processVersionId;
    /** 资源类型 IMAGE/FILE/SCRIPT */
    @TableField("resource_type")
    private String resourceType;
    /** 资源名称 */
    @TableField("resource_name")
    private String resourceName;
    /** 对象存储键 */
    @TableField("object_key")
    private String objectKey;
    /** 文件摘要 */
    @TableField("file_digest")
    private String fileDigest;
}
