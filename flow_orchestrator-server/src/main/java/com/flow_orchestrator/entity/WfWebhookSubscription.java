package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 外部回调订阅 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_webhook_subscription")
public class WfWebhookSubscription extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 节点键 */
    @TableField("node_key")
    private String nodeKey;
    /** 订阅令牌 */
    @TableField("subscribe_token")
    private String subscribeToken;
    /** 回调URL */
    @TableField("callback_url")
    private String callbackUrl;
    /** 期望状态 */
    @TableField("expected_status")
    private String expectedStatus;
    /** 过期时间 */
    @TableField("expire_time")
    private LocalDateTime expireTime;
    /** 已回调次数 */
    @TableField("callback_count")
    private Integer callbackCount;
}
