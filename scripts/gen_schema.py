#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""生成织流流程编排系统 38 张 wf_ 表 DDL 与自洽中文种子数据。"""
from pathlib import Path

ROOT = Path("D:/workspace/flow_orchestrator/flow_orchestrator-server/src/main/resources/db/migration")
ROOT.mkdir(parents=True, exist_ok=True)

AUDIT = [
    ("deleted", "tinyint", "NOT NULL DEFAULT 0", "逻辑删除 0正常 1删除"),
    ("create_by", "varchar(64)", "DEFAULT NULL", "创建人"),
    ("create_time", "datetime", "DEFAULT CURRENT_TIMESTAMP", "创建时间"),
    ("update_by", "varchar(64)", "DEFAULT NULL", "更新人"),
    ("update_time", "datetime", "DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP", "更新时间"),
]

# (表名, 中文名, 业务列[(名, 类型, 约束, 注释)], 唯一索引[(名, 列)], 普通索引[(名, 列)], 外键[(名, 列, 目标表, 目标列)], CHECK[(名, 表达式)])
TABLES = [
    # ---- 3.1 流程定义域 8 ----
    ("wf_process_category", "流程分类", [
        ("parent_id", "bigint", "DEFAULT NULL", "上级分类ID"),
        ("category_code", "varchar(64)", "NOT NULL", "分类编码"),
        ("category_name", "varchar(128)", "NOT NULL", "分类名称"),
        ("sort_no", "int", "NOT NULL DEFAULT 0", "排序号"),
        ("is_leaf", "tinyint", "NOT NULL DEFAULT 1", "是否末级 0否 1是"),
    ], [("uk_wf_cat_code", "category_code")], [("idx_wf_cat_parent", "parent_id")],
       [("fk_wf_cat_parent", "parent_id", "wf_process_category", "id")],
       [("ck_wf_cat_leaf", "is_leaf IN (0,1)")]),

    ("wf_process_definition", "流程定义主档", [
        ("process_code", "varchar(64)", "NOT NULL", "流程编码"),
        ("process_name", "varchar(128)", "NOT NULL", "流程名称"),
        ("category_id", "bigint", "NOT NULL", "分类ID"),
        ("icon", "varchar(64)", "DEFAULT NULL", "图标"),
        ("owner_id", "varchar(64)", "DEFAULT NULL", "负责人ID"),
        ("form_template_id", "bigint", "DEFAULT NULL", "绑定表单模板ID"),
        ("sla_policy_id", "bigint", "DEFAULT NULL", "默认SLA策略ID(逻辑引用)"),
        ("enabled", "tinyint", "NOT NULL DEFAULT 1", "启用状态 0停用 1启用"),
        ("description", "varchar(512)", "DEFAULT NULL", "说明"),
    ], [("uk_wf_def_code", "process_code")], [("idx_wf_def_cat", "category_id"), ("idx_wf_def_enabled", "enabled")],
       [("fk_wf_def_cat", "category_id", "wf_process_category", "id"),
        ("fk_wf_def_form", "form_template_id", "wf_form_template", "id")],
       [("ck_wf_def_enabled", "enabled IN (0,1)")]),

    ("wf_process_version", "流程版本", [
        ("process_definition_id", "bigint", "NOT NULL", "流程定义ID"),
        ("version_no", "int", "NOT NULL", "版本号"),
        ("bpmn_xml", "longtext", "NOT NULL", "BPMN 2.0 XML"),
        ("bpmn_sha256", "char(64)", "NOT NULL", "BPMN XML摘要"),
        ("activiti_deployment_id", "varchar(64)", "DEFAULT NULL", "Activiti部署ID"),
        ("activiti_process_def_id", "varchar(128)", "DEFAULT NULL", "Activiti流程定义ID"),
        ("process_def_key", "varchar(128)", "NOT NULL", "Activiti流程定义KEY"),
        ("publish_status", "varchar(20)", "NOT NULL DEFAULT 'DRAFT'", "发布状态 DRAFT/PUBLISHED/ARCHIVED"),
        ("change_note", "varchar(512)", "DEFAULT NULL", "变更说明"),
        ("published_by", "varchar(64)", "DEFAULT NULL", "发布人"),
        ("published_time", "datetime", "DEFAULT NULL", "发布时间"),
    ], [("uk_wf_ver_def_no", "process_definition_id,version_no"), ("uk_wf_ver_deploy", "activiti_deployment_id")],
       [("idx_wf_ver_status", "publish_status"), ("idx_wf_ver_key", "process_def_key")],
       [("fk_wf_ver_def", "process_definition_id", "wf_process_definition", "id")],
       [("ck_wf_ver_status", "publish_status IN ('DRAFT','PUBLISHED','ARCHIVED')")]),

    ("wf_node_config", "节点扩展配置", [
        ("process_version_id", "bigint", "NOT NULL", "流程版本ID"),
        ("bpmn_node_id", "varchar(64)", "NOT NULL", "BPMN节点ID"),
        ("node_name", "varchar(128)", "NOT NULL", "节点名称"),
        ("node_type", "varchar(32)", "NOT NULL", "节点类型 USER_TASK/SERVICE_TASK/GATEWAY"),
        ("assignee_strategy", "varchar(32)", "DEFAULT 'GROUP'", "审批人策略 USER/GROUP/EXPRESSION/INITIATOR_LEADER"),
        ("candidate_expr", "varchar(256)", "DEFAULT NULL", "候选人表达式或组编码"),
        ("sign_ratio", "decimal(5,2)", "DEFAULT 100.00", "会签通过比例"),
        ("timeout_minutes", "int", "DEFAULT NULL", "超时分钟"),
        ("allowed_actions", "varchar(256)", "DEFAULT 'APPROVE,REJECT,TRANSFER,ADD_SIGN,COMMENT'", "允许动作"),
        ("reject_target_node", "varchar(64)", "DEFAULT NULL", "驳回目标节点"),
        ("notify_template_id", "bigint", "DEFAULT NULL", "通知模板ID"),
        ("field_permissions", "text", "DEFAULT NULL", "字段权限JSON"),
        ("allow_add_sign", "tinyint", "NOT NULL DEFAULT 1", "允许加签"),
        ("allow_transfer", "tinyint", "NOT NULL DEFAULT 1", "允许转办"),
    ], [("uk_wf_node_ver_bpmn", "process_version_id,bpmn_node_id")],
       [("idx_wf_node_type", "node_type")],
       [("fk_wf_node_ver", "process_version_id", "wf_process_version", "id")],
       [("ck_wf_node_type", "node_type IN ('START_EVENT','END_EVENT','USER_TASK','SERVICE_TASK','GATEWAY')"),
        ("ck_wf_node_ratio", "sign_ratio >= 0 AND sign_ratio <= 100")]),

    ("wf_form_template", "表单模板", [
        ("form_code", "varchar(64)", "NOT NULL", "表单编码"),
        ("form_name", "varchar(128)", "NOT NULL", "表单名称"),
        ("form_type", "varchar(32)", "NOT NULL DEFAULT 'START'", "表单类型 START/APPROVE"),
        ("layout_json", "text", "DEFAULT NULL", "布局JSON"),
        ("enabled", "tinyint", "NOT NULL DEFAULT 1", "启用状态"),
    ], [("uk_wf_form_code", "form_code")], [("idx_wf_form_enabled", "enabled")], [],
       [("ck_wf_form_type", "form_type IN ('START','APPROVE')"),
        ("ck_wf_form_enabled", "enabled IN (0,1)")]),

    ("wf_form_field", "表单字段", [
        ("form_template_id", "bigint", "NOT NULL", "表单模板ID"),
        ("field_code", "varchar(64)", "NOT NULL", "字段编码"),
        ("field_name", "varchar(128)", "NOT NULL", "字段名称"),
        ("field_type", "varchar(32)", "NOT NULL", "字段类型 STRING/NUMBER/DECIMAL/DATE/SELECT/TEXTAREA"),
        ("required", "tinyint", "NOT NULL DEFAULT 0", "是否必填"),
        ("default_value", "varchar(256)", "DEFAULT NULL", "默认值"),
        ("validate_rules", "varchar(512)", "DEFAULT NULL", "校验规则JSON"),
        ("dict_code", "varchar(64)", "DEFAULT NULL", "字典编码"),
        ("sort_no", "int", "NOT NULL DEFAULT 0", "排序号"),
    ], [("uk_wf_field_form_code", "form_template_id,field_code")], [("idx_wf_field_form", "form_template_id")],
       [("fk_wf_field_form", "form_template_id", "wf_form_template", "id")],
       [("ck_wf_field_required", "required IN (0,1)")]),

    ("wf_form_binding", "表单版本绑定", [
        ("process_version_id", "bigint", "NOT NULL", "流程版本ID"),
        ("form_template_id", "bigint", "NOT NULL", "表单模板ID"),
        ("bind_stage", "varchar(32)", "NOT NULL DEFAULT 'START'", "绑定阶段 START/APPROVE"),
        ("field_mapping_json", "text", "DEFAULT NULL", "字段映射JSON"),
    ], [("uk_wf_bind_ver_form_stage", "process_version_id,form_template_id,bind_stage")], [],
       [("fk_wf_bind_ver", "process_version_id", "wf_process_version", "id"),
        ("fk_wf_bind_form", "form_template_id", "wf_form_template", "id")],
       [("ck_wf_bind_stage", "bind_stage IN ('START','APPROVE')")]),

    ("wf_process_resource", "流程资源文件", [
        ("process_version_id", "bigint", "NOT NULL", "流程版本ID"),
        ("resource_type", "varchar(32)", "NOT NULL", "资源类型 IMAGE/FILE/SCRIPT"),
        ("resource_name", "varchar(256)", "NOT NULL", "资源名称"),
        ("object_key", "varchar(512)", "DEFAULT NULL", "对象存储键"),
        ("file_digest", "char(64)", "DEFAULT NULL", "文件摘要"),
    ], [], [("idx_wf_res_ver", "process_version_id")],
       [("fk_wf_res_ver", "process_version_id", "wf_process_version", "id")],
       [("ck_wf_res_type", "resource_type IN ('IMAGE','FILE','SCRIPT')")]),

    # ---- 3.2 组织与授权域 4 ----
    ("wf_actor", "流程参与人映射", [
        ("user_id", "varchar(64)", "NOT NULL", "用户ID"),
        ("actor_name", "varchar(128)", "DEFAULT NULL", "显示姓名(冗余展示)"),
        ("actor_type", "varchar(32)", "NOT NULL DEFAULT 'USER'", "参与人类型 USER/DELEGATE"),
        ("default_tenant", "varchar(64)", "NOT NULL DEFAULT 'DEFAULT'", "默认租户"),
        ("status", "tinyint", "NOT NULL DEFAULT 1", "状态 0停用 1启用"),
    ], [("uk_wf_actor_user", "user_id")], [("idx_wf_actor_status", "status")], [],
       [("ck_wf_actor_type", "actor_type IN ('USER','DELEGATE')"),
        ("ck_wf_actor_status", "status IN (0,1)")]),

    ("wf_actor_group", "参与人组映射", [
        ("group_code", "varchar(64)", "NOT NULL", "分组编码"),
        ("group_name", "varchar(128)", "NOT NULL", "分组名称"),
        ("group_type", "varchar(32)", "NOT NULL", "组类型 ORG/ROLE/POSITION"),
        ("source_system", "varchar(64)", "NOT NULL DEFAULT 'ERP'", "来源系统"),
        ("external_id", "varchar(64)", "DEFAULT NULL", "外部主键"),
    ], [("uk_wf_group_code", "group_code")], [("idx_wf_group_type", "group_type")], [],
       [("ck_wf_group_type", "group_type IN ('ORG','ROLE','POSITION')")]),

    ("wf_process_grant", "流程发起权限", [
        ("process_definition_id", "bigint", "NOT NULL", "流程定义ID"),
        ("grant_type", "varchar(32)", "NOT NULL", "授权对象类型 USER/GROUP/ALL"),
        ("grant_target_id", "varchar(64)", "NOT NULL", "授权对象ID"),
        ("permission_type", "varchar(32)", "NOT NULL", "权限类型 START/VIEW_ALL/MANAGE"),
        ("effective_from", "datetime", "DEFAULT NULL", "生效时间"),
        ("effective_to", "datetime", "DEFAULT NULL", "失效时间"),
    ], [("uk_wf_grant_def_obj_perm", "process_definition_id,grant_type,grant_target_id,permission_type")], [],
       [("fk_wf_grant_def", "process_definition_id", "wf_process_definition", "id")],
       [("ck_wf_grant_type", "grant_type IN ('USER','GROUP','ALL')"),
        ("ck_wf_grant_perm", "permission_type IN ('START','VIEW_ALL','MANAGE')")]),

    ("wf_delegation", "委托代理", [
        ("delegator_id", "varchar(64)", "NOT NULL", "委托人ID"),
        ("delegate_id", "varchar(64)", "NOT NULL", "代理人ID"),
        ("process_definition_id", "bigint", "DEFAULT NULL", "流程定义ID(NULL=全部)"),
        ("start_time", "datetime", "NOT NULL", "开始时间"),
        ("end_time", "datetime", "NOT NULL", "结束时间"),
        ("status", "varchar(20)", "NOT NULL DEFAULT 'ACTIVE'", "状态 ACTIVE/EXPIRED/REVOKED"),
        ("reason", "varchar(256)", "DEFAULT NULL", "委托原因"),
    ], [], [("idx_wf_deleg_delegator", "delegator_id"), ("idx_wf_deleg_status", "status")],
       [("fk_wf_deleg_def", "process_definition_id", "wf_process_definition", "id")],
       [("ck_wf_deleg_status", "status IN ('ACTIVE','EXPIRED','REVOKED')"),
        ("ck_wf_deleg_time", "end_time >= start_time")]),

    # ---- 3.3 路由与规则域 3 ----
    ("wf_approval_matrix", "分级审批矩阵", [
        ("process_definition_id", "bigint", "NOT NULL", "流程定义ID"),
        ("biz_domain", "varchar(64)", "NOT NULL", "业务域"),
        ("condition_field", "varchar(64)", "NOT NULL", "条件字段"),
        ("operator", "varchar(16)", "NOT NULL", "比较运算符 GT/GTE/LT/LTE/EQ"),
        ("threshold", "decimal(18,4)", "NOT NULL", "阈值"),
        ("target_node_key", "varchar(64)", "NOT NULL", "目标节点键"),
        ("approval_group_id", "varchar(64)", "NOT NULL", "审批组ID"),
        ("priority", "int", "NOT NULL DEFAULT 10", "优先级(小优先)"),
        ("enabled", "tinyint", "NOT NULL DEFAULT 1", "启用状态"),
    ], [], [("idx_wf_matrix_def", "process_definition_id,priority")],
       [("fk_wf_matrix_def", "process_definition_id", "wf_process_definition", "id")],
       [("ck_wf_matrix_op", "operator IN ('GT','GTE','LT','LTE','EQ')"),
        ("ck_wf_matrix_enabled", "enabled IN (0,1)")]),

    ("wf_routing_rule", "动态审批人路由", [
        ("process_version_id", "bigint", "NOT NULL", "流程版本ID"),
        ("bpmn_node_id", "varchar(64)", "NOT NULL", "BPMN节点ID"),
        ("rule_name", "varchar(128)", "NOT NULL", "规则名称"),
        ("expression", "varchar(512)", "DEFAULT NULL", "条件表达式"),
        ("candidate_source_type", "varchar(32)", "NOT NULL", "候选人来源 GROUP/USER/EXPRESSION"),
        ("candidate_group_id", "varchar(64)", "DEFAULT NULL", "候选人组ID"),
        ("fallback_strategy", "varchar(32)", "NOT NULL DEFAULT 'ADMIN'", "回退策略 ADMIN/REJECT"),
        ("priority", "int", "NOT NULL DEFAULT 10", "优先级"),
        ("enabled", "tinyint", "NOT NULL DEFAULT 1", "启用状态"),
    ], [], [("idx_wf_route_ver_node", "process_version_id,bpmn_node_id,priority")],
       [("fk_wf_route_ver", "process_version_id", "wf_process_version", "id")],
       [("ck_wf_route_src", "candidate_source_type IN ('GROUP','USER','EXPRESSION')"),
        ("ck_wf_route_fallback", "fallback_strategy IN ('ADMIN','REJECT')")]),

    ("wf_condition_rule", "网关条件规则", [
        ("process_version_id", "bigint", "NOT NULL", "流程版本ID"),
        ("bpmn_node_id", "varchar(64)", "NOT NULL", "BPMN网关节点ID"),
        ("branch_id", "varchar(64)", "NOT NULL", "分支ID"),
        ("condition_expr", "varchar(512)", "NOT NULL", "条件表达式"),
        ("description", "varchar(256)", "DEFAULT NULL", "说明"),
        ("priority", "int", "NOT NULL DEFAULT 10", "优先级"),
    ], [("uk_wf_cond_ver_node_branch", "process_version_id,bpmn_node_id,branch_id")], [],
       [("fk_wf_cond_ver", "process_version_id", "wf_process_version", "id")], []),

    # ---- 3.4 运行与任务域 9 ----
    ("wf_instance", "流程实例业务主档", [
        ("process_definition_id", "bigint", "NOT NULL", "流程定义ID"),
        ("process_version_id", "bigint", "NOT NULL", "流程版本ID(版本锁定)"),
        ("activiti_instance_id", "varchar(64)", "DEFAULT NULL", "Activiti实例ID"),
        ("business_key", "varchar(128)", "NOT NULL", "业务关联键"),
        ("biz_type", "varchar(64)", "NOT NULL", "业务类型"),
        ("biz_id", "varchar(64)", "NOT NULL", "业务单据ID"),
        ("starter_id", "varchar(64)", "NOT NULL", "发起人ID"),
        ("title", "varchar(256)", "NOT NULL", "实例标题"),
        ("status", "varchar(20)", "NOT NULL DEFAULT 'RUNNING'", "状态 RUNNING/COMPLETED/REJECTED/WITHDRAWN"),
        ("current_node_key", "varchar(64)", "DEFAULT NULL", "当前节点键"),
        ("sla_deadline", "datetime", "DEFAULT NULL", "SLA截止时间"),
        ("end_time", "datetime", "DEFAULT NULL", "结束时间"),
        ("idempotency_key", "varchar(96)", "NOT NULL", "幂等键"),
    ], [("uk_wf_inst_idem", "idempotency_key"), ("uk_wf_inst_bizkey", "business_key")],
       [("idx_wf_inst_def", "process_definition_id"), ("idx_wf_inst_status", "status"), ("idx_wf_inst_starter", "starter_id")],
       [("fk_wf_inst_def", "process_definition_id", "wf_process_definition", "id"),
        ("fk_wf_inst_ver", "process_version_id", "wf_process_version", "id")],
       [("ck_wf_inst_status", "status IN ('RUNNING','COMPLETED','REJECTED','WITHDRAWN')")]),

    ("wf_instance_variable", "实例变量快照", [
        ("instance_id", "bigint", "NOT NULL", "实例ID"),
        ("var_key", "varchar(64)", "NOT NULL", "变量键"),
        ("var_type", "varchar(32)", "NOT NULL", "变量类型 STRING/NUMBER/DATE/BOOLEAN"),
        ("value_text", "text", "DEFAULT NULL", "变量值文本"),
        ("value_num", "decimal(18,6)", "DEFAULT NULL", "变量值数值"),
        ("value_time", "datetime", "DEFAULT NULL", "变量值时间"),
        ("source", "varchar(20)", "NOT NULL DEFAULT 'START'", "来源 START/APPROVE/SERVICE"),
        ("version_seq", "int", "NOT NULL DEFAULT 1", "版本序号"),
    ], [("uk_wf_var_inst_key_ver", "instance_id,var_key,version_seq")], [("idx_wf_var_inst", "instance_id")],
       [("fk_wf_var_inst", "instance_id", "wf_instance", "id")],
       [("ck_wf_var_source", "source IN ('START','APPROVE','SERVICE')")]),

    ("wf_task", "业务任务视图", [
        ("instance_id", "bigint", "NOT NULL", "实例ID"),
        ("activiti_task_id", "varchar(64)", "DEFAULT NULL", "Activiti任务ID"),
        ("node_key", "varchar(64)", "NOT NULL", "节点键"),
        ("node_name", "varchar(128)", "NOT NULL", "节点名称"),
        ("task_title", "varchar(256)", "DEFAULT NULL", "任务标题"),
        ("task_status", "varchar(20)", "NOT NULL DEFAULT 'PENDING'", "状态 PENDING/COMPLETED/CANCELLED/TRANSFERRED"),
        ("assignee_id", "varchar(64)", "DEFAULT NULL", "签收人ID"),
        ("arrive_time", "datetime", "NOT NULL DEFAULT CURRENT_TIMESTAMP", "到达时间"),
        ("finish_time", "datetime", "DEFAULT NULL", "完成时间"),
        ("sla_deadline", "datetime", "DEFAULT NULL", "SLA截止时间"),
        ("idempotency_key", "varchar(96)", "NOT NULL", "幂等键"),
    ], [("uk_wf_task_idem", "idempotency_key"), ("uk_wf_task_act", "activiti_task_id")],
       [("idx_wf_task_inst", "instance_id"), ("idx_wf_task_status", "task_status"), ("idx_wf_task_assignee", "assignee_id")],
       [("fk_wf_task_inst", "instance_id", "wf_instance", "id")],
       [("ck_wf_task_status", "task_status IN ('PENDING','COMPLETED','CANCELLED','TRANSFERRED')")]),

    ("wf_task_candidate", "任务候选人/候选组", [
        ("task_id", "bigint", "NOT NULL", "任务ID"),
        ("candidate_type", "varchar(16)", "NOT NULL", "候选类型 USER/GROUP"),
        ("candidate_id", "varchar(64)", "NOT NULL", "候选对象ID"),
        ("assign_mode", "varchar(16)", "NOT NULL DEFAULT 'ANY'", "分派方式 ANY/ALL/DELEGATE"),
    ], [("uk_wf_cand_task_obj", "task_id,candidate_type,candidate_id")], [("idx_wf_cand_obj", "candidate_type,candidate_id")],
       [("fk_wf_cand_task", "task_id", "wf_task", "id")],
       [("ck_wf_cand_type", "candidate_type IN ('USER','GROUP')"),
        ("ck_wf_cand_mode", "assign_mode IN ('ANY','ALL','DELEGATE')")]),

    ("wf_task_comment", "审批意见", [
        ("task_id", "bigint", "NOT NULL", "任务ID"),
        ("instance_id", "bigint", "NOT NULL", "实例ID"),
        ("operator_id", "varchar(64)", "NOT NULL", "操作人ID"),
        ("action", "varchar(20)", "NOT NULL", "动作 APPROVE/REJECT/TRANSFER/ADD_SIGN/WITHDRAW/COMMENT"),
        ("comment_content", "text", "DEFAULT NULL", "意见内容"),
        ("attachment_ids", "varchar(512)", "DEFAULT NULL", "附件IDs JSON"),
    ], [], [("idx_wf_comment_task", "task_id"), ("idx_wf_comment_inst", "instance_id")],
       [("fk_wf_comment_task", "task_id", "wf_task", "id"),
        ("fk_wf_comment_inst", "instance_id", "wf_instance", "id")],
       [("ck_wf_comment_action", "action IN ('APPROVE','REJECT','TRANSFER','ADD_SIGN','WITHDRAW','COMMENT')")]),

    ("wf_task_attachment", "任务附件", [
        ("task_id", "bigint", "NOT NULL", "任务ID"),
        ("instance_id", "bigint", "NOT NULL", "实例ID"),
        ("file_name", "varchar(256)", "NOT NULL", "文件名"),
        ("object_key", "varchar(512)", "NOT NULL", "对象存储键"),
        ("file_size", "bigint", "NOT NULL DEFAULT 0", "文件大小(字节)"),
        ("uploader_id", "varchar(64)", "NOT NULL", "上传者ID"),
    ], [], [("idx_wf_attach_task", "task_id")],
       [("fk_wf_attach_task", "task_id", "wf_task", "id"),
        ("fk_wf_attach_inst", "instance_id", "wf_instance", "id")],
       [("ck_wf_attach_size", "file_size >= 0")]),

    ("wf_task_transfer", "转办/加签记录", [
        ("instance_id", "bigint", "NOT NULL", "实例ID"),
        ("from_task_id", "bigint", "NOT NULL", "原任务ID"),
        ("to_task_id", "bigint", "DEFAULT NULL", "新任务ID"),
        ("op_type", "varchar(20)", "NOT NULL", "操作类型 TRANSFER/ADD_SIGN"),
        ("from_user_id", "varchar(64)", "NOT NULL", "原处理人ID"),
        ("to_user_id", "varchar(64)", "NOT NULL", "目标处理人ID"),
        ("reason", "varchar(256)", "DEFAULT NULL", "原因"),
    ], [], [("idx_wf_transfer_inst", "instance_id")],
       [("fk_wf_transfer_inst", "instance_id", "wf_instance", "id"),
        ("fk_wf_transfer_from", "from_task_id", "wf_task", "id")],
       [("ck_wf_transfer_op", "op_type IN ('TRANSFER','ADD_SIGN')")]),

    ("wf_instance_relation", "父子实例关联", [
        ("parent_instance_id", "bigint", "NOT NULL", "父实例ID"),
        ("child_instance_id", "bigint", "NOT NULL", "子实例ID"),
        ("relation_type", "varchar(20)", "NOT NULL", "关联类型 SUB_PROCESS/TRIGGER/COMPENSATION"),
        ("relation_key", "varchar(128)", "DEFAULT NULL", "关联键"),
    ], [("uk_wf_rel_parent_child", "parent_instance_id,child_instance_id,relation_type")], [],
       [("fk_wf_rel_parent", "parent_instance_id", "wf_instance", "id"),
        ("fk_wf_rel_child", "child_instance_id", "wf_instance", "id")],
       [("ck_wf_rel_type", "relation_type IN ('SUB_PROCESS','TRIGGER','COMPENSATION')")]),

    ("wf_draft", "发起草稿", [
        ("process_definition_id", "bigint", "NOT NULL", "流程定义ID"),
        ("starter_id", "varchar(64)", "NOT NULL", "发起人ID"),
        ("title", "varchar(256)", "DEFAULT NULL", "草稿标题"),
        ("form_data_json", "text", "NOT NULL", "表单数据JSON"),
        ("biz_type", "varchar(64)", "DEFAULT NULL", "业务类型"),
        ("biz_id", "varchar(64)", "DEFAULT NULL", "业务单据ID"),
    ], [], [("idx_wf_draft_starter", "starter_id,process_definition_id")],
       [("fk_wf_draft_def", "process_definition_id", "wf_process_definition", "id")], []),

    # ---- 3.5 连接器与集成域 5 ----
    ("wf_connector", "连接器目录", [
        ("connector_code", "varchar(64)", "NOT NULL", "连接器编码"),
        ("connector_name", "varchar(128)", "NOT NULL", "连接器名称"),
        ("connector_type", "varchar(32)", "NOT NULL", "类型 HTTP/WEBHOOK/SCRIPT/MESSAGE"),
        ("auth_type", "varchar(32)", "NOT NULL DEFAULT 'NONE'", "认证方式 NONE/BEARER/BASIC/HMAC"),
        ("timeout_ms", "int", "NOT NULL DEFAULT 5000", "超时毫秒"),
        ("enabled", "tinyint", "NOT NULL DEFAULT 1", "启用状态"),
    ], [("uk_wf_connector_code", "connector_code")], [],
       [], [("ck_wf_connector_type", "connector_type IN ('HTTP','WEBHOOK','SCRIPT','MESSAGE')"),
            ("ck_wf_connector_timeout", "timeout_ms > 0"),
            ("ck_wf_connector_enabled", "enabled IN (0,1)")]),

    ("wf_connector_config", "连接器实例配置", [
        ("connector_id", "bigint", "NOT NULL", "连接器ID"),
        ("config_code", "varchar(64)", "NOT NULL", "配置编码"),
        ("config_name", "varchar(128)", "NOT NULL", "配置名称"),
        ("target_url", "varchar(512)", "NOT NULL", "目标地址"),
        ("request_template", "text", "DEFAULT NULL", "请求模板JSON"),
        ("response_mapping", "text", "DEFAULT NULL", "响应映射JSON"),
        ("retry_count", "int", "NOT NULL DEFAULT 3", "重试次数"),
        ("retry_interval_sec", "int", "NOT NULL DEFAULT 10", "重试间隔秒"),
        ("idempotency_policy", "varchar(32)", "NOT NULL DEFAULT 'HEADER'", "幂等策略 HEADER/QUERY"),
        ("enabled", "tinyint", "NOT NULL DEFAULT 1", "启用状态"),
    ], [("uk_wf_cconf_code", "config_code")], [("idx_wf_cconf_conn", "connector_id")],
       [("fk_wf_cconf_conn", "connector_id", "wf_connector", "id")],
       [("ck_wf_cconf_retry", "retry_count >= 0 AND retry_interval_sec >= 0")]),

    ("wf_service_execution", "服务任务执行日志", [
        ("instance_id", "bigint", "NOT NULL", "实例ID"),
        ("activiti_execution_id", "varchar(64)", "DEFAULT NULL", "Activiti执行ID"),
        ("bpmn_node_id", "varchar(64)", "NOT NULL", "BPMN节点ID"),
        ("connector_config_id", "bigint", "NOT NULL", "连接器配置ID"),
        ("request_digest", "varchar(128)", "DEFAULT NULL", "请求摘要"),
        ("response_digest", "varchar(128)", "DEFAULT NULL", "响应摘要"),
        ("request_payload", "text", "DEFAULT NULL", "请求载荷JSON"),
        ("response_payload", "text", "DEFAULT NULL", "响应载荷JSON"),
        ("exec_status", "varchar(20)", "NOT NULL DEFAULT 'PENDING'", "状态 PENDING/RUNNING/SUCCESS/FAILED/RETRYING"),
        ("retry_count", "int", "NOT NULL DEFAULT 0", "已重试次数"),
        ("duration_ms", "int", "DEFAULT NULL", "耗时毫秒"),
        ("error_msg", "varchar(512)", "DEFAULT NULL", "错误信息"),
        ("idempotency_key", "varchar(96)", "NOT NULL", "幂等键"),
    ], [("uk_wf_svc_idem", "idempotency_key")],
       [("idx_wf_svc_inst", "instance_id"), ("idx_wf_svc_status", "exec_status")],
       [("fk_wf_svc_inst", "instance_id", "wf_instance", "id"),
        ("fk_wf_svc_conf", "connector_config_id", "wf_connector_config", "id")],
       [("ck_wf_svc_status", "exec_status IN ('PENDING','RUNNING','SUCCESS','FAILED','RETRYING')"),
        ("ck_wf_svc_retry", "retry_count >= 0")]),

    ("wf_webhook_subscription", "外部回调订阅", [
        ("instance_id", "bigint", "NOT NULL", "实例ID"),
        ("node_key", "varchar(64)", "NOT NULL", "节点键"),
        ("subscribe_token", "varchar(96)", "NOT NULL", "订阅令牌"),
        ("callback_url", "varchar(512)", "DEFAULT NULL", "回调URL"),
        ("expected_status", "varchar(32)", "DEFAULT 'SUCCESS'", "期望状态"),
        ("expire_time", "datetime", "NOT NULL", "过期时间"),
        ("callback_count", "int", "NOT NULL DEFAULT 0", "已回调次数"),
    ], [("uk_wf_hook_token", "subscribe_token")], [("idx_wf_hook_inst", "instance_id")],
       [("fk_wf_hook_inst", "instance_id", "wf_instance", "id")],
       [("ck_wf_hook_count", "callback_count >= 0")]),

    ("wf_message_event", "消息事件记录", [
        ("instance_id", "bigint", "DEFAULT NULL", "实例ID"),
        ("message_name", "varchar(128)", "NOT NULL", "消息名"),
        ("biz_key", "varchar(128)", "DEFAULT NULL", "业务关联键"),
        ("payload_json", "text", "DEFAULT NULL", "载荷JSON"),
        ("consume_status", "varchar(20)", "NOT NULL DEFAULT 'PENDING'", "消费状态 PENDING/CONSUMED/FAILED"),
        ("consume_time", "datetime", "DEFAULT NULL", "消费时间"),
        ("idempotency_key", "varchar(96)", "NOT NULL", "幂等键"),
    ], [("uk_wf_msg_idem", "idempotency_key")], [("idx_wf_msg_name", "message_name,consume_status")],
       [("fk_wf_msg_inst", "instance_id", "wf_instance", "id")],
       [("ck_wf_msg_status", "consume_status IN ('PENDING','CONSUMED','FAILED')")]),

    # ---- 3.6 通知与待办域 2 ----
    ("wf_notification_template", "通知模板", [
        ("template_code", "varchar(64)", "NOT NULL", "模板编码"),
        ("template_name", "varchar(128)", "NOT NULL", "模板名称"),
        ("channel", "varchar(20)", "NOT NULL", "渠道 INBOX/EMAIL/SMS/WECOM"),
        ("title_template", "varchar(256)", "NOT NULL", "标题模板"),
        ("content_template", "text", "NOT NULL", "正文模板"),
        ("trigger_event", "varchar(32)", "NOT NULL", "触发事件 TASK_ARRIVE/OVERDUE/FINISHED"),
        ("enabled", "tinyint", "NOT NULL DEFAULT 1", "启用状态"),
    ], [("uk_wf_ntpl_code", "template_code")], [], [],
       [("ck_wf_ntpl_channel", "channel IN ('INBOX','EMAIL','SMS','WECOM')"),
        ("ck_wf_ntpl_enabled", "enabled IN (0,1)")]),

    ("wf_notification_log", "通知发送日志", [
        ("instance_id", "bigint", "DEFAULT NULL", "实例ID"),
        ("task_id", "bigint", "DEFAULT NULL", "任务ID"),
        ("receiver_id", "varchar(64)", "NOT NULL", "接收人ID"),
        ("template_id", "bigint", "NOT NULL", "模板ID"),
        ("channel", "varchar(20)", "NOT NULL", "渠道"),
        ("send_status", "varchar(20)", "NOT NULL DEFAULT 'PENDING'", "发送状态 PENDING/SUCCESS/FAILED"),
        ("fail_reason", "varchar(512)", "DEFAULT NULL", "失败原因"),
        ("send_time", "datetime", "DEFAULT NULL", "发送时间"),
        ("idempotency_key", "varchar(96)", "NOT NULL", "幂等键"),
    ], [("uk_wf_nlog_idem", "idempotency_key")], [("idx_wf_nlog_inst", "instance_id")],
       [("fk_wf_nlog_tpl", "template_id", "wf_notification_template", "id")],
       [("ck_wf_nlog_status", "send_status IN ('PENDING','SUCCESS','FAILED')")]),

    # ---- 3.7 治理与监控域 7 ----
    ("wf_sla_policy", "SLA 策略", [
        ("policy_code", "varchar(64)", "NOT NULL", "策略编码"),
        ("policy_name", "varchar(128)", "NOT NULL", "策略名称"),
        ("process_definition_id", "bigint", "DEFAULT NULL", "流程定义ID(空=全局)"),
        ("node_key", "varchar(64)", "DEFAULT NULL", "节点键(空=全流程)"),
        ("warn_minutes", "int", "NOT NULL DEFAULT 60", "预警分钟"),
        ("timeout_minutes", "int", "NOT NULL DEFAULT 120", "超时分钟"),
        ("timeout_action", "varchar(32)", "NOT NULL DEFAULT 'REMIND'", "超时动作 REMIND/AUTO_TRANSFER/ESCALATE"),
        ("escalate_source", "varchar(64)", "DEFAULT NULL", "升级对象来源"),
        ("enabled", "tinyint", "NOT NULL DEFAULT 1", "启用状态"),
    ], [("uk_wf_sla_code", "policy_code")], [("idx_wf_sla_def", "process_definition_id")],
       [("fk_wf_sla_def", "process_definition_id", "wf_process_definition", "id")],
       [("ck_wf_sla_time", "timeout_minutes >= warn_minutes AND warn_minutes >= 0"),
        ("ck_wf_sla_action", "timeout_action IN ('REMIND','AUTO_TRANSFER','ESCALATE')")]),

    ("wf_sla_breach", "SLA 超时记录", [
        ("instance_id", "bigint", "NOT NULL", "实例ID"),
        ("task_id", "bigint", "DEFAULT NULL", "任务ID"),
        ("policy_id", "bigint", "NOT NULL", "策略ID"),
        ("overdue_minutes", "int", "NOT NULL DEFAULT 0", "超时分钟数"),
        ("handle_action", "varchar(32)", "DEFAULT NULL", "处理动作"),
        ("escalate_user_id", "varchar(64)", "DEFAULT NULL", "升级对象ID"),
        ("detected_time", "datetime", "NOT NULL DEFAULT CURRENT_TIMESTAMP", "发现时间"),
    ], [], [("idx_wf_breach_inst", "instance_id"), ("idx_wf_breach_task", "task_id")],
       [("fk_wf_breach_inst", "instance_id", "wf_instance", "id"),
        ("fk_wf_breach_policy", "policy_id", "wf_sla_policy", "id")],
       [("ck_wf_breach_overdue", "overdue_minutes >= 0")]),

    ("wf_process_audit", "操作审计(不可变)", [
        ("instance_id", "bigint", "DEFAULT NULL", "实例ID"),
        ("task_id", "bigint", "DEFAULT NULL", "任务ID"),
        ("operator_id", "varchar(64)", "NOT NULL", "操作人ID"),
        ("action_type", "varchar(32)", "NOT NULL", "操作类型"),
        ("before_snapshot", "text", "DEFAULT NULL", "操作前快照JSON"),
        ("after_snapshot", "text", "DEFAULT NULL", "操作后快照JSON"),
        ("trace_id", "varchar(64)", "DEFAULT NULL", "请求追踪ID"),
        ("action_time", "datetime", "NOT NULL DEFAULT CURRENT_TIMESTAMP", "操作时间"),
    ], [], [("idx_wf_audit_inst", "instance_id"), ("idx_wf_audit_time", "action_time")],
       [("fk_wf_audit_inst", "instance_id", "wf_instance", "id")], []),

    ("wf_instance_reconcile", "对账快照", [
        ("batch_no", "varchar(64)", "NOT NULL", "对账批次"),
        ("biz_instance_count", "int", "NOT NULL DEFAULT 0", "业务实例数"),
        ("engine_instance_count", "int", "NOT NULL DEFAULT 0", "引擎实例数"),
        ("biz_task_count", "int", "NOT NULL DEFAULT 0", "业务待办数"),
        ("engine_task_count", "int", "NOT NULL DEFAULT 0", "引擎待办数"),
        ("variable_match_count", "int", "NOT NULL DEFAULT 0", "变量一致数"),
        ("diff_detail", "text", "DEFAULT NULL", "差异明细JSON"),
        ("reconcile_result", "varchar(16)", "NOT NULL", "对账结果 PASS/FAIL"),
        ("reconcile_time", "datetime", "NOT NULL DEFAULT CURRENT_TIMESTAMP", "对账时间"),
    ], [("uk_wf_recon_batch", "batch_no")], [("idx_wf_recon_result", "reconcile_result")], [],
       [("ck_wf_recon_result", "reconcile_result IN ('PASS','FAIL')")]),

    ("wf_metric_snapshot", "指标快照", [
        ("stat_date", "date", "NOT NULL", "统计日期"),
        ("process_definition_id", "bigint", "NOT NULL", "流程定义ID"),
        ("start_count", "int", "NOT NULL DEFAULT 0", "发起数"),
        ("finish_count", "int", "NOT NULL DEFAULT 0", "完成数"),
        ("avg_duration_sec", "decimal(18,4)", "NOT NULL DEFAULT 0", "平均时长秒"),
        ("reject_rate", "decimal(5,2)", "NOT NULL DEFAULT 0", "驳回率(%)"),
        ("timeout_rate", "decimal(5,2)", "NOT NULL DEFAULT 0", "超时率(%)"),
        ("service_fail_rate", "decimal(5,2)", "NOT NULL DEFAULT 0", "服务调用失败率(%)"),
    ], [("uk_wf_metric_date_def", "stat_date,process_definition_id")], [],
       [("fk_wf_metric_def", "process_definition_id", "wf_process_definition", "id")], []),

    ("wf_error_retry", "异常重试队列", [
        ("ref_type", "varchar(32)", "NOT NULL", "关联类型 SERVICE/WEBHOOK/NOTIFY"),
        ("ref_id", "bigint", "NOT NULL", "关联ID"),
        ("connector_config_id", "bigint", "DEFAULT NULL", "连接器配置ID"),
        ("fail_reason", "varchar(512)", "DEFAULT NULL", "失败原因"),
        ("retry_count", "int", "NOT NULL DEFAULT 0", "已重试次数"),
        ("next_retry_time", "datetime", "DEFAULT NULL", "下次重试时间"),
        ("status", "varchar(20)", "NOT NULL DEFAULT 'PENDING'", "状态 PENDING/RETRYING/RESOLVED/DEAD"),
        ("idempotency_key", "varchar(96)", "NOT NULL", "幂等键"),
    ], [("uk_wf_err_idem", "idempotency_key")], [("idx_wf_err_status", "status,next_retry_time")],
       [("fk_wf_err_conf", "connector_config_id", "wf_connector_config", "id")],
       [("ck_wf_err_status", "status IN ('PENDING','RETRYING','RESOLVED','DEAD')")]),

    ("wf_instance_archive", "归档索引", [
        ("instance_id", "bigint", "NOT NULL", "实例ID"),
        ("archive_batch", "varchar(64)", "NOT NULL", "归档批次"),
        ("archive_time", "datetime", "NOT NULL DEFAULT CURRENT_TIMESTAMP", "归档时间"),
        ("object_key", "varchar(512)", "NOT NULL", "归档对象存储键"),
        ("record_checksum", "char(64)", "NOT NULL", "原始记录数校验值"),
    ], [("uk_wf_arch_inst", "instance_id")], [("idx_wf_arch_batch", "archive_batch")],
       [("fk_wf_arch_inst", "instance_id", "wf_instance", "id")], []),
]

assert len(TABLES) == 38, f"expected 38 tables, got {len(TABLES)}"

def quote_list(cols):
    return ", ".join("`" + c.strip() + "`" for c in cols.split(","))

def topo_tables():
    """按物理外键依赖排序：被引用的表先建；自引用跳过。"""
    by_name = {t[0]: t for t in TABLES}
    done, ordered = set(), []
    def visit(name):
        if name in done:
            return
        t = by_name[name]
        for _, _, ref, _ in t[5]:
            if ref != name and ref in by_name:
                visit(ref)
        done.add(name)
        ordered.append(t)
    for t in TABLES:
        visit(t[0])
    assert len(ordered) == len(TABLES)
    return ordered

def gen_ddl():
    lines = [
        "-- 织流 FlowOrchestrator 核心业务模型 V1_0：38 张 wf_ 表（MySQL 8 / utf8mb4 / InnoDB）",
        "-- 生成脚本：scripts/gen_schema.py ｜ 非破坏递增迁移，仅 CREATE TABLE IF NOT EXISTS",
        "SET NAMES utf8mb4;",
        "",
    ]
    for name, comment, cols, uniques, indexes, fks, checks in topo_tables():
        defs = ["  `id` BIGINT NOT NULL COMMENT '雪花ID主键'"]
        for c, t, con, cm in cols:
            defs.append(f"  `{c}` {t} {con} COMMENT '{cm}'")
        for c, t, con, cm in AUDIT:
            defs.append(f"  `{c}` {t} {con} COMMENT '{cm}'")
        defs.append("  PRIMARY KEY (`id`)")
        for un, ucols in uniques:
            defs.append(f"  UNIQUE KEY `{un}` ({quote_list(ucols)})")
        for ix, icols in indexes:
            defs.append(f"  KEY `{ix}` ({quote_list(icols)})")
        for fk, fcols, ref, rcols in fks:
            defs.append(f"  CONSTRAINT `{fk}` FOREIGN KEY ({quote_list(fcols)}) REFERENCES `{ref}` ({quote_list(rcols)})")
        for ck, expr in checks:
            defs.append(f"  CONSTRAINT `{ck}` CHECK ({expr})")
        lines.append(f"CREATE TABLE IF NOT EXISTS `{name}` (\n" + ",\n".join(defs) + f"\n) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='{comment}';\n")
    return "\n".join(lines)

# 种子数据：按外键依赖顺序，id 手工固定，中文真实业务场景
SEEDS = [
    # wf_process_category
    ("wf_process_category", [
        (1001, None, "OPS", "企业运营", 10, 0),
        (1002, 1001, "PROCURE", "采购管理", 20, 1),
        (1003, 1001, "FINANCE", "财务审批", 30, 1),
        (1004, 1001, "HR", "人事行政", 40, 1),
    ], ["id", "parent_id", "category_code", "category_name", "sort_no", "is_leaf"]),
    # wf_form_template
    ("wf_form_template", [
        (2001, "FORM_CONTRACT", "采购合同发起单", "START", '[{"row":1,"fields":["contract_name","contract_amount","supplier_name","dept_code"]}]', 1),
        (2002, "FORM_EXPENSE", "费用报销单", "START", '[{"row":1,"fields":["expense_type","expense_amount","reason"]}]', 1),
        (2003, "FORM_APPROVE", "通用审批意见单", "APPROVE", '[{"row":1,"fields":["comment","attachment"]}]', 1),
    ], ["id", "form_code", "form_name", "form_type", "layout_json", "enabled"]),
    # wf_process_definition
    ("wf_process_definition", [
        (3001, "PROC_CONTRACT", "采购合同审批", 1002, "Document", "U1001", 2001, 4001, 1, "采购合同逐级审批并联动 ERP 预算校验"),
        (3002, "PROC_EXPENSE", "费用报销审批", 1003, "Money", "U1002", 2002, 4002, 1, "员工费用报销分级审批"),
        (3003, "PROC_LEAVE", "员工请假审批", 1004, "Calendar", "U1003", 2002, 4001, 1, "3 天以上请假走部门与人事双审"),
    ], ["id", "process_code", "process_name", "category_id", "icon", "owner_id", "form_template_id", "sla_policy_id", "enabled", "description"]),
    # wf_process_version
    ("wf_process_version", [
        (3101, 3001, 1, "<definitions xmlns='http://www.omg.org/spec/BPMN/20100524/MODEL' id='proc_contract_v1' targetNamespace='http://flow-orchestrator.com/bpmn'><process id='proc_contract' name='采购合同审批' isExecutable='true'><startEvent id='start'/><sequenceFlow id='f1' sourceRef='start' targetRef='deptApprove'/><userTask id='deptApprove' name='部门经理审批'/><sequenceFlow id='f2' sourceRef='deptApprove' targetRef='erpBudgetCheck'/><serviceTask id='erpBudgetCheck' name='ERP预算校验'/><sequenceFlow id='f3' sourceRef='erpBudgetCheck' targetRef='financeApprove'/><userTask id='financeApprove' name='财务总监审批'/><sequenceFlow id='f4' sourceRef='financeApprove' targetRef='end'/><endEvent id='end'/></process></definitions>", "sha256-contract-v1-001", None, None, "proc_contract", "PUBLISHED", "首版发布：部门经理→ERP预算校验→财务总监", "U1001", "2026-12-20 09:30:00"),
        (3102, 3002, 1, "<definitions xmlns='http://www.omg.org/spec/BPMN/20100524/MODEL' id='proc_expense_v1' targetNamespace='http://flow-orchestrator.com/bpmn'><process id='proc_expense' name='费用报销审批' isExecutable='true'><startEvent id='start'/><sequenceFlow id='f1' sourceRef='start' targetRef='deptApprove'/><userTask id='deptApprove' name='部门经理审批'/><sequenceFlow id='f2' sourceRef='deptApprove' targetRef='financeApprove'/><userTask id='financeApprove' name='财务复核'/><sequenceFlow id='f3' sourceRef='financeApprove' targetRef='end'/><endEvent id='end'/></process></definitions>", "sha256-expense-v1-001", None, None, "proc_expense", "PUBLISHED", "首版发布：部门经理→财务复核", "U1002", "2026-12-21 10:00:00"),
        (3103, 3001, 2, "<definitions xmlns='http://www.omg.org/spec/BPMN/20100524/MODEL' id='proc_contract_v2' targetNamespace='http://flow-orchestrator.com/bpmn'><process id='proc_contract' name='采购合同审批V2' isExecutable='true'><startEvent id='start'/><sequenceFlow id='f1' sourceRef='start' targetRef='deptApprove'/><userTask id='deptApprove' name='部门经理审批'/><sequenceFlow id='f2' sourceRef='deptApprove' targetRef='erpBudgetCheck'/><serviceTask id='erpBudgetCheck' name='ERP预算校验'/><sequenceFlow id='f3' sourceRef='erpBudgetCheck' targetRef='legalApprove'/><userTask id='legalApprove' name='法务复核'/><sequenceFlow id='f4' sourceRef='legalApprove' targetRef='financeApprove'/><userTask id='financeApprove' name='财务总监审批'/><sequenceFlow id='f5' sourceRef='financeApprove' targetRef='end'/><endEvent id='end'/></process></definitions>", "sha256-contract-v2-002", None, None, "proc_contract", "DRAFT", "拟增加法务复核节点（待发布）", None, None),
    ], ["id", "process_definition_id", "version_no", "bpmn_xml", "bpmn_sha256", "activiti_deployment_id", "activiti_process_def_id", "process_def_key", "publish_status", "change_note", "published_by", "published_time"]),
    # wf_node_config
    ("wf_node_config", [
        (3201, 3101, "start", "发起", "START_EVENT", "INITIATOR", None, 100.00, None, "APPROVE,WITHDRAW,COMMENT", None, None, None, 0, 0),
        (3202, 3101, "deptApprove", "部门经理审批", "USER_TASK", "GROUP", "ROLE_DEPT_MANAGER", 100.00, 120, "APPROVE,REJECT,TRANSFER,ADD_SIGN,COMMENT", "start", 5001, '{"contract_amount":"R"}', 1, 1),
        (3203, 3101, "erpBudgetCheck", "ERP预算校验", "SERVICE_TASK", "EXPRESSION", "ERP_HTTP_BUDGET", 100.00, 30, "COMMENT", None, None, None, 0, 0),
        (3204, 3101, "financeApprove", "财务总监审批", "USER_TASK", "GROUP", "ROLE_FINANCE_DIRECTOR", 100.00, 240, "APPROVE,REJECT,TRANSFER,ADD_SIGN,COMMENT", "deptApprove", 5002, '{"contract_amount":"R"}', 1, 1),
        (3205, 3102, "deptApprove", "部门经理审批", "USER_TASK", "GROUP", "ROLE_DEPT_MANAGER", 100.00, 120, "APPROVE,REJECT,TRANSFER,COMMENT", "start", 5001, None, 1, 1),
        (3206, 3102, "financeApprove", "财务复核", "USER_TASK", "GROUP", "ROLE_FINANCE", 100.00, 180, "APPROVE,REJECT,COMMENT", "deptApprove", 5002, None, 0, 0),
    ], ["id", "process_version_id", "bpmn_node_id", "node_name", "node_type", "assignee_strategy", "candidate_expr", "sign_ratio", "timeout_minutes", "allowed_actions", "reject_target_node", "notify_template_id", "field_permissions", "allow_add_sign", "allow_transfer"]),
    # wf_form_field
    ("wf_form_field", [
        (3301, 2001, "contract_name", "合同名称", "STRING", 1, None, '{"maxLength":128}', None, 10),
        (3302, 2001, "contract_amount", "合同金额", "DECIMAL", 1, None, '{"min":0.01,"precision":2}', None, 20),
        (3303, 2001, "supplier_name", "供应商名称", "STRING", 1, None, '{"maxLength":128}', None, 30),
        (3304, 2001, "dept_code", "申请部门", "SELECT", 1, None, None, "dept", 40),
        (3305, 2001, "remark", "备注说明", "TEXTAREA", 0, None, '{"maxLength":500}', None, 50),
        (3306, 2002, "expense_type", "费用类型", "SELECT", 1, None, None, "expense_type", 10),
        (3307, 2002, "expense_amount", "报销金额", "DECIMAL", 1, None, '{"min":0.01}', None, 20),
        (3308, 2002, "reason", "报销事由", "TEXTAREA", 1, None, '{"maxLength":500}', None, 30),
    ], ["id", "form_template_id", "field_code", "field_name", "field_type", "required", "default_value", "validate_rules", "dict_code", "sort_no"]),
    # wf_form_binding
    ("wf_form_binding", [
        (3401, 3101, 2001, "START", '{"contract_name":"contractName","contract_amount":"contractAmount"}'),
        (3402, 3101, 2003, "APPROVE", None),
        (3403, 3102, 2002, "START", '{"expense_amount":"expenseAmount"}'),
    ], ["id", "process_version_id", "form_template_id", "bind_stage", "field_mapping_json"]),
    # wf_process_resource
    ("wf_process_resource", [
        (3501, 3101, "IMAGE", "proc_contract.svg", "flow/orchestrator/proc_contract_v1.svg", "sha256-res-001"),
        (3502, 3102, "IMAGE", "proc_expense.svg", "flow/orchestrator/proc_expense_v1.svg", "sha256-res-002"),
    ], ["id", "process_version_id", "resource_type", "resource_name", "object_key", "file_digest"]),
    # wf_actor
    ("wf_actor", [
        (3601, "U1001", "林致远", "USER", "DEFAULT", 1),
        (3602, "U1002", "周明慧", "USER", "DEFAULT", 1),
        (3603, "U1003", "陈嘉禾", "USER", "DEFAULT", 1),
        (3604, "U1004", "王思齐", "USER", "DEFAULT", 1),
        (3605, "U1005", "赵清岚", "USER", "DEFAULT", 1),
    ], ["id", "user_id", "actor_name", "actor_type", "default_tenant", "status"]),
    # wf_actor_group
    ("wf_actor_group", [
        (3701, "ROLE_DEPT_MANAGER", "部门经理", "ROLE", "ERP", "R_DEPT_MGR"),
        (3702, "ROLE_FINANCE_DIRECTOR", "财务总监", "ROLE", "ERP", "R_FIN_DIR"),
        (3703, "ROLE_FINANCE", "财务专员", "ROLE", "ERP", "R_FIN_STAFF"),
        (3704, "ORG_PURCHASE", "采购部", "ORG", "ERP", "O_1002"),
    ], ["id", "group_code", "group_name", "group_type", "source_system", "external_id"]),
    # wf_process_grant
    ("wf_process_grant", [
        (3801, 3001, "GROUP", "ORG_PURCHASE", "START", "2026-01-01 00:00:00", None),
        (3802, 3001, "USER", "U1001", "MANAGE", "2026-01-01 00:00:00", None),
        (3803, 3002, "ALL", "ALL", "START", "2026-01-01 00:00:00", None),
    ], ["id", "process_definition_id", "grant_type", "grant_target_id", "permission_type", "effective_from", "effective_to"]),
    # wf_delegation
    ("wf_delegation", [
        (3901, "U1002", "U1005", 3001, "2026-12-20 00:00:00", "2026-12-31 23:59:59", "ACTIVE", "财务总监外出授权代理"),
    ], ["id", "delegator_id", "delegate_id", "process_definition_id", "start_time", "end_time", "status", "reason"]),
    # wf_approval_matrix
    ("wf_approval_matrix", [
        (40001, 3001, "PURCHASE", "contract_amount", "GTE", 500000.0000, "financeApprove", "ROLE_FINANCE_DIRECTOR", 10, 1),
        (40002, 3001, "PURCHASE", "contract_amount", "LT", 500000.0000, "financeApprove", "ROLE_FINANCE", 20, 1),
        (40003, 3002, "EXPENSE", "expense_amount", "GTE", 10000.0000, "financeApprove", "ROLE_FINANCE_DIRECTOR", 10, 1),
        (40004, 3002, "EXPENSE", "expense_amount", "LT", 10000.0000, "financeApprove", "ROLE_FINANCE", 20, 1),
    ], ["id", "process_definition_id", "biz_domain", "condition_field", "operator", "threshold", "target_node_key", "approval_group_id", "priority", "enabled"]),
    # wf_routing_rule
    ("wf_routing_rule", [
        (4101, 3101, "deptApprove", "采购部默认部门经理", "TRUE", "GROUP", "ROLE_DEPT_MANAGER", "ADMIN", 10, 1),
        (4102, 3101, "financeApprove", "大额合同财务总监", "contract_amount >= 500000", "GROUP", "ROLE_FINANCE_DIRECTOR", "ADMIN", 10, 1),
    ], ["id", "process_version_id", "bpmn_node_id", "rule_name", "expression", "candidate_source_type", "candidate_group_id", "fallback_strategy", "priority", "enabled"]),
    # wf_condition_rule
    ("wf_condition_rule", [
        (4201, 3101, "gatewayAmount", "branch_large", "contract_amount >= 500000", "大额合同走财务总监", 10),
        (4202, 3101, "gatewayAmount", "branch_small", "contract_amount < 500000", "小额合同走财务专员", 20),
    ], ["id", "process_version_id", "bpmn_node_id", "branch_id", "condition_expr", "description", "priority"]),
    # wf_connector
    ("wf_connector", [
        (4301, "HTTP", "HTTP 服务连接器", "HTTP", "BEARER", 5000, 1),
        (4302, "WEBHOOK", "外部回调连接器", "WEBHOOK", "HMAC", 8000, 1),
        (4303, "MESSAGE", "消息事件连接器", "MESSAGE", "NONE", 3000, 1),
    ], ["id", "connector_code", "connector_name", "connector_type", "auth_type", "timeout_ms", "enabled"]),
    # wf_connector_config
    ("wf_connector_config", [
        (4401, 4301, "ERP_HTTP_BUDGET", "ERP预算校验接口", "http://127.0.0.1:8146/api/wf/mock/budget-check", '{"amount":"${contract_amount}","dept":"${dept_code}"}', '{"budgetOk":"$.data.budgetOk"}', 3, 10, "HEADER", 1),
        (4402, 4301, "ERP_HTTP_VENDOR", "ERP供应商资质校验", "http://127.0.0.1:8146/api/wf/mock/vendor-verify", '{"supplier":"${supplier_name}"}', '{"verified":"$.data.verified"}', 2, 15, "HEADER", 1),
    ], ["id", "connector_id", "config_code", "config_name", "target_url", "request_template", "response_mapping", "retry_count", "retry_interval_sec", "idempotency_policy", "enabled"]),
    # wf_notification_template
    ("wf_notification_template", [
        (5001, "NTPL_TASK_ARRIVE", "待办到达通知", "INBOX", "【织流】您有新的审批待办：${title}", "流程「${processName}」已流转至「${nodeName}」，请及时处理。", "TASK_ARRIVE", 1),
        (5002, "NTPL_OVERDUE", "审批超时提醒", "INBOX", "【织流】审批超时提醒：${title}", "任务「${nodeName}」已超过 SLA 时限，请尽快处理或转办。", "OVERDUE", 1),
        (5003, "NTPL_FINISHED", "流程结束通知", "EMAIL", "【织流】流程已办结：${title}", "您发起的「${processName}」已审批完成，结果：${result}。", "FINISHED", 1),
    ], ["id", "template_code", "template_name", "channel", "title_template", "content_template", "trigger_event", "enabled"]),
    # wf_sla_policy（注意定义表逻辑引用 4001/4002，无物理 FK 避免循环）
    ("wf_sla_policy", [
        (4001, "SLA_CONTRACT", "采购合同全流程SLA", 3001, None, 60, 240, "ESCALATE", "ROLE_DEPT_MANAGER", 1),
        (4002, "SLA_EXPENSE", "费用报销全流程SLA", 3002, None, 30, 120, "REMIND", "ROLE_FINANCE", 1),
        (4003, "SLA_DEPT_APPROVE", "部门经理审批SLA", 3001, "deptApprove", 30, 120, "AUTO_TRANSFER", "ROLE_DEPT_MANAGER", 1),
    ], ["id", "policy_code", "policy_name", "process_definition_id", "node_key", "warn_minutes", "timeout_minutes", "timeout_action", "escalate_source", "enabled"]),
    # wf_instance
    ("wf_instance", [
        (6001, 3001, 3101, "ACT_SEED_6001", "CONTRACT:PO-2026-0012", "CONTRACT", "PO-2026-0012", "U1003", "2026年度服务器采购合同（86万元）", "RUNNING", "deptApprove", "2026-12-26 18:00:00", None, "IDEM-START-PO-2026-0012"),
        (6002, 3002, 3102, "ACT_SEED_6002", "EXPENSE:EX-2026-0088", "EXPENSE", "EX-2026-0088", "U1004", "华东区客户拜访差旅报销（3,280元）", "COMPLETED", "end", "2026-12-24 12:00:00", "2026-12-23 16:40:00", "IDEM-START-EX-2026-0088"),
        (6003, 3001, 3101, "ACT_SEED_6003", "CONTRACT:PO-2026-0015", "CONTRACT", "PO-2026-0015", "U1004", "办公耗材年度框架协议（12万元）", "RUNNING", "financeApprove", "2026-12-27 10:00:00", None, "IDEM-START-PO-2026-0015"),
    ], ["id", "process_definition_id", "process_version_id", "activiti_instance_id", "business_key", "biz_type", "biz_id", "starter_id", "title", "status", "current_node_key", "sla_deadline", "end_time", "idempotency_key"]),
    # wf_instance_variable
    ("wf_instance_variable", [
        (6101, 6001, "contract_name", "STRING", "2026年度服务器采购合同", None, None, "START", 1),
        (6102, 6001, "contract_amount", "NUMBER", "860000.00", 860000.000000, None, "START", 1),
        (6103, 6001, "supplier_name", "STRING", "远达智能科技有限公司", None, None, "START", 1),
        (6104, 6001, "dept_code", "STRING", "D_INFO", None, None, "START", 1),
        (6105, 6002, "expense_amount", "NUMBER", "3280.00", 3280.000000, None, "START", 1),
        (6106, 6002, "expense_type", "STRING", "TRAVEL", None, None, "START", 1),
        (6107, 6003, "contract_amount", "NUMBER", "120000.00", 120000.000000, None, "START", 1),
    ], ["id", "instance_id", "var_key", "var_type", "value_text", "value_num", "value_time", "source", "version_seq"]),
    # wf_task
    ("wf_task", [
        (6201, 6001, "ACT_TASK_SEED_6201", "deptApprove", "部门经理审批", "采购合同审批-部门经理审批", "PENDING", "U1001", "2026-12-24 09:10:00", None, "2026-12-26 09:10:00", "IDEM-TASK-6201"),
        (6202, 6002, "ACT_TASK_SEED_6202", "deptApprove", "部门经理审批", "费用报销审批-部门经理审批", "COMPLETED", "U1001", "2026-12-23 10:00:00", "2026-12-23 11:20:00", "2026-12-24 10:00:00", "IDEM-TASK-6202"),
        (6203, 6003, "ACT_TASK_SEED_6203", "financeApprove", "财务总监审批", "办公耗材框架协议-财务总监审批", "PENDING", "U1002", "2026-12-24 11:30:00", None, "2026-12-26 11:30:00", "IDEM-TASK-6203"),
    ], ["id", "instance_id", "activiti_task_id", "node_key", "node_name", "task_title", "task_status", "assignee_id", "arrive_time", "finish_time", "sla_deadline", "idempotency_key"]),
    # wf_task_candidate
    ("wf_task_candidate", [
        (6301, 6201, "GROUP", "ROLE_DEPT_MANAGER", "ANY"),
        (6302, 6202, "GROUP", "ROLE_DEPT_MANAGER", "ANY"),
        (6303, 6203, "GROUP", "ROLE_FINANCE", "ANY"),
    ], ["id", "task_id", "candidate_type", "candidate_id", "assign_mode"]),
    # wf_task_comment
    ("wf_task_comment", [
        (6401, 6202, 6002, "U1001", "APPROVE", "差旅行程与发票一致，同意报销。", None),
        (6402, 6203, 6003, "U1005", "COMMENT", "框架协议价格已复核，待预算接口回写。", None),
    ], ["id", "task_id", "instance_id", "operator_id", "action", "comment_content", "attachment_ids"]),
    # wf_task_attachment
    ("wf_task_attachment", [
        (6501, 6202, 6002, "差旅发票汇总.pdf", "flow/orchestrator/attach/EX-2026-0088/invoice.pdf", 284512, "U1004"),
    ], ["id", "task_id", "instance_id", "file_name", "object_key", "file_size", "uploader_id"]),
    # wf_task_transfer
    ("wf_task_transfer", [], ["id", "instance_id", "from_task_id", "to_task_id", "op_type", "from_user_id", "to_user_id", "reason"]),
    # wf_instance_relation
    ("wf_instance_relation", [], ["id", "parent_instance_id", "child_instance_id", "relation_type", "relation_key"]),
    # wf_draft
    ("wf_draft", [
        (6701, 3001, "U1003", "2026年机房扩容合同（草稿）", '{"contract_name":"2026年机房扩容合同","contract_amount":420000,"supplier_name":"远达智能科技有限公司"}', "CONTRACT", None),
    ], ["id", "process_definition_id", "starter_id", "title", "form_data_json", "biz_type", "biz_id"]),
    # wf_service_execution
    ("wf_service_execution", [
        (6801, 6003, "ACT_EXEC_6003", "erpBudgetCheck", 4401, "sha256-req-6801", "sha256-resp-6801", '{"amount":120000,"dept":"D_ADMIN"}', '{"budgetOk":true,"available":950000}', "SUCCESS", 0, 186, None, "IDEM-SVC-6003-erpBudgetCheck-v1"),
        (6802, 6001, "ACT_EXEC_6001", "erpBudgetCheck", 4401, "sha256-req-6802", None, '{"amount":860000,"dept":"D_INFO"}', None, "PENDING", 0, None, None, "IDEM-SVC-6001-erpBudgetCheck-v1"),
    ], ["id", "instance_id", "activiti_execution_id", "bpmn_node_id", "connector_config_id", "request_digest", "response_digest", "request_payload", "response_payload", "exec_status", "retry_count", "duration_ms", "error_msg", "idempotency_key"]),
    # wf_webhook_subscription
    ("wf_webhook_subscription", [
        (6901, 6001, "erpBudgetCheck", "TK-HOOK-6001-ERP", "http://127.0.0.1:8140/api/flow/callback", "SUCCESS", "2026-12-31 23:59:59", 0),
    ], ["id", "instance_id", "node_key", "subscribe_token", "callback_url", "expected_status", "expire_time", "callback_count"]),
    # wf_message_event
    ("wf_message_event", [
        (7001, 6003, "msgBudgetChecked", "PO-2026-0015", '{"budgetOk":true}', "CONSUMED", "2026-12-24 11:29:30", "IDEM-MSG-PO-2026-0015-BUDGET"),
    ], ["id", "instance_id", "message_name", "biz_key", "payload_json", "consume_status", "consume_time", "idempotency_key"]),
    # wf_notification_log
    ("wf_notification_log", [
        (7101, 6001, 6201, "U1001", 5001, "INBOX", "SUCCESS", None, "2026-12-24 09:10:02", "IDEM-NOTIFY-6201-TASK_ARRIVE"),
        (7102, 6003, 6203, "U1002", 5002, "INBOX", "SUCCESS", None, "2026-12-24 12:00:05", "IDEM-NOTIFY-6203-OVERDUE"),
    ], ["id", "instance_id", "task_id", "receiver_id", "template_id", "channel", "send_status", "fail_reason", "send_time", "idempotency_key"]),
    # wf_sla_breach
    ("wf_sla_breach", [
        (7201, 6003, 6203, 4001, 15, "REMIND", "U1002", "2026-12-24 12:00:00"),
    ], ["id", "instance_id", "task_id", "policy_id", "overdue_minutes", "handle_action", "escalate_user_id", "detected_time"]),
    # wf_process_audit
    ("wf_process_audit", [
        (7301, 6001, None, "U1003", "START_INSTANCE", None, '{"status":"RUNNING","node":"deptApprove"}', "TRACE-20261224-001", "2026-12-24 09:10:00"),
        (7302, 6002, 6202, "U1001", "APPROVE", '{"taskStatus":"PENDING"}', '{"taskStatus":"COMPLETED","action":"APPROVE"}', "TRACE-20261223-002", "2026-12-23 11:20:00"),
        (7303, 6003, None, "U1004", "START_INSTANCE", None, '{"status":"RUNNING","node":"financeApprove"}', "TRACE-20261224-003", "2026-12-24 11:30:00"),
    ], ["id", "instance_id", "task_id", "operator_id", "action_type", "before_snapshot", "after_snapshot", "trace_id", "action_time"]),
    # wf_instance_reconcile
    ("wf_instance_reconcile", [
        (7401, "BATCH-20261224-001", 3, 3, 2, 2, 7, "{}", "PASS", "2026-12-24 13:00:00"),
    ], ["id", "batch_no", "biz_instance_count", "engine_instance_count", "biz_task_count", "engine_task_count", "variable_match_count", "diff_detail", "reconcile_result", "reconcile_time"]),
    # wf_metric_snapshot
    ("wf_metric_snapshot", [
        (7501, "2026-12-24", 3001, 12, 8, 3240.5000, 8.33, 16.67, 0.00),
        (7502, "2026-12-24", 3002, 35, 31, 1260.0000, 5.71, 2.86, 0.00),
        (7503, "2026-12-24", 3003, 6, 5, 980.0000, 0.00, 0.00, 0.00),
    ], ["id", "stat_date", "process_definition_id", "start_count", "finish_count", "avg_duration_sec", "reject_rate", "timeout_rate", "service_fail_rate"]),
    # wf_error_retry
    ("wf_error_retry", [], ["id", "ref_type", "ref_id", "connector_config_id", "fail_reason", "retry_count", "next_retry_time", "status", "idempotency_key"]),
    # wf_instance_archive
    ("wf_instance_archive", [], ["id", "instance_id", "archive_batch", "archive_time", "object_key", "record_checksum"]),
]

def sql_literal(v):
    if v is None:
        return "NULL"
    if isinstance(v, (int, float)):
        return str(v)
    return "'" + str(v).replace("\\", "\\\\").replace("'", "''") + "'"

def gen_seed():
    lines = [
        "-- 织流 FlowOrchestrator 中文初始种子数据 V1_1（按外键依赖序）",
        "-- 场景：采购合同审批 / 费用报销审批；所有外键自洽",
        "SET NAMES utf8mb4;",
        "SET FOREIGN_KEY_CHECKS = 0;",
        "",
    ]
    for table, rows, cols in SEEDS:
        if not rows:
            continue
        all_cols = cols + ["create_by", "create_time", "update_by", "update_time"]
        col_sql = ", ".join("`" + c + "`" for c in all_cols)
        lines.append(f"-- {table} ({len(rows)} 行)")
        for r in rows:
            vals = [sql_literal(x) for x in r] + ["'U1001'", "'2026-12-24 09:00:00'", "'U1001'", "'2026-12-24 09:00:00'"]
            lines.append(f"INSERT INTO `{table}` ({col_sql}) VALUES ({', '.join(vals)});")
        lines.append("")
    lines.append("SET FOREIGN_KEY_CHECKS = 1;")
    return "\n".join(lines) + "\n"

if __name__ == "__main__":
    (ROOT / "V1_0__wf_core.sql").write_text(gen_ddl(), encoding="utf-8")
    (ROOT / "V1_1__wf_seed.sql").write_text(gen_seed(), encoding="utf-8")
    seed_rows = sum(len(r) for _, r, _ in SEEDS)
    print(f"DDL 表数: {len(TABLES)}, 种子总行数: {seed_rows}")
    for name, _, _, _, _, fks, checks in TABLES:
        print(f"  {name:<30} FK={len(fks)} CHECK={len(checks)}")
