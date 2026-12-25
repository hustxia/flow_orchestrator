package com.flow_orchestrator.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flow_orchestrator.common.BizException;
import com.flow_orchestrator.dto.StartProcessDTO;
import com.flow_orchestrator.entity.*;
import com.flow_orchestrator.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.HistoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class RuntimeService {

    private final WfProcessDefinitionMapper definitionMapper;
    private final WfProcessVersionMapper versionMapper;
    private final WfInstanceMapper instanceMapper;
    private final WfInstanceVariableMapper variableMapper;
    private final WfTaskMapper taskMapper;
    private final WfTaskCandidateMapper candidateMapper;
    private final WfTaskCommentMapper commentMapper;
    private final WfNodeConfigMapper nodeConfigMapper;
    private final WfFormBindingMapper formBindingMapper;
    private final WfFormFieldMapper formFieldMapper;
    private final WfProcessAuditMapper auditMapper;
    private final WfServiceExecutionMapper serviceExecutionMapper;
    private final org.activiti.engine.RuntimeService activitiRuntime;
    private final TaskService activitiTaskService;
    private final HistoryService activitiHistory;

    @Transactional(rollbackFor = Exception.class)
    public WfInstance start(StartProcessDTO dto) {
        // 1. 幂等键唯一索引兜底，重复提交返回既有实例
        WfInstance exists = instanceMapper.selectOne(new LambdaQueryWrapper<WfInstance>()
                .eq(WfInstance::getIdempotencyKey, dto.getIdempotencyKey()).last("LIMIT 1"));
        if (exists != null) {
            log.info("Idempotent start hit: {}", dto.getIdempotencyKey());
            return exists;
        }
        WfProcessDefinition def = definitionMapper.selectOne(new LambdaQueryWrapper<WfProcessDefinition>()
                .eq(WfProcessDefinition::getProcessCode, dto.getProcessCode()).last("LIMIT 1"));
        if (def == null) throw new BizException(404, "流程定义不存在：" + dto.getProcessCode());
        if (!Integer.valueOf(1).equals(def.getEnabled())) throw new BizException("流程已停用，无法发起");
        WfProcessVersion version = versionMapper.selectList(new LambdaQueryWrapper<WfProcessVersion>()
                        .eq(WfProcessVersion::getProcessDefinitionId, def.getId())
                        .eq(WfProcessVersion::getPublishStatus, "PUBLISHED")
                        .orderByDesc(WfProcessVersion::getVersionNo))
                .stream().findFirst().orElseThrow(() -> new BizException("流程尚未发布可用版本"));

        Map<String, Object> formData = dto.getFormData() == null ? Map.of() : dto.getFormData();
        validateForm(version.getId(), formData);

        String businessKey = dto.getBizType() + ":" + dto.getBizId();
        WfInstance inst = new WfInstance()
                .setProcessDefinitionId(def.getId()).setProcessVersionId(version.getId())
                .setBusinessKey(businessKey).setBizType(dto.getBizType()).setBizId(dto.getBizId())
                .setStarterId(dto.getOperatorId()).setTitle(dto.getTitle())
                .setStatus("RUNNING").setIdempotencyKey(dto.getIdempotencyKey());
        instanceMapper.insert(inst);

        Map<String, Object> variables = new HashMap<>(formData);
        variables.put("wfProcessVersionId", version.getId());
        variables.put("wfInstanceId", inst.getId());
        variables.put("wfStarterId", dto.getOperatorId());
        variables.put("wfTitle", dto.getTitle());
        ProcessInstance pi = activitiRuntime.startProcessInstanceByKey(version.getProcessDefKey(), businessKey, variables);
        inst.setActivitiInstanceId(pi.getId());
        instanceMapper.updateById(inst);

        saveVariables(inst.getId(), formData, "START");
        syncTasks(pi.getId(), inst.getId(), version.getId());
        audit(inst.getId(), null, dto.getOperatorId(), "START_INSTANCE", null,
                "{\"status\":\"RUNNING\",\"activitiInstanceId\":\"" + pi.getId() + "\"}");
        return inst;
    }

    private void validateForm(Long versionId, Map<String, Object> formData) {
        List<WfFormBinding> bindings = formBindingMapper.selectList(new LambdaQueryWrapper<WfFormBinding>()
                .eq(WfFormBinding::getProcessVersionId, versionId).eq(WfFormBinding::getBindStage, "START"));
        for (WfFormBinding b : bindings) {
            List<WfFormField> fields = formFieldMapper.selectList(new LambdaQueryWrapper<WfFormField>()
                    .eq(WfFormField::getFormTemplateId, b.getFormTemplateId()).eq(WfFormField::getRequired, 1));
            for (WfFormField f : fields) {
                Object val = formData.get(f.getFieldCode());
                if (val == null || String.valueOf(val).isBlank()) {
                    throw new BizException("必填字段缺失：" + f.getFieldName() + "(" + f.getFieldCode() + ")");
                }
            }
        }
    }

    private void saveVariables(Long instanceId, Map<String, Object> formData, String source) {
        for (Map.Entry<String, Object> e : formData.entrySet()) {
            Object v = e.getValue();
            WfInstanceVariable row = new WfInstanceVariable()
                    .setInstanceId(instanceId).setVarKey(e.getKey())
                    .setVarType(v instanceof Number ? "NUMBER" : "STRING")
                    .setValueText(v == null ? null : String.valueOf(v))
                    .setValueNum(v instanceof Number ? new BigDecimal(String.valueOf(v)) : null)
                    .setSource(source).setVersionSeq(1);
            variableMapper.insert(row);
        }
    }

    /** 单一实现：把 Activiti 当前任务同步到 wf_task + wf_task_candidate。 */
    public void syncTasks(String activitiInstanceId, Long wfInstanceId, Long versionId) {
        List<Task> tasks = activitiTaskService.createTaskQuery().processInstanceId(activitiInstanceId).list();
        for (Task t : tasks) {
            long exists = taskMapper.selectCount(new LambdaQueryWrapper<WfTask>()
                    .eq(WfTask::getActivitiTaskId, t.getId()));
            if (exists > 0) continue;
            WfNodeConfig cfg = nodeConfigMapper.selectOne(new LambdaQueryWrapper<WfNodeConfig>()
                    .eq(WfNodeConfig::getProcessVersionId, versionId)
                    .eq(WfNodeConfig::getBpmnNodeId, t.getTaskDefinitionKey()).last("LIMIT 1"));
            WfTask row = new WfTask()
                    .setInstanceId(wfInstanceId).setActivitiTaskId(t.getId())
                    .setNodeKey(t.getTaskDefinitionKey())
                    .setNodeName(cfg == null ? t.getName() : cfg.getNodeName())
                    .setTaskTitle(t.getName()).setTaskStatus("PENDING")
                    .setAssigneeId(t.getAssignee())
                    .setArriveTime(t.getCreateTime() == null ? LocalDateTime.now()
                            : LocalDateTime.ofInstant(t.getCreateTime().toInstant(), java.time.ZoneId.systemDefault()))
                    .setIdempotencyKey("IDEM-TASK-" + t.getId());
            taskMapper.insert(row);
            if (t.getAssignee() != null && !t.getAssignee().isBlank()) {
                candidateMapper.insert(new WfTaskCandidate().setTaskId(row.getId())
                        .setCandidateType("USER").setCandidateId(t.getAssignee()).setAssignMode("ANY"));
            }
            if (cfg != null && cfg.getCandidateExpr() != null && !cfg.getCandidateExpr().isBlank()) {
                candidateMapper.insert(new WfTaskCandidate().setTaskId(row.getId())
                        .setCandidateType("GROUP").setCandidateId(cfg.getCandidateExpr()).setAssignMode("ANY"));
                // 同步引擎 IdentityLink，保证对账第 4 项双侧口径一致
                activitiTaskService.addCandidateGroup(t.getId(), cfg.getCandidateExpr());
            }
        }
    }

    public void audit(Long instanceId, Long taskId, String operatorId, String action, String before, String after) {
        auditMapper.insert(new WfProcessAudit()
                .setInstanceId(instanceId).setTaskId(taskId).setOperatorId(operatorId)
                .setActionType(action).setBeforeSnapshot(before).setAfterSnapshot(after)
                .setTraceId("TRACE-" + System.currentTimeMillis()));
    }

    public Page<WfInstance> pageInstances(Integer pageNum, Integer pageSize, String keyword, String status, Long processDefinitionId) {
        LambdaQueryWrapper<WfInstance> q = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) q.like(WfInstance::getTitle, keyword).or().like(WfInstance::getBizId, keyword);
        if (status != null && !status.isBlank()) q.eq(WfInstance::getStatus, status);
        if (processDefinitionId != null) q.eq(WfInstance::getProcessDefinitionId, processDefinitionId);
        q.orderByDesc(WfInstance::getCreateTime);
        return instanceMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)), q);
    }

    public Map<String, Object> detail(Long id) {
        WfInstance inst = instanceMapper.selectById(id);
        if (inst == null) throw new BizException(404, "流程实例不存在");
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("instance", inst);
        m.put("variables", variableMapper.selectList(new LambdaQueryWrapper<WfInstanceVariable>().eq(WfInstanceVariable::getInstanceId, id)));
        m.put("tasks", taskMapper.selectList(new LambdaQueryWrapper<WfTask>().eq(WfTask::getInstanceId, id).orderByAsc(WfTask::getArriveTime)));
        m.put("comments", commentMapper.selectList(new LambdaQueryWrapper<WfTaskComment>().eq(WfTaskComment::getInstanceId, id)));
        m.put("audits", auditMapper.selectList(new LambdaQueryWrapper<WfProcessAudit>().eq(WfProcessAudit::getInstanceId, id).orderByAsc(WfProcessAudit::getActionTime)));
        m.put("serviceExecutions", serviceExecutionMapper.selectList(new LambdaQueryWrapper<WfServiceExecution>().eq(WfServiceExecution::getInstanceId, id)));
        return m;
    }

    public Map<String, Object> trace(Long id) {
        Map<String, Object> m = new LinkedHashMap<>(detail(id));
        WfInstance inst = (WfInstance) m.get("instance");
        WfProcessVersion ver = versionMapper.selectById(inst.getProcessVersionId());
        m.put("bpmnXml", ver == null ? "" : ver.getBpmnXml());
        Map<String, String> nodeStatus = new LinkedHashMap<>();
        @SuppressWarnings("unchecked")
        List<WfTask> tasks = (List<WfTask>) m.get("tasks");
        for (WfTask t : tasks) {
            nodeStatus.put(t.getNodeKey(), "COMPLETED".equals(t.getTaskStatus()) ? "DONE" : "CURRENT");
        }
        if ("REJECTED".equals(inst.getStatus())) nodeStatus.put(inst.getCurrentNodeKey(), "REJECTED");
        m.put("nodeStatus", nodeStatus);
        return m;
    }

    @Transactional(rollbackFor = Exception.class)
    public void withdraw(Long id, String operatorId, String reason) {
        WfInstance inst = instanceMapper.selectById(id);
        if (inst == null) throw new BizException(404, "流程实例不存在");
        if (!"RUNNING".equals(inst.getStatus())) throw new BizException("仅运行中的实例可撤回");
        if (!Objects.equals(inst.getStarterId(), operatorId)) throw new BizException("仅发起人可撤回");
        long completed = taskMapper.selectCount(new LambdaQueryWrapper<WfTask>()
                .eq(WfTask::getInstanceId, id).eq(WfTask::getTaskStatus, "COMPLETED"));
        if (completed > 0) throw new BizException("已有完成的审批节点，不可撤回");
        if (inst.getActivitiInstanceId() != null) {
            activitiRuntime.deleteProcessInstance(inst.getActivitiInstanceId(), reason == null ? "发起人撤回" : reason);
        }
        inst.setStatus("WITHDRAWN").setEndTime(LocalDateTime.now());
        instanceMapper.updateById(inst);
        List<WfTask> pending = taskMapper.selectList(new LambdaQueryWrapper<WfTask>()
                .eq(WfTask::getInstanceId, id).eq(WfTask::getTaskStatus, "PENDING"));
        pending.forEach(t -> { t.setTaskStatus("CANCELLED").setFinishTime(LocalDateTime.now()); taskMapper.updateById(t); });
        Long refTaskId = pending.isEmpty() ? null : pending.get(0).getId();
        if (refTaskId != null) {
            commentMapper.insert(new WfTaskComment().setInstanceId(id).setTaskId(refTaskId)
                    .setOperatorId(operatorId).setAction("WITHDRAW").setCommentContent(reason));
        }
        audit(id, null, operatorId, "WITHDRAW", "{\"status\":\"RUNNING\"}", "{\"status\":\"WITHDRAWN\"}");
    }
}
