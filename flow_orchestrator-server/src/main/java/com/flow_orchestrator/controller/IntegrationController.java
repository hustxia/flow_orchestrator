package com.flow_orchestrator.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flow_orchestrator.common.Result;
import com.flow_orchestrator.entity.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flow_orchestrator.mapper.WfErrorRetryMapper;
import com.flow_orchestrator.mapper.WfInstanceMapper;
import com.flow_orchestrator.mapper.WfMessageEventMapper;
import com.flow_orchestrator.mapper.WfTaskMapper;
import com.flow_orchestrator.mapper.WfWebhookSubscriptionMapper;
import com.flow_orchestrator.service.ConnectorService;
import com.flow_orchestrator.service.GovernanceService;
import com.flow_orchestrator.service.ReconcileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wf")
@RequiredArgsConstructor
public class IntegrationController {

    private final ConnectorService connectorService;
    private final GovernanceService governance;
    private final ReconcileService reconcileService;
    private final WfInstanceMapper instanceMapper;
    private final WfTaskMapper taskMapper;
    private final WfErrorRetryMapper errorRetryMapper;
    private final WfWebhookSubscriptionMapper subscriptionMapper;
    private final WfMessageEventMapper messageEventMapper;

    @PostMapping("/connectors/page")
    public Result<?> pageConnectors(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                    @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(connectorService.pageConnectors(pageNum, pageSize, body == null ? null : String.valueOf(body.get("keyword"))));
    }

    @PostMapping("/connector-configs/page")
    public Result<?> pageConfigs(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                 @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                 @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(connectorService.pageConfigs(pageNum, pageSize, body == null ? null : String.valueOf(body.get("keyword"))));
    }

    @PostMapping("/service-executions/page")
    public Result<?> pageExecutions(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                    @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> q = body == null ? Map.of() : body;
        Long instId = q.get("instanceId") == null ? null : Long.valueOf(String.valueOf(q.get("instanceId")));
        String status = q.get("execStatus") == null ? null : String.valueOf(q.get("execStatus"));
        return Result.ok(connectorService.pageExecutions(pageNum, pageSize, instId, status));
    }

    @PostMapping("/callbacks/{token}")
    public Result<Void> callback(@PathVariable("token") String token, @RequestBody(required = false) Map<String, Object> body) {
        connectorService.callback(token, body);
        return Result.ok();
    }

    @PostMapping("/matrices/page")
    public Result<?> pageMatrices(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                  @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                  @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(governance.pageMatrices(pageNum, pageSize, body == null ? null : String.valueOf(body.get("keyword"))));
    }

    @PostMapping("/routing-rules/page")
    public Result<?> pageRoutingRules(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.ok(governance.pageRoutingRules(pageNum, pageSize));
    }

    @PostMapping("/condition-rules/page")
    public Result<?> pageConditionRules(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.ok(governance.pageConditionRules(pageNum, pageSize));
    }

    @PostMapping("/sla/policies/page")
    public Result<?> pageSlaPolicies(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                     @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.ok(governance.pageSlaPolicies(pageNum, pageSize));
    }

    @GetMapping("/sla/breaches")
    public Result<List<WfSlaBreach>> slaBreaches() { return Result.ok(governance.slaBreaches()); }

    @PostMapping("/sla/scan")
    public Result<Map<String, Object>> runSlaScan() { return Result.ok(Map.of("created", governance.runSlaScan())); }

    @GetMapping("/notifications/templates")
    public Result<List<WfNotificationTemplate>> notificationTemplates() { return Result.ok(governance.notificationTemplates()); }

    @GetMapping("/notifications/logs")
    public Result<List<WfNotificationLog>> notificationLogs() { return Result.ok(governance.notificationLogs()); }

    @GetMapping("/audit")
    public Result<List<WfProcessAudit>> audits(@RequestParam(value = "instanceId", required = false) Long instanceId) {
        return Result.ok(governance.audits(instanceId));
    }

    @GetMapping("/metrics")
    public Result<Map<String, Object>> metrics(@RequestParam(value = "statDate", required = false) String statDate) {
        Map<String, Object> m = new LinkedHashMap<>(governance.liveMetrics());
        m.put("snapshots", governance.metrics(statDate));
        return Result.ok(m);
    }

    @GetMapping("/grants")
    public Result<List<WfProcessGrant>> grants() { return Result.ok(governance.grants()); }

    @GetMapping("/delegations")
    public Result<List<WfDelegation>> delegations() { return Result.ok(governance.delegations()); }

    @PostMapping("/reconcile/run")
    public Result<Map<String, Object>> reconcileRun() { return Result.ok(reconcileService.run()); }

    @GetMapping("/reconcile/batches")
    public Result<List<WfInstanceReconcile>> reconcileBatches() { return Result.ok(reconcileService.batches()); }

    @PostMapping("/error-retry/page")
    public Result<Page<WfErrorRetry>> pageErrorRetries(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                       @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.ok(errorRetryMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<WfErrorRetry>().orderByDesc(WfErrorRetry::getCreateTime)));
    }

    @PostMapping("/webhook-subscriptions/page")
    public Result<Page<WfWebhookSubscription>> pageSubscriptions(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                 @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.ok(subscriptionMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<WfWebhookSubscription>().orderByDesc(WfWebhookSubscription::getCreateTime)));
    }

    @PostMapping("/message-events/page")
    public Result<Page<WfMessageEvent>> pageMessageEvents(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                          @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.ok(messageEventMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<WfMessageEvent>().orderByDesc(WfMessageEvent::getCreateTime)));
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> m = new LinkedHashMap<>(governance.liveMetrics());
        m.put("pendingTasks", taskMapper.selectCount(new LambdaQueryWrapper<WfTask>().eq(WfTask::getTaskStatus, "PENDING")));
        m.put("recentInstances", instanceMapper.selectList(new LambdaQueryWrapper<WfInstance>()
                .orderByDesc(WfInstance::getCreateTime).last("LIMIT 8")));
        return Result.ok(m);
    }
}
