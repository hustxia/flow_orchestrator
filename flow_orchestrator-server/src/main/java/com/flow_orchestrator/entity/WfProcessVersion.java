package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 流程版本 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_process_version")
public class WfProcessVersion extends BaseEntity {
    /** 流程定义ID */
    @TableField("process_definition_id")
    private Long processDefinitionId;
    /** 版本号 */
    @TableField("version_no")
    private Integer versionNo;
    /** BPMN 2.0 XML */
    @TableField("bpmn_xml")
    private String bpmnXml;
    /** BPMN XML摘要 */
    @TableField("bpmn_sha256")
    private String bpmnSha256;
    /** Activiti部署ID */
    @TableField("activiti_deployment_id")
    private String activitiDeploymentId;
    /** Activiti流程定义ID */
    @TableField("activiti_process_def_id")
    private String activitiProcessDefId;
    /** Activiti流程定义KEY */
    @TableField("process_def_key")
    private String processDefKey;
    /** 发布状态 DRAFT/PUBLISHED/ARCHIVED */
    @TableField("publish_status")
    private String publishStatus;
    /** 变更说明 */
    @TableField("change_note")
    private String changeNote;
    /** 发布人 */
    @TableField("published_by")
    private String publishedBy;
    /** 发布时间 */
    @TableField("published_time")
    private LocalDateTime publishedTime;
}
