package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** SLA 超时记录 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_sla_breach")
public class WfSlaBreach extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 任务ID */
    @TableField("task_id")
    private Long taskId;
    /** 策略ID */
    @TableField("policy_id")
    private Long policyId;
    /** 超时分钟数 */
    @TableField("overdue_minutes")
    private Integer overdueMinutes;
    /** 处理动作 */
    @TableField("handle_action")
    private String handleAction;
    /** 升级对象ID */
    @TableField("escalate_user_id")
    private String escalateUserId;
    /** 发现时间 */
    @TableField("detected_time")
    private LocalDateTime detectedTime;
}
