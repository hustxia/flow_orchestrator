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
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConnectorService {

    private final WfConnectorMapper connectorMapper;
    private final WfConnectorConfigMapper configMapper;
    private final WfServiceExecutionMapper executionMapper;
    private final WfWebhookSubscriptionMapper subscriptionMapper;
    private final WfMessageEventMapper messageEventMapper;
    private final WfInstanceMapper instanceMapper;
    private final org.activiti.engine.RuntimeService activitiRuntime;

    public Page<WfConnector> pageConnectors(Integer pageNum, Integer pageSize, String keyword) {
        LambdaQueryWrapper<WfConnector> q = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) q.like(WfConnector::getConnectorName, keyword).or().like(WfConnector::getConnectorCode, keyword);
        return connectorMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)), q);
    }

    public Page<WfConnectorConfig> pageConfigs(Integer pageNum, Integer pageSize, String keyword) {
        LambdaQueryWrapper<WfConnectorConfig> q = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) q.like(WfConnectorConfig::getConfigName, keyword).or().like(WfConnectorConfig::getConfigCode, keyword);
        return configMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)), q);
    }

    public Page<WfServiceExecution> pageExecutions(Integer pageNum, Integer pageSize, Long instanceId, String execStatus) {
        LambdaQueryWrapper<WfServiceExecution> q = new LambdaQueryWrapper<>();
        if (instanceId != null) q.eq(WfServiceExecution::getInstanceId, instanceId);
        if (execStatus != null && !execStatus.isBlank()) q.eq(WfServiceExecution::getExecStatus, execStatus);
        q.orderByDesc(WfServiceExecution::getCreateTime);
        return executionMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)), q);
    }

    @Transactional(rollbackFor = Exception.class)
    public void callback(String token, Map<String, Object> body) {
        WfWebhookSubscription sub = subscriptionMapper.selectOne(new LambdaQueryWrapper<WfWebhookSubscription>()
                .eq(WfWebhookSubscription::getSubscribeToken, token).last("LIMIT 1"));
        if (sub == null) throw new BizException(404, "订阅令牌不存在或已失效");
        if (sub.getExpireTime() != null && sub.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BizException("订阅已过期");
        }
        String idem = "IDEM-CALLBACK-" + token;
        if (messageEventMapper.selectCount(new LambdaQueryWrapper<WfMessageEvent>()
                .eq(WfMessageEvent::getIdempotencyKey, idem)) > 0) {
            return; // 幂等去重
        }
        messageEventMapper.insert(new WfMessageEvent()
                .setInstanceId(sub.getInstanceId())
                .setMessageName("webhook_" + sub.getNodeKey())
                .setBizKey(token)
                .setPayloadJson(body == null ? "{}" : body.toString())
                .setConsumeStatus("CONSUMED").setConsumeTime(LocalDateTime.now())
                .setIdempotencyKey(idem));
        sub.setCallbackCount((sub.getCallbackCount() == null ? 0 : sub.getCallbackCount()) + 1);
        subscriptionMapper.updateById(sub);
        WfInstance inst = instanceMapper.selectById(sub.getInstanceId());
        if (inst != null && inst.getActivitiInstanceId() != null && !inst.getActivitiInstanceId().startsWith("ACT_SEED_")) {
            activitiRuntime.setVariable(inst.getActivitiInstanceId(), "webhook_" + sub.getNodeKey(), body);
        }
    }
}
