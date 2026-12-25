#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""S8 接口层端到端验证：登录→定义→校验→幂等发起→审批→对账→治理。"""
import json, time, uuid, urllib.request, urllib.error

BASE = "http://127.0.0.1:8146/api"
TOKEN = None
results = []

def call(method, path, body=None, auth=True):
    data = json.dumps(body, ensure_ascii=False).encode("utf-8") if body is not None else None
    req = urllib.request.Request(BASE + path, data=data, method=method)
    req.add_header("Content-Type", "application/json; charset=utf-8")
    if auth and TOKEN:
        req.add_header("Authorization", "Bearer " + TOKEN)
    try:
        with urllib.request.urlopen(req, timeout=20) as r:
            return json.loads(r.read().decode("utf-8"))
    except urllib.error.URLError as e:
        return {"code": -1, "msg": str(e)}

for _ in range(30):
    try:
        with urllib.request.urlopen(BASE + "/auth/login", data=b"{}", timeout=2):
            pass
        break
    except Exception:
        time.sleep(1)

# 1 登录与鉴权
bad = call("POST", "/auth/login", {"username": "admin", "password": "wrong"}, auth=False)
results.append(("错误密码拒绝", bad["code"] == 401, bad["code"]))
login = call("POST", "/auth/login", {"username": "admin", "password": "123456"}, auth=False)
TOKEN = login["data"]["token"]
results.append(("登录成功", login["code"] == 200 and TOKEN == "flow-demo-token", login["code"]))
denied = call("POST", "/wf/definitions/page", {}, auth=False)
results.append(("无 token 401", denied["code"] == 401, denied["code"]))

# 2 主数据
cats = call("GET", "/wf/categories")
results.append(("分类树", cats["code"] == 200 and len(cats["data"]) >= 4, len(cats["data"])))
defs = call("POST", "/wf/definitions/page", {"pageNum": 1, "pageSize": 10})
results.append(("定义分页", defs["code"] == 200 and defs["data"]["total"] >= 3, defs["data"]["total"]))
forms = call("POST", "/wf/forms/page", {"pageNum": 1, "pageSize": 10})
results.append(("表单分页", forms["code"] == 200 and forms["data"]["total"] >= 3, forms["data"]["total"]))

# 3 校验
good_xml = "<definitions xmlns='http://www.omg.org/spec/BPMN/20100524/MODEL' targetNamespace='http://x'><process id='p'><startEvent id='s'/><userTask id='deptApprove'/><endEvent id='e'/></process></definitions>"
v_ok = call("POST", "/wf/versions/validate", {"bpmnXml": good_xml, "nodes": [{"bpmnNodeId": "deptApprove"}]})
results.append(("BPMN 校验通过", v_ok["data"]["allPass"] is True, len(v_ok["data"]["items"])))
v_bad = call("POST", "/wf/versions/validate", {"bpmnXml": ""})
results.append(("非法 BPMN 拦截", v_bad["data"]["allPass"] is False, v_bad["data"]["allPass"]))

# 4 幂等发起 + 必填校验
idem = "IDEM-E2E-" + uuid.uuid4().hex[:10]
start_body = {"processCode": "PROC_CONTRACT", "title": "端到端验证-服务器采购合同", "bizType": "CONTRACT",
              "bizId": "E2E-" + idem, "idempotencyKey": idem, "operatorId": "U1003",
              "formData": {"contract_name": "服务器采购合同", "contract_amount": "860000.00",
                           "supplier_name": "远达智能科技有限公司", "dept_code": "D_INFO"}}
s1 = call("POST", "/wf/instances/start", start_body)
s2 = call("POST", "/wf/instances/start", start_body)
results.append(("发起成功并绑定引擎", s1["code"] == 200 and bool(s1["data"].get("activitiInstanceId")), s1["data"].get("activitiInstanceId")))
results.append(("幂等键去重", s1["data"]["id"] == s2["data"]["id"], s1["data"]["id"]))
miss = call("POST", "/wf/instances/start", {**start_body, "idempotencyKey": "IDEM-MISS-" + idem, "formData": {"contract_name": "仅名称"}})
results.append(("必填字段拦截", miss["code"] == 400, miss["code"]))

# 5 待办与审批动作
time.sleep(1.5)
mine = call("POST", "/wf/tasks/mine", {"pageNum": 1, "pageSize": 20, "operatorId": "U1001"})
real_tasks = [t for t in mine["data"]["records"] if not str(t.get("activitiTaskId", "")).startswith("ACT_TASK_SEED")]
results.append(("真实待办查询", len(real_tasks) >= 1, len(real_tasks)))
if real_tasks:
    task = real_tasks[0]
    comp = call("POST", f"/wf/tasks/{task['id']}/complete", {"operatorId": "U1001", "comment": "预算与合同条款已核对，同意"})
    results.append(("同意审批", comp["code"] == 200, comp["code"]))
    trace = call("GET", f"/wf/instances/{task['instanceId']}/trace")
    results.append(("实例追踪数据", trace["code"] == 200 and len(trace["data"]["audits"]) >= 1, len(trace["data"].get("audits", []))))

# 等待异步服务任务执行
time.sleep(2.5)
exec_log = call("POST", "/wf/service-executions/page", {"pageNum": 1, "pageSize": 20})
svc = exec_log["data"]["records"]
results.append(("HTTP 服务任务执行日志", len(svc) >= 1 and svc[0]["execStatus"] == "SUCCESS", svc[0]["execStatus"] if svc else "none"))

# 6 8 项对账
recon = call("POST", "/wf/reconcile/run", {})
results.append(("8 项对账全 PASS", recon["code"] == 200 and recon["data"]["allPass"] is True,
                [recon["data"][str(i)]["result"] for i in range(1, 9)]))

# 7 治理接口
for name, method, path, body in [
    ("审批矩阵", "POST", "/wf/matrices/page", {"pageNum": 1, "pageSize": 20}),
    ("动态路由", "POST", "/wf/routing-rules/page", {"pageNum": 1, "pageSize": 20}),
    ("网关条件", "POST", "/wf/condition-rules/page", {"pageNum": 1, "pageSize": 20}),
    ("SLA 策略", "POST", "/wf/sla/policies/page", {"pageNum": 1, "pageSize": 20}),
    ("SLA 扫描", "POST", "/wf/sla/scan", {}),
    ("通知模板", "GET", "/wf/notifications/templates", None),
    ("审计列表", "GET", "/wf/audit", None),
    ("指标看板", "GET", "/wf/metrics", None),
    ("连接器目录", "POST", "/wf/connectors/page", {"pageNum": 1, "pageSize": 20}),
    ("异常重试队列", "POST", "/wf/error-retry/page", {"pageNum": 1, "pageSize": 20}),
    ("Webhook 订阅", "POST", "/wf/webhook-subscriptions/page", {"pageNum": 1, "pageSize": 20}),
    ("消息事件", "POST", "/wf/message-events/page", {"pageNum": 1, "pageSize": 20}),
    ("首页聚合", "GET", "/wf/dashboard", None),
]:
    r = call(method, path, body)
    results.append((name, r["code"] == 200, r["code"]))

# 8 边界：不存在实例
nf = call("GET", "/wf/instances/999999999")
results.append(("不存在ID返回404", nf["code"] == 404, nf["code"]))

passed = sum(1 for _, ok, _ in results if ok)
for name, ok, val in results:
    print(f"{'PASS' if ok else 'FAIL'} | {name:<24} | {val}")
print(f"\nAPI E2E: {passed}/{len(results)} PASS")
