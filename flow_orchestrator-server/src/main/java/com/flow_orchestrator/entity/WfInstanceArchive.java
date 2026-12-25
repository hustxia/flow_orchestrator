package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 归档索引 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_instance_archive")
public class WfInstanceArchive extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 归档批次 */
    @TableField("archive_batch")
    private String archiveBatch;
    /** 归档时间 */
    @TableField("archive_time")
    private LocalDateTime archiveTime;
    /** 归档对象存储键 */
    @TableField("object_key")
    private String objectKey;
    /** 原始记录数校验值 */
    @TableField("record_checksum")
    private String recordChecksum;
}
