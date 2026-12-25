package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 实例变量快照 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_instance_variable")
public class WfInstanceVariable extends BaseEntity {
    /** 实例ID */
    @TableField("instance_id")
    private Long instanceId;
    /** 变量键 */
    @TableField("var_key")
    private String varKey;
    /** 变量类型 STRING/NUMBER/DATE/BOOLEAN */
    @TableField("var_type")
    private String varType;
    /** 变量值文本 */
    @TableField("value_text")
    private String valueText;
    /** 变量值数值 */
    @TableField("value_num")
    private BigDecimal valueNum;
    /** 变量值时间 */
    @TableField("value_time")
    private LocalDateTime valueTime;
    /** 来源 START/APPROVE/SERVICE */
    @TableField("source")
    private String source;
    /** 版本序号 */
    @TableField("version_seq")
    private Integer versionSeq;
}
