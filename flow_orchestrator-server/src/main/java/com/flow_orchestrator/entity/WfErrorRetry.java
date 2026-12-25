package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 异常重试队列 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_error_retry")
public class WfErrorRetry extends BaseEntity {
    /** 关联类型 SERVICE/WEBHOOK/NOTIFY */
    @TableField("ref_type")
    private String refType;
    /** 关联ID */
    @TableField("ref_id")
    private Long refId;
    /** 连接器配置ID */
    @TableField("connector_config_id")
    private Long connectorConfigId;
    /** 失败原因 */
    @TableField("fail_reason")
    private String failReason;
    /** 已重试次数 */
    @TableField("retry_count")
    private Integer retryCount;
    /** 下次重试时间 */
    @TableField("next_retry_time")
    private LocalDateTime nextRetryTime;
    /** 状态 PENDING/RETRYING/RESOLVED/DEAD */
    @TableField("status")
    private String status;
    /** 幂等键 */
    @TableField("idempotency_key")
    private String idempotencyKey;
}
