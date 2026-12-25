package com.flow_orchestrator.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flow_orchestrator.common.BizException;
import com.flow_orchestrator.dto.TaskActionDTO;
import com.flow_orchestrator.entity.*;
import com.flow_orchestrator.mapper.*;
import lombok.RequiredArgsConstructor;
import org.activiti.engine.task.Task;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final WfTaskMapper taskMapper;
    private final WfTaskCandidateMapper candidateMapper;
    private final WfTaskCommentMapper commentMapper;
    private final WfTaskTransferMapper transferMapper;
    private final WfInstanceMapper instanceMapper;
    private final WfInstanceVariableMapper variableMapper;
    private final WfProcessAuditMapper auditMapper;
    private final WfNotificationLogMapper notificationLogMapper;
    private final RuntimeService runtimeService;
    private final org.activiti.engine.TaskService activitiTaskService;
    private final org.activiti.engine.RuntimeService activitiRuntime;

    public Page<WfTask> pageTasks(String type, Integer pageNum, Integer pageSize, String operatorId, String keyword) {
        LambdaQueryWrapper<WfTask> q = new LambdaQueryWrapper<>();
        if ("mine".equalsIgnoreCase(type)) {
            q.eq(WfTask::getTaskStatus, "PENDING");
            // 演示基线任务无引擎对应项，不进入可审批待办
            q.notLike(WfTask::getActivitiTaskId, "ACT_TASK_SEED%");
            if (operatorId != null && !operatorId.isBlank()) {
                List<Long> candIds = candidateMapper.selectList(new LambdaQueryWrapper<WfTaskCandidate>()
                                .eq(WfTaskCandidate::getCandidateId, operatorId))
                        .stream().map(WfTaskCandidate::getTaskId).toList();
                // 未接入组织主数据时，组候选任务对登录用户可见（生产环境由 UserGroupManager 精确解析）
                q.and(w -> w.eq(WfTask::getAssigneeId, operatorId)
                        .or().in(!candIds.isEmpty(), WfTask::getId, candIds)
                        .or().apply("EXISTS (SELECT 1 FROM wf_task_candidate c WHERE c.task_id = wf_task.id AND c.candidate_type = 'GROUP')"));
            }
        } else if ("done".equalsIgnoreCase(type)) {
            q.eq(WfTask::getTaskStatus, "COMPLETED");
            if (operatorId != null && !operatorId.isBlank()) q.eq(WfTask::getAssigneeId, operatorId);
        } else if ("cc".equalsIgnoreCase(type)) {
            List<Long> ids = notificationLogMapper.selectList(new LambdaQueryWrapper<WfNotificationLog>()
                            .eq(WfNotificationLog::getReceiverId, operatorId))
                    .stream().map(WfNotificationLog::getTaskId).filter(Objects::nonNull).toList();
            q.in(!ids.isEmpty(), WfTask::getId, ids);
        }
        if (keyword != null && !keyword.isBlank()) q.like(WfTask::getTaskTitle, keyword);
        q.orderByDesc(WfTask::getArriveTime);
        return taskMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)), q);
    }

    public WfTask requirePending(Long taskId) {
        WfTask t = taskMapper.selectById(taskId);
        if (t == null) throw new BizException(404, "任务不存在");
        if (!"PENDING".equals(t.getTaskStatus())) throw new BizException("任务已处理，不可重复操作");
        return t;
    }

    @Transactional(rollbackFor = Exception.class)
    public void complete(Long taskId, TaskActionDTO dto) {
        WfTask t = requirePending(taskId);
        WfInstance inst = instanceMapper.selectById(t.getInstanceId());
        if (inst == null) throw new BizException(404, "流程实例不存在");
        Map<String, Object> vars = dto.getVariables() == null ? new HashMap<>() : new HashMap<>(dto.getVariables());
        vars.put("approved", true);
        vars.put("approverId", dto.getOperatorId());
        vars.put("approveComment", dto.getComment());
        if (t.getActivitiTaskId() != null) {
            activitiTaskService.complete(t.getActivitiTaskId(), vars);
        }
        finishTask(t, dto.getOperatorId(), "COMPLETED");
        saveApproveVariables(inst.getId(), dto.getOperatorId(), dto.getComment());
        comment(t, inst, dto.getOperatorId(), "APPROVE", dto.getComment());
        runtimeService.audit(inst.getId(), t.getId(), dto.getOperatorId(), "APPROVE",
                "{\"status\":\"PENDING\"}", "{\"status\":\"COMPLETED\",\"comment\":\"" + safe(dto.getComment()) + "\"}");
        syncAfterAction(inst);
    }

    @Transactional(rollbackFor = Exception.class)
    public void reject(Long taskId, TaskActionDTO dto) {
        WfTask t = requirePending(taskId);
        WfInstance inst = instanceMapper.selectById(t.getInstanceId());
        if (inst == null) throw new BizException(404, "流程实例不存在");
        if (inst.getActivitiInstanceId() != null) {
            activitiRuntime.deleteProcessInstance(inst.getActivitiInstanceId(),
                    "驳回：" + (dto.getComment() == null ? "不同意" : dto.getComment()));
        }
        finishTask(t, dto.getOperatorId(), "CANCELLED");
        inst.setStatus("REJECTED").setEndTime(LocalDateTime.now())
                .setCurrentNodeKey(dto.getTargetNode() == null ? t.getNodeKey() : dto.getTargetNode());
        instanceMapper.updateById(inst);
        comment(t, inst, dto.getOperatorId(), "REJECT", dto.getComment());
        runtimeService.audit(inst.getId(), t.getId(), dto.getOperatorId(), "REJECT",
                "{\"status\":\"RUNNING\"}", "{\"status\":\"REJECTED\",\"targetNode\":\"" + safe(dto.getTargetNode()) + "\"}");
    }

    @Transactional(rollbackFor = Exception.class)
    public void transfer(Long taskId, TaskActionDTO dto) {
        WfTask t = requirePending(taskId);
        if (dto.getTargetUserId() == null || dto.getTargetUserId().isBlank()) throw new BizException("请选择转办目标处理人");
        if (t.getActivitiTaskId() != null) activitiTaskService.setAssignee(t.getActivitiTaskId(), dto.getTargetUserId());
        transferMapper.insert(new WfTaskTransfer().setInstanceId(t.getInstanceId()).setFromTaskId(t.getId())
                .setToTaskId(t.getId()).setOpType("TRANSFER")
                .setFromUserId(t.getAssigneeId() == null ? dto.getOperatorId() : t.getAssigneeId())
                .setToUserId(dto.getTargetUserId()).setReason(dto.getComment()));
        t.setAssigneeId(dto.getTargetUserId());
        taskMapper.updateById(t);
        comment(t, instanceMapper.selectById(t.getInstanceId()), dto.getOperatorId(), "TRANSFER",
                "转办给 " + dto.getTargetUserId() + "：" + safe(dto.getComment()));
        runtimeService.audit(t.getInstanceId(), t.getId(), dto.getOperatorId(), "TRANSFER", null,
                "{\"toUserId\":\"" + dto.getTargetUserId() + "\"}");
    }

    @Transactional(rollbackFor = Exception.class)
    public void addSign(Long taskId, TaskActionDTO dto) {
        WfTask t = requirePending(taskId);
        if (dto.getTargetUserId() == null || dto.getTargetUserId().isBlank()) throw new BizException("请选择加签处理人");
        if (t.getActivitiTaskId() != null) activitiTaskService.addCandidateUser(t.getActivitiTaskId(), dto.getTargetUserId());
        candidateMapper.insert(new WfTaskCandidate().setTaskId(t.getId())
                .setCandidateType("USER").setCandidateId(dto.getTargetUserId()).setAssignMode("ANY"));
        transferMapper.insert(new WfTaskTransfer().setInstanceId(t.getInstanceId()).setFromTaskId(t.getId())
                .setToTaskId(t.getId()).setOpType("ADD_SIGN")
                .setFromUserId(dto.getOperatorId()).setToUserId(dto.getTargetUserId()).setReason(dto.getComment()));
        comment(t, instanceMapper.selectById(t.getInstanceId()), dto.getOperatorId(), "ADD_SIGN",
                "加签 " + dto.getTargetUserId() + "：" + safe(dto.getComment()));
        runtimeService.audit(t.getInstanceId(), t.getId(), dto.getOperatorId(), "ADD_SIGN", null,
                "{\"toUserId\":\"" + dto.getTargetUserId() + "\"}");
    }

    @Transactional(rollbackFor = Exception.class)
    public void addComment(Long taskId, TaskActionDTO dto) {
        WfTask t = taskMapper.selectById(taskId);
        if (t == null) throw new BizException(404, "任务不存在");
        comment(t, instanceMapper.selectById(t.getInstanceId()), dto.getOperatorId(), "COMMENT", dto.getComment());
        runtimeService.audit(t.getInstanceId(), t.getId(), dto.getOperatorId(), "COMMENT", null,
                "{\"comment\":\"" + safe(dto.getComment()) + "\"}");
    }

    private void comment(WfTask t, WfInstance inst, String operatorId, String action, String content) {
        commentMapper.insert(new WfTaskComment().setTaskId(t.getId()).setInstanceId(t.getInstanceId())
                .setOperatorId(operatorId).setAction(action).setCommentContent(content));
    }

    private void finishTask(WfTask t, String operatorId, String status) {
        t.setTaskStatus(status).setAssigneeId(operatorId).setFinishTime(LocalDateTime.now());
        taskMapper.updateById(t);
    }

    /** 审批后同步引擎新任务与实例状态；以引擎实例是否存在为准，避免异步服务任务阶段误判为已结束。 */
    private void syncAfterAction(WfInstance inst) {
        String actId = inst.getActivitiInstanceId();
        boolean engineRunning = actId != null && activitiRuntime.createProcessInstanceQuery()
                .processInstanceId(actId).count() > 0;
        if (!engineRunning) {
            inst.setStatus("COMPLETED").setEndTime(LocalDateTime.now()).setCurrentNodeKey("end");
            instanceMapper.updateById(inst);
            return;
        }
        List<Task> active = activitiTaskService.createTaskQuery().processInstanceId(actId).list();
        if (!active.isEmpty()) {
            runtimeService.syncTasks(actId, inst.getId(), inst.getProcessVersionId());
            inst.setCurrentNodeKey(active.get(0).getTaskDefinitionKey());
        } else {
            List<String> activities = activitiRuntime.getActiveActivityIds(actId);
            inst.setCurrentNodeKey(activities.isEmpty() ? "RUNNING" : activities.get(0));
        }
        instanceMapper.updateById(inst);
    }

    /** 审批控制变量列转行落快照，保证与 ACT_HI_VARINST 口径一致。 */
    private void saveApproveVariables(Long instanceId, String operatorId, String comment) {
        Map<String, Object> vars = new LinkedHashMap<>();
        vars.put("approved", "true");
        vars.put("approverId", operatorId);
        vars.put("approveComment", comment == null ? "" : comment);
        vars.forEach((k, v) -> {
            int seq = variableMapper.selectCount(new LambdaQueryWrapper<WfInstanceVariable>()
                    .eq(WfInstanceVariable::getInstanceId, instanceId)
                    .eq(WfInstanceVariable::getVarKey, k)).intValue() + 1;
            variableMapper.insert(new WfInstanceVariable()
                    .setInstanceId(instanceId).setVarKey(k).setVarType("STRING")
                    .setValueText(String.valueOf(v)).setSource("APPROVE").setVersionSeq(seq));
        });
    }

    private static String safe(String s) {
        return s == null ? "" : s.replace("\"", "'");
    }
}
