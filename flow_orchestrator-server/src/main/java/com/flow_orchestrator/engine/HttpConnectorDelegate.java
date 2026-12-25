package com.flow_orchestrator.engine;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flow_orchestrator.entity.*;
import com.flow_orchestrator.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;

/** BPMN 服务任务委托：记录幂等执行日志，发起 HTTP 调用并回写结果；失败不阻断流程。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HttpConnectorDelegate implements JavaDelegate {

    private final WfNodeConfigMapper nodeConfigMapper;
    private final WfConnectorConfigMapper connectorConfigMapper;
    private final WfServiceExecutionMapper serviceExecutionMapper;
    private final WfErrorRetryMapper errorRetryMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void execute(DelegateExecution execution) {
        String nodeId = execution.getCurrentActivityId();
        Long versionId = (Long) execution.getVariable("wfProcessVersionId");
        Long instanceId = (Long) execution.getVariable("wfInstanceId");
        String idem = "IDEM-SVC-" + instanceId + "-" + nodeId + "-v" + versionId;

        WfServiceExecution existing = serviceExecutionMapper.selectOne(
                new LambdaQueryWrapper<WfServiceExecution>().eq(WfServiceExecution::getIdempotencyKey, idem).last("LIMIT 1"));
        if (existing != null) {
            log.info("Service task idempotent hit: {}", idem);
            return;
        }

        WfServiceExecution logRow = new WfServiceExecution()
                .setInstanceId(instanceId)
                .setActivitiExecutionId(execution.getId())
                .setBpmnNodeId(nodeId)
                .setExecStatus("PENDING")
                .setRetryCount(0)
                .setIdempotencyKey(idem);
        WfNodeConfig node = nodeConfigMapper.selectOne(new LambdaQueryWrapper<WfNodeConfig>()
                .eq(WfNodeConfig::getProcessVersionId, versionId)
                .eq(WfNodeConfig::getBpmnNodeId, nodeId).last("LIMIT 1"));
        WfConnectorConfig conf = node == null ? null : connectorConfigMapper.selectOne(
                new LambdaQueryWrapper<WfConnectorConfig>().eq(WfConnectorConfig::getConfigCode, node.getCandidateExpr()).last("LIMIT 1"));
        if (conf == null) {
            finish(logRow, "FAILED", null, "未找到节点对应的连接器配置", null);
            return;
        }
        logRow.setConnectorConfigId(conf.getId());
        try {
            String payload = conf.getRequestTemplate() == null ? "{}" : conf.getRequestTemplate();
            logRow.setRequestDigest(payload);
            logRow.setRequestPayload(payload);
            serviceExecutionMapper.insert(logRow);

            long start = System.currentTimeMillis();
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(1500)).build();
            HttpRequest req = HttpRequest.newBuilder(URI.create(conf.getTargetUrl()))
                    .header("Content-Type", "application/json")
                    .header("X-Idempotency-Key", idem)
                    .timeout(Duration.ofMillis(3000))
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            String body = resp.body();
            JsonNode tree = objectMapper.readTree(body);
            String digest = tree.toString();
            boolean ok = resp.statusCode() >= 200 && resp.statusCode() < 300 && !tree.path("error").asBoolean(false);
            finish(logRow, ok ? "SUCCESS" : "FAILED", digest, ok ? null : "HTTP " + resp.statusCode(),
                    (int) (System.currentTimeMillis() - start));
        } catch (Exception e) {
            log.warn("Service task HTTP failed: {}", idem, e);
            finish(logRow, "FAILED", null, e.getMessage(), null);
            WfErrorRetry retry = new WfErrorRetry()
                    .setRefType("SERVICE").setRefId(logRow.getId())
                    .setConnectorConfigId(logRow.getConnectorConfigId())
                    .setFailReason(e.getMessage()).setRetryCount(0)
                    .setNextRetryTime(LocalDateTime.now().plusSeconds(30))
                    .setStatus("PENDING").setIdempotencyKey("IDEM-RETRY-" + idem);
            try { errorRetryMapper.insert(retry); } catch (Exception ignore) { /* 幂等去重 */ }
        }
    }

    private void finish(WfServiceExecution row, String status, String respDigest, String err, Integer duration) {
        row.setExecStatus(status).setResponseDigest(respDigest).setResponsePayload(respDigest)
                .setErrorMsg(err).setDurationMs(duration);
        if (row.getId() == null) {
            serviceExecutionMapper.insert(row);
        } else {
            serviceExecutionMapper.updateById(row);
        }
    }
}
