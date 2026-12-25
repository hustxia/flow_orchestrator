package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 连接器目录 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_connector")
public class WfConnector extends BaseEntity {
    /** 连接器编码 */
    @TableField("connector_code")
    private String connectorCode;
    /** 连接器名称 */
    @TableField("connector_name")
    private String connectorName;
    /** 类型 HTTP/WEBHOOK/SCRIPT/MESSAGE */
    @TableField("connector_type")
    private String connectorType;
    /** 认证方式 NONE/BEARER/BASIC/HMAC */
    @TableField("auth_type")
    private String authType;
    /** 超时毫秒 */
    @TableField("timeout_ms")
    private Integer timeoutMs;
    /** 启用状态 */
    @TableField("enabled")
    private Integer enabled;
}
