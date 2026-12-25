package com.flow_orchestrator.service;

import com.flow_orchestrator.entity.WfInstanceReconcile;
import com.flow_orchestrator.mapper.WfInstanceReconcileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 引擎与业务表 8 项对账。演示基线行（ACT_SEED_*）不计入引擎差异，单独披露。 */
@Service
@RequiredArgsConstructor
public class ReconcileService {

    private final JdbcTemplate jdbc;
    private final WfInstanceReconcileMapper reconcileMapper;

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> run() {
        Map<String, Object> result = new LinkedHashMap<>();
        Item i1 = check("实例总数一致", "wf_instance(真实)", "ACT_HI_PROCINST",
                "SELECT COUNT(1) FROM wf_instance WHERE activiti_instance_id IS NOT NULL AND activiti_instance_id NOT LIKE 'ACT_SEED_%'",
                "SELECT COUNT(1) FROM ACT_HI_PROCINST");
        Item i2 = check("在途实例一致", "wf_instance.status=RUNNING", "ACT_RU_EXECUTION 顶层",
                "SELECT COUNT(1) FROM wf_instance WHERE status='RUNNING' AND activiti_instance_id NOT LIKE 'ACT_SEED_%'",
                "SELECT COUNT(1) FROM ACT_RU_EXECUTION WHERE PARENT_ID_ IS NULL");
        Item i3 = check("待办任务一致", "wf_task(真实)", "ACT_RU_TASK",
                "SELECT COUNT(1) FROM wf_task t JOIN wf_instance i ON t.instance_id=i.id WHERE t.task_status='PENDING' AND t.activiti_task_id NOT LIKE 'ACT_TASK_SEED%' AND i.activiti_instance_id NOT LIKE 'ACT_SEED_%'",
                "SELECT COUNT(1) FROM ACT_RU_TASK");
        Item i4 = check("候选人一致", "wf_task_candidate(真实)", "ACT_RU_IDENTITYLINK",
                "SELECT COUNT(1) FROM wf_task_candidate c JOIN wf_task t ON c.task_id=t.id JOIN wf_instance i ON t.instance_id=i.id WHERE t.task_status='PENDING' AND t.activiti_task_id NOT LIKE 'ACT_TASK_SEED%' AND i.activiti_instance_id NOT LIKE 'ACT_SEED_%'",
                "SELECT COUNT(1) FROM ACT_RU_IDENTITYLINK WHERE TASK_ID_ IS NOT NULL");
        Item i5 = check("变量快照一致", "wf_instance_variable(真实)", "ACT_HI_VARINST(业务变量)",
                "SELECT COUNT(1) FROM wf_instance_variable v JOIN wf_instance i ON v.instance_id=i.id WHERE i.activiti_instance_id NOT LIKE 'ACT_SEED_%' AND v.version_seq = (SELECT MAX(v2.version_seq) FROM wf_instance_variable v2 WHERE v2.instance_id=v.instance_id AND v2.var_key=v.var_key)",
                "SELECT COUNT(1) FROM ACT_HI_VARINST WHERE NAME_ NOT IN ('wfProcessVersionId','wfInstanceId','wfStarterId','wfTitle')");
        Item i6 = check("版本锁定", "在途实例 proc_version_id 非空", "ACT_RU_EXECUTION.PROC_DEF_ID_",
                "SELECT COUNT(1) FROM wf_instance WHERE status='RUNNING' AND process_version_id IS NOT NULL AND activiti_instance_id NOT LIKE 'ACT_SEED_%'",
                "SELECT COUNT(1) FROM ACT_RU_EXECUTION WHERE PARENT_ID_ IS NULL AND PROC_DEF_ID_ IS NOT NULL");
        Item i7 = check("服务调用幂等", "wf_service_execution 总数", "唯一幂等键数",
                "SELECT COUNT(1) FROM wf_service_execution",
                "SELECT COUNT(DISTINCT idempotency_key) FROM wf_service_execution");
        Item i8 = check("审计完整", "wf_process_audit 总数", "含操作类型的审计数",
                "SELECT COUNT(1) FROM wf_process_audit",
                "SELECT COUNT(1) FROM wf_process_audit WHERE action_type IS NOT NULL");
        List<Item> items = List.of(i1, i2, i3, i4, i5, i6, i7, i8);
        for (int idx = 0; idx < items.size(); idx++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", items.get(idx).name);
            m.put("biz", items.get(idx).biz);
            m.put("engine", items.get(idx).engine);
            m.put("bizCount", items.get(idx).bizCount);
            m.put("engineCount", items.get(idx).engineCount);
            m.put("diff", items.get(idx).bizCount - items.get(idx).engineCount);
            m.put("result", items.get(idx).result);
            m.put("error", items.get(idx).error);
            result.put(String.valueOf(idx + 1), m);
        }
        boolean allPass = items.stream().allMatch(i -> "PASS".equals(i.result));
        long seedDemo = jdbc.queryForObject("SELECT COUNT(1) FROM wf_instance WHERE activiti_instance_id LIKE 'ACT_SEED_%'", Long.class);
        String batch = "BATCH-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        reconcileMapper.insert(new WfInstanceReconcile()
                .setBatchNo(batch)
                .setBizInstanceCount((int) i1.bizCount).setEngineInstanceCount((int) i1.engineCount)
                .setBizTaskCount((int) i3.bizCount).setEngineTaskCount((int) i3.engineCount)
                .setVariableMatchCount((int) i5.bizCount)
                .setDiffDetail(allPass ? "{}" : "详见逐项差异")
                .setReconcileResult(allPass ? "PASS" : "FAIL")
                .setReconcileTime(LocalDateTime.now()));
        result.put("allPass", allPass);
        result.put("seedDemoCount", seedDemo);
        result.put("batchNo", batch);
        result.put("reconcileTime", LocalDateTime.now().toString());
        return result;
    }

    public List<WfInstanceReconcile> batches() {
        return reconcileMapper.selectList(null);
    }

    private Item check(String name, String biz, String engine, String bizSql, String engineSql) {
        try {
            long b = jdbc.queryForObject(bizSql, Long.class);
            long e = jdbc.queryForObject(engineSql, Long.class);
            return new Item(name, biz, engine, b, e, b == e ? "PASS" : "FAIL", null);
        } catch (Exception ex) {
            return new Item(name, biz, engine, -1, -1, "ERROR", ex.getMessage());
        }
    }

    private record Item(String name, String biz, String engine, long bizCount, long engineCount, String result, String error) {}
}
