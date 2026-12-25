package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 对账快照 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_instance_reconcile")
public class WfInstanceReconcile extends BaseEntity {
    /** 对账批次 */
    @TableField("batch_no")
    private String batchNo;
    /** 业务实例数 */
    @TableField("biz_instance_count")
    private Integer bizInstanceCount;
    /** 引擎实例数 */
    @TableField("engine_instance_count")
    private Integer engineInstanceCount;
    /** 业务待办数 */
    @TableField("biz_task_count")
    private Integer bizTaskCount;
    /** 引擎待办数 */
    @TableField("engine_task_count")
    private Integer engineTaskCount;
    /** 变量一致数 */
    @TableField("variable_match_count")
    private Integer variableMatchCount;
    /** 差异明细JSON */
    @TableField("diff_detail")
    private String diffDetail;
    /** 对账结果 PASS/FAIL */
    @TableField("reconcile_result")
    private String reconcileResult;
    /** 对账时间 */
    @TableField("reconcile_time")
    private LocalDateTime reconcileTime;
}
