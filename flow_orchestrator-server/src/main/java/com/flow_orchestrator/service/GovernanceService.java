package com.flow_orchestrator.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flow_orchestrator.common.BizException;
import com.flow_orchestrator.entity.*;
import com.flow_orchestrator.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GovernanceService {

    private final WfApprovalMatrixMapper matrixMapper;
    private final WfRoutingRuleMapper routingMapper;
    private final WfConditionRuleMapper conditionMapper;
    private final WfSlaPolicyMapper slaPolicyMapper;
    private final WfSlaBreachMapper slaBreachMapper;
    private final WfNotificationTemplateMapper notificationTemplateMapper;
    private final WfNotificationLogMapper notificationLogMapper;
    private final WfProcessAuditMapper auditMapper;
    private final WfMetricSnapshotMapper metricMapper;
    private final WfProcessGrantMapper grantMapper;
    private final WfDelegationMapper delegationMapper;
    private final WfTaskMapper taskMapper;
    private final WfInstanceMapper instanceMapper;

    public Page<WfApprovalMatrix> pageMatrices(Integer pageNum, Integer pageSize, String keyword) {
        LambdaQueryWrapper<WfApprovalMatrix> q = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) q.like(WfApprovalMatrix::getBizDomain, keyword).or().like(WfApprovalMatrix::getConditionField, keyword);
        return matrixMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)), q);
    }

    public Page<WfRoutingRule> pageRoutingRules(Integer pageNum, Integer pageSize) {
        return routingMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)),
                new LambdaQueryWrapper<WfRoutingRule>().orderByAsc(WfRoutingRule::getPriority));
    }

    public Page<WfConditionRule> pageConditionRules(Integer pageNum, Integer pageSize) {
        return conditionMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)),
                new LambdaQueryWrapper<WfConditionRule>().orderByAsc(WfConditionRule::getPriority));
    }

    public Page<WfSlaPolicy> pageSlaPolicies(Integer pageNum, Integer pageSize) {
        return slaPolicyMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)),
                new LambdaQueryWrapper<WfSlaPolicy>());
    }

    public List<WfSlaBreach> slaBreaches() {
        return slaBreachMapper.selectList(new LambdaQueryWrapper<WfSlaBreach>().orderByDesc(WfSlaBreach::getDetectedTime));
    }

    /** 扫描超时任务，按任务+策略唯一性写入超时记录并发送站内提醒（幂等不重复升级）。 */
    @Transactional(rollbackFor = Exception.class)
    public int runSlaScan() {
        List<WfTask> overdue = taskMapper.selectList(new LambdaQueryWrapper<WfTask>()
                .eq(WfTask::getTaskStatus, "PENDING").lt(WfTask::getSlaDeadline, LocalDateTime.now()));
        List<WfSlaPolicy> policies = slaPolicyMapper.selectList(new LambdaQueryWrapper<WfSlaPolicy>().eq(WfSlaPolicy::getEnabled, 1));
        int created = 0;
        for (WfTask t : overdue) {
            WfInstance inst = instanceMapper.selectById(t.getInstanceId());
            if (inst == null) continue;
            for (WfSlaPolicy p : policies) {
                if (p.getProcessDefinitionId() != null && !p.getProcessDefinitionId().equals(inst.getProcessDefinitionId())) continue;
                if (p.getNodeKey() != null && !p.getNodeKey().equals(t.getNodeKey())) continue;
                if (slaBreachMapper.selectCount(new LambdaQueryWrapper<WfSlaBreach>()
                        .eq(WfSlaBreach::getTaskId, t.getId()).eq(WfSlaBreach::getPolicyId, p.getId())) > 0) continue;
                long minutes = java.time.Duration.between(t.getSlaDeadline(), LocalDateTime.now()).toMinutes();
                slaBreachMapper.insert(new WfSlaBreach()
                        .setInstanceId(t.getInstanceId()).setTaskId(t.getId()).setPolicyId(p.getId())
                        .setOverdueMinutes((int) Math.max(0, minutes))
                        .setHandleAction(p.getTimeoutAction()).setEscalateUserId(t.getAssigneeId())
                        .setDetectedTime(LocalDateTime.now()));
                notificationLogMapper.insert(new WfNotificationLog()
                        .setInstanceId(t.getInstanceId()).setTaskId(t.getId())
                        .setReceiverId(t.getAssigneeId() == null ? "U1001" : t.getAssigneeId())
                        .setTemplateId(5002L).setChannel("INBOX").setSendStatus("SUCCESS")
                        .setSendTime(LocalDateTime.now())
                        .setIdempotencyKey("IDEM-SLA-" + t.getId() + "-" + p.getId()));
                created++;
            }
        }
        return created;
    }

    public List<WfNotificationTemplate> notificationTemplates() {
        return notificationTemplateMapper.selectList(new LambdaQueryWrapper<WfNotificationTemplate>());
    }

    public List<WfNotificationLog> notificationLogs() {
        return notificationLogMapper.selectList(new LambdaQueryWrapper<WfNotificationLog>().orderByDesc(WfNotificationLog::getSendTime));
    }

    public List<WfProcessAudit> audits(Long instanceId) {
        LambdaQueryWrapper<WfProcessAudit> q = new LambdaQueryWrapper<>();
        if (instanceId != null) q.eq(WfProcessAudit::getInstanceId, instanceId);
        q.orderByDesc(WfProcessAudit::getActionTime).last("LIMIT 200");
        return auditMapper.selectList(q);
    }

    public List<WfMetricSnapshot> metrics(String statDate) {
        LambdaQueryWrapper<WfMetricSnapshot> q = new LambdaQueryWrapper<>();
        if (statDate != null && !statDate.isBlank()) q.eq(WfMetricSnapshot::getStatDate, statDate);
        q.orderByDesc(WfMetricSnapshot::getStatDate);
        return metricMapper.selectList(q);
    }

    /** 按实时业务数据汇总指标，避免只看静态快照。 */
    public Map<String, Object> liveMetrics() {
        List<WfInstance> all = instanceMapper.selectList(new LambdaQueryWrapper<WfInstance>());
        long total = all.size();
        long finished = all.stream().filter(i -> "COMPLETED".equals(i.getStatus())).count();
        long rejected = all.stream().filter(i -> "REJECTED".equals(i.getStatus())).count();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("instanceTotal", total);
        m.put("completed", finished);
        m.put("running", all.stream().filter(i -> "RUNNING".equals(i.getStatus())).count());
        m.put("rejected", rejected);
        m.put("rejectRate", total == 0 ? 0.0 : Math.round(rejected * 10000.0 / total) / 100.0);
        m.put("snapshots", metrics(null));
        return m;
    }

    public List<WfProcessGrant> grants() {
        return grantMapper.selectList(new LambdaQueryWrapper<WfProcessGrant>());
    }

    public List<WfDelegation> delegations() {
        return delegationMapper.selectList(new LambdaQueryWrapper<WfDelegation>());
    }
}
