package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 指标快照 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_metric_snapshot")
public class WfMetricSnapshot extends BaseEntity {
    /** 统计日期 */
    @TableField("stat_date")
    private LocalDate statDate;
    /** 流程定义ID */
    @TableField("process_definition_id")
    private Long processDefinitionId;
    /** 发起数 */
    @TableField("start_count")
    private Integer startCount;
    /** 完成数 */
    @TableField("finish_count")
    private Integer finishCount;
    /** 平均时长秒 */
    @TableField("avg_duration_sec")
    private BigDecimal avgDurationSec;
    /** 驳回率(%) */
    @TableField("reject_rate")
    private BigDecimal rejectRate;
    /** 超时率(%) */
    @TableField("timeout_rate")
    private BigDecimal timeoutRate;
    /** 服务调用失败率(%) */
    @TableField("service_fail_rate")
    private BigDecimal serviceFailRate;
}
