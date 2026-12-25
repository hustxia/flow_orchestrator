package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 服务任务执行日志 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_service_execution")
public class WfServiceExecution extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** Activiti执行ID */
    @TableField("activiti_execution_id")
    private String activitiExecutionId;
    /** BPMN节点ID */
    @TableField("bpmn_node_id")
    private String bpmnNodeId;
    /** 连接器配置ID */
    @TableField("connector_config_id")
    private Long connectorConfigId;
    /** 请求摘要 */
    @TableField("request_digest")
    private String requestDigest;
    /** 响应摘要 */
    @TableField("response_digest")
    private String responseDigest;
    /** 请求载荷JSON */
    @TableField("request_payload")
    private String requestPayload;
    /** 响应载荷JSON */
    @TableField("response_payload")
    private String responsePayload;
    /** 状态 PENDING/RUNNING/SUCCESS/FAILED/RETRYING */
    @TableField("exec_status")
    private String execStatus;
    /** 已重试次数 */
    @TableField("retry_count")
    private Integer retryCount;
    /** 耗时毫秒 */
    @TableField("duration_ms")
    private Integer durationMs;
    /** 错误信息 */
    @TableField("error_msg")
    private String errorMsg;
    /** 幂等键 */
    @TableField("idempotency_key")
    private String idempotencyKey;
}
