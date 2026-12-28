# 织流 · FlowOrchestrator

> **开源流程编排系统**：基于 Activiti 8 BPMN 2.0 + Spring Boot 3 + Vue 3，覆盖流程设计、表单建模、审批运行、服务集成、SLA 治理与 **8 项业务/引擎对账** 的完整闭环。

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.7-green.svg)](https://spring.io/projects/spring-boot)
[![Activiti](https://img.shields.io/badge/Activiti-8.7.0-blue.svg)](https://www.activiti.org/)
[![Vue](https://img.shields.io/badge/Vue-3.4-42b883.svg)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479a1.svg)](https://www.mysql.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](./LICENSE)

面向 Java 全栈开发者、流程引擎学习者与企业内部审批平台建设者。代码可直接运行，数据库迁移脚本、中文种子数据、UI 效果图与三层验证证据全部随仓库交付。

---

> **English**: FlowOrchestrator — an open-source workflow and process orchestration platform built on Activiti 8 (BPMN 2.0), Spring Boot 3.2.7 and Vue 3.4. 38 business tables cover a visual process designer, form modeling, approval runtime, service integration, SLA governance and 8 business/engine reconciliation checks; immutable process versions keep in-flight instances stable when a workflow is redesigned.

<!-- 搜索关键词：流程编排 工作流引擎 审批流 Activiti BPMN 2.0 流程设计器 表单建模 低代码 Spring Boot 3 Vue 3 Java 21 MySQL 开源 workflow engine approval system bpmn process orchestration java -->

## 为什么值得 Star

传统审批系统常见三类问题：**流程改版导致在途实例错乱**、**业务表与引擎表各记各的账**、**加一个字段/审批人就要改表结构**。织流用四个工程约束逐一化解：

| 设计约束 | 落地做法 | 解决的问题 |
|---|---|---|
| **不与引擎重复造表** | `ACT_RE_* / ACT_RU_* / ACT_HI_* / ACT_GE_*` 由 Activiti 维护；业务侧 38 张 `wf_` 表只存业务语义、关联键、审计与规则 | 避免双写不一致 |
| **版本不可变** | 发布即冻结 BPMN XML 与节点配置，旧版本转 `ARCHIVED`；在途实例通过 `proc_version_id` 锁版 | 改版不影响在途审批 |
| **列转行抗重复** | 表单字段 `wf_form_field`、实例变量 `wf_instance_variable`、节点配置 `wf_node_config`、候选人 `wf_task_candidate` | 新增字段/审批人 **零 DDL** |
| **8 项对账守口径** | 实例总数、在途实例、待办任务、候选人、变量快照、版本锁定、服务调用幂等、审计完整 | 任意时刻一键验证业务与引擎一致 |

全链路幂等键覆盖发起、待办、服务执行、Webhook 回调、消息事件、通知与异常重试；Long 主键统一序列化为字符串，避免前端精度丢失。

---

## 界面预览

| 工作台首页 | 流程设计器 |
|---|---|
| ![工作台首页](docs/design/ui/runtime/01-工作台首页.png) | ![流程设计器](docs/design/ui/runtime/02-流程设计器.png) |

| 我的待办（审批抽屉） | 实例追踪 |
|---|---|
| ![我的待办](docs/design/ui/runtime/03-我的待办.png) | ![实例追踪](docs/design/ui/runtime/04-实例追踪.png) |

| 8 项对账报告 | 指标看板 |
|---|---|
| ![对账报告](docs/design/ui/runtime/05-对账报告.png) | ![指标看板](docs/design/ui/runtime/06-指标看板.png) |

更多页面见 [全站高保真效果图](docs/design/ui/流程编排系统-全站效果图.html)（单文件、零外部依赖、30 个界面可点击切换）与 `docs/design/ui/runtime/` 下 9 张运行截图。

---

## 系统架构

```mermaid
flowchart TB
  subgraph FE["前端 Vue 3 + Element Plus + ECharts（9046）"]
    A1[设计态：流程设计器 / 表单设计器 / 版本管理]
    A2[运行态：我的发起 / 我的待办 / 实例追踪]
    A3[治理态：SLA / 对账报告 / 指标看板 / 连接器]
  end
  subgraph BE["后端 Spring Boot 3.2.7（8146）"]
    B1[DefinitionService 发布校验与锁版]
    B2[RuntimeService 幂等发起与变量快照]
    B3[TaskService 审批 / 驳回 / 转办 / 加签]
    B4[ConnectorService HTTP 服务任务与 Webhook]
    B5[ReconcileService 8 项对账]
  end
  subgraph DB["MySQL 8"]
    C1[38 张 wf_ 业务表]
    C2[ACT_RE / ACT_RU / ACT_HI / ACT_GE 引擎表]
  end
  FE --> BE
  B1 --> C1 & C2
  B2 --> C1 & C2
  B3 --> C1 & C2
  B4 --> C1 & C2
  B5 --> C1 & C2
```

### 6 大子系统 / 29 个功能页

| 子系统 | 主要页面 |
|---|---|
| 流程设计 | 流程分类、流程定义、BPMN 设计器、表单设计器、版本管理与发布校验 |
| 我的工作 | 我的发起、我的待办、已办任务、抄送我的 |
| 流程监控 | 实例列表、实例追踪、SLA 策略与超时扫描、异常重试 |
| 服务集成 | 连接器目录、HTTP 连接器配置、执行日志、Webhook 订阅、消息事件 |
| 规则与通知 | 审批矩阵、动态路由、网关条件、通知模板与发送日志 |
| 治理中心 | 流程授权与委托、操作审计、8 项对账报告、指标看板 |

---

## 8 项对账口径

点击「治理中心 → 对账报告」或调用 `POST /api/wf/reconcile/run`，输出逐项 `bizCount / engineCount / diff / result`：

| # | 对账项 | 业务侧 | 引擎侧 |
|---|---|---|---|
| 1 | 实例总数一致 | `wf_instance`（排除演示基线） | `ACT_HI_PROCINST` |
| 2 | 在途实例一致 | `wf_instance.status=RUNNING` | `ACT_RU_EXECUTION` 顶层 |
| 3 | 待办任务一致 | `wf_task`（仅 `PENDING`） | `ACT_RU_TASK` |
| 4 | 候选人一致 | `wf_task_candidate` | `ACT_RU_IDENTITYLINK`（`TASK_ID_ IS NOT NULL`） |
| 5 | 变量快照一致 | `wf_instance_variable` 最新 `version_seq` | `ACT_HI_VARINST` 业务变量 |
| 6 | 版本锁定 | 在途实例 `proc_version_id` | `ACT_RU_EXECUTION.PROC_DEF_ID_` |
| 7 | 服务调用幂等 | `wf_service_execution` 总数 | 唯一幂等键数 |
| 8 | 审计完整 | `wf_process_audit` 总数 | 含操作类型的审计数 |

演示基线 `ACT_SEED_* / ACT_TASK_SEED_*` 单独以 `seedDemoCount` 披露，不计入引擎差异。

---

## 快速开始

**环境要求**：JDK 21、Maven 3.8+、Node.js 18+、MySQL 8.0+

```bash
# 1. 建库并执行迁移（38 张表 + 98 行中文种子）
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS flow_orchestrator DEFAULT CHARACTER SET utf8mb4;"
mysql -uroot -p flow_orchestrator < flow_orchestrator-server/src/main/resources/db/migration/V1_0__wf_core.sql
mysql -uroot -p flow_orchestrator < flow_orchestrator-server/src/main/resources/db/migration/V1_1__wf_seed.sql

# 2. 启动后端（端口 8146；pom 自带 Alfresco Nexus 仓库， Activiti 8.x 制品仅发布于此）
mvn -f flow_orchestrator-server/pom.xml clean package -B
java -jar flow_orchestrator-server/target/flow_orchestrator_server-1.0.0.jar

# 3. 启动前端（端口 9046，/api 代理到 8146）
npm --prefix flow_orchestrator-web install
npm --prefix flow_orchestrator-web run dev
```

打开 <http://127.0.0.1:9046>，演示账号 **`admin` / `123456`**。

> **安全提示**：`application.yml` 中的 `root/root` 仅为本机演示默认值，部署到生产环境前请通过环境变量或配置中心替换数据库口令、启用真实鉴权并接入组织主数据。

---

## 目录结构

```text
.
├── flow_orchestrator-server/          # Spring Boot 3 后端（104 个源文件）
│   └── src/main/resources/db/migration/
│       ├── V1_0__wf_core.sql          # 38 张 wf_ 表：41 FK / 46 CHECK / 31 唯一索引
│       └── V1_1__wf_seed.sql          # 98 行中文种子（采购合同审批、费用报销审批）
├── flow_orchestrator-web/             # Vue 3 + Element Plus 前端（30 个路由）
├── docs/
│   ├── requirements/                  # S1 需求与验收标准
│   ├── plans/                         # 实现计划与全局约束
│   └── design/ui/                     # 全站效果图 HTML + 9 张运行截图
└── scripts/
    ├── gen_schema.py / gen_code.py    # DDL 与 Entity/Mapper 同源生成
    ├── e2e_api_check.py               # 接口层 30 项端到端验证
    └── e2e_ui_check.cjs               # 真浏览器 30 路由 + console 零报错走查
```

## 验证结果

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
API E2E: 30/30 PASS
ROUTES: 30 CONSOLE_ERRORS: 0
8/8 对账 PASS
```

---

## 已知边界与路线图

- 驳回采用「终止实例 + 记录意见」口径（Activiti 8.7 开源版无 Flowable 式任意节点跳转 API）；后续以「终止 + 重发起 + 父子关联」实现跳转重审。
- 加签当前为候选加签（或签），生产版改为真正并行多实例。
- 服务任务当前为同步委托 + 内置 `/api/wf/mock/*` 演示端点；下一步接入异步作业执行器与 `runtimeService.trigger`。
- 前端设计器当前为 SVG 交互原型，计划接入真实 `bpmn-js` 拖拽建模。
- 演示环境未接入组织主数据，生产环境应由 `UserGroupManager` 精确解析候选组。

<!-- TRAFFIC-BOOST:START -->

## 相关项目与全仓导航

| 分组 | 仓库 |
|---|---|
| 代码生成与 AI 工程 | [majiang-codegen](https://github.com/hustxia/majiang-codegen) · [majiang-codegen-mcp](https://github.com/hustxia/majiang-codegen-mcp) · [codegen-from-scratch](https://github.com/hustxia/codegen-from-scratch) · [agent_skill_hub](https://github.com/hustxia/agent_skill_hub) · [agent_fleet_console](https://github.com/hustxia/agent_fleet_console) |
| 企业业务系统 | [erp_system](https://github.com/hustxia/erp_system) · [supplier_procurement](https://github.com/hustxia/supplier_procurement) · [wms_warehouse-cloud](https://github.com/hustxia/wms_warehouse-cloud) · [property_management](https://github.com/hustxia/property_management) · [village_affairs](https://github.com/hustxia/village_affairs) · [hotel](https://github.com/hustxia/hotel) · [flow_orchestrator](https://github.com/hustxia/flow_orchestrator) · [Joy-Collection-Mall](https://github.com/hustxia/Joy-Collection-Mall) |
| 开源中文书 | [Java-backend](https://github.com/hustxia/Java-backend) · [Anti-fraud-Guide](https://github.com/hustxia/Anti-fraud-Guide) · [love-studies](https://github.com/hustxia/love-studies) · [life-stop-loss-handbook](https://github.com/hustxia/life-stop-loss-handbook) |

> 全部开源项目导航见作者主页：<https://github.com/hustxia> · 参与贡献见 [CONTRIBUTING](.github/CONTRIBUTING.md)
<!-- TRAFFIC-BOOST:END -->

## 关键词

`#Activiti` `#BPMN2` `#流程编排` `#工作流引擎` `#审批流` `#Spring Boot 3` `#Vue 3` `#Java 21` `#MyBatis-Plus` `#MySQL` `#低代码` `#流程设计器` `#workflow-engine` `#bpmn-js` `#approval-system`

## 贡献与许可

欢迎提交 Issue 与 PR，尤其欢迎 BPMN 设计器、DMN 规则引擎、组织主数据适配等方向的共建。本项目采用 [MIT License](./LICENSE)。
