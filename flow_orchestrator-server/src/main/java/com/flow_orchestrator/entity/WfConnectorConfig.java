package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 连接器实例配置 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_connector_config")
public class WfConnectorConfig extends BaseEntity {
    /** 连接器ID */
    @TableField("connector_id")
    private Long connectorId;
    /** 配置编码 */
    @TableField("config_code")
    private String configCode;
    /** 配置名称 */
    @TableField("config_name")
    private String configName;
    /** 目标地址 */
    @TableField("target_url")
    private String targetUrl;
    /** 请求模板JSON */
    @TableField("request_template")
    private String requestTemplate;
    /** 响应映射JSON */
    @TableField("response_mapping")
    private String responseMapping;
    /** 重试次数 */
    @TableField("retry_count")
    private Integer retryCount;
    /** 重试间隔秒 */
    @TableField("retry_interval_sec")
    private Integer retryIntervalSec;
    /** 幂等策略 HEADER/QUERY */
    @TableField("idempotency_policy")
    private String idempotencyPolicy;
    /** 启用状态 */
    @TableField("enabled")
    private Integer enabled;
}
