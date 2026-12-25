package com.flow_orchestrator.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flow_orchestrator.common.BizException;
import com.flow_orchestrator.common.PageQuery;
import com.flow_orchestrator.config.FlowBootstrap;
import com.flow_orchestrator.dto.CreateDefinitionDTO;
import com.flow_orchestrator.dto.SaveVersionDTO;
import com.flow_orchestrator.entity.*;
import com.flow_orchestrator.mapper.*;
import lombok.RequiredArgsConstructor;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.Deployment;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class DefinitionService {

    private final WfProcessCategoryMapper categoryMapper;
    private final WfProcessDefinitionMapper definitionMapper;
    private final WfProcessVersionMapper versionMapper;
    private final WfNodeConfigMapper nodeConfigMapper;
    private final WfFormTemplateMapper formTemplateMapper;
    private final WfFormFieldMapper formFieldMapper;
    private final WfFormBindingMapper formBindingMapper;
    private final RepositoryService repositoryService;

    public List<WfProcessCategory> categoryTree() {
        return categoryMapper.selectList(new LambdaQueryWrapper<WfProcessCategory>().orderByAsc(WfProcessCategory::getSortNo));
    }

    public Page<WfProcessDefinition> pageDefinitions(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer enabled) {
        LambdaQueryWrapper<WfProcessDefinition> q = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            q.and(w -> w.like(WfProcessDefinition::getProcessName, keyword).or().like(WfProcessDefinition::getProcessCode, keyword));
        }
        if (categoryId != null) q.eq(WfProcessDefinition::getCategoryId, categoryId);
        if (enabled != null) q.eq(WfProcessDefinition::getEnabled, enabled);
        q.orderByDesc(WfProcessDefinition::getCreateTime);
        return definitionMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)), q);
    }

    @Transactional(rollbackFor = Exception.class)
    public WfProcessDefinition createDefinition(CreateDefinitionDTO dto) {
        long exists = definitionMapper.selectCount(new LambdaQueryWrapper<WfProcessDefinition>()
                .eq(WfProcessDefinition::getProcessCode, dto.getProcessCode()));
        if (exists > 0) throw new BizException("流程编码已存在：" + dto.getProcessCode());
        WfProcessDefinition def = new WfProcessDefinition()
                .setProcessCode(dto.getProcessCode()).setProcessName(dto.getProcessName())
                .setCategoryId(dto.getCategoryId()).setIcon(dto.getIcon())
                .setOwnerId(dto.getOwnerId() == null ? "U1001" : dto.getOwnerId())
                .setFormTemplateId(dto.getFormTemplateId()).setEnabled(1).setDescription(dto.getDescription());
        definitionMapper.insert(def);
        return def;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDefinition(Long id, CreateDefinitionDTO dto) {
        WfProcessDefinition def = definitionMapper.selectById(id);
        if (def == null) throw new BizException(404, "流程定义不存在");
        def.setProcessName(dto.getProcessName()).setCategoryId(dto.getCategoryId())
                .setIcon(dto.getIcon()).setOwnerId(dto.getOwnerId())
                .setFormTemplateId(dto.getFormTemplateId()).setDescription(dto.getDescription());
        if (dto.getEnabled() != null) def.setEnabled(dto.getEnabled());
        definitionMapper.updateById(def);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteDefinition(Long id) {
        WfProcessDefinition def = definitionMapper.selectById(id);
        if (def == null) throw new BizException(404, "流程定义不存在");
        long inst = versionMapper.selectCount(new LambdaQueryWrapper<WfProcessVersion>().eq(WfProcessVersion::getProcessDefinitionId, id));
        if (inst > 0) throw new BizException("该流程已有版本记录，仅允许停用，不允许删除");
        definitionMapper.deleteById(id);
    }

    public List<WfProcessVersion> versions(Long definitionId) {
        return versionMapper.selectList(new LambdaQueryWrapper<WfProcessVersion>()
                .eq(WfProcessVersion::getProcessDefinitionId, definitionId)
                .orderByDesc(WfProcessVersion::getVersionNo));
    }

    @Transactional(rollbackFor = Exception.class)
    public WfProcessVersion saveVersion(SaveVersionDTO dto) {
        WfProcessDefinition def = definitionMapper.selectById(dto.getProcessDefinitionId());
        if (def == null) throw new BizException(404, "流程定义不存在");
        Integer max = versionMapper.selectList(new LambdaQueryWrapper<WfProcessVersion>()
                        .eq(WfProcessVersion::getProcessDefinitionId, dto.getProcessDefinitionId())
                        .orderByDesc(WfProcessVersion::getVersionNo))
                .stream().map(WfProcessVersion::getVersionNo).filter(Objects::nonNull).findFirst().orElse(0);
        String xml = dto.getBpmnXml() == null ? "" : dto.getBpmnXml();
        WfProcessVersion v = new WfProcessVersion()
                .setProcessDefinitionId(def.getId()).setVersionNo(max + 1)
                .setBpmnXml(xml).setBpmnSha256(sha256(xml))
                .setProcessDefKey(def.getProcessCode().toLowerCase(Locale.ROOT))
                .setPublishStatus("DRAFT").setChangeNote(dto.getChangeNote());
        versionMapper.insert(v);
        if (dto.getNodes() != null && !dto.getNodes().isEmpty()) {
            saveNodes(v.getId(), dto.getNodes());
        }
        return v;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveNodes(Long versionId, List<Map<String, Object>> nodes) {
        nodeConfigMapper.delete(new LambdaQueryWrapper<WfNodeConfig>().eq(WfNodeConfig::getProcessVersionId, versionId));
        for (Map<String, Object> m : nodes) {
            Object nid = m.get("bpmnNodeId");
            if (nid == null) nid = m.get("id");
            if (nid == null) continue;
            WfNodeConfig cfg = new WfNodeConfig()
                    .setProcessVersionId(versionId).setBpmnNodeId(String.valueOf(nid))
                    .setNodeName(str(m, "nodeName", String.valueOf(nid)))
                    .setNodeType(str(m, "nodeType", "USER_TASK"))
                    .setAssigneeStrategy(str(m, "assigneeStrategy", "GROUP"))
                    .setCandidateExpr(str(m, "candidateExpr", null))
                    .setSignRatio(m.get("signRatio") == null ? null : new java.math.BigDecimal(String.valueOf(m.get("signRatio"))))
                    .setTimeoutMinutes(m.get("timeoutMinutes") == null ? null : Integer.valueOf(String.valueOf(m.get("timeoutMinutes"))))
                    .setAllowedActions(str(m, "allowedActions", "APPROVE,REJECT,TRANSFER,ADD_SIGN,COMMENT"))
                    .setRejectTargetNode(str(m, "rejectTargetNode", null))
                    .setAllowAddSign(1).setAllowTransfer(1);
            nodeConfigMapper.insert(cfg);
        }
    }

    public List<WfNodeConfig> nodeConfigs(Long versionId) {
        return nodeConfigMapper.selectList(new LambdaQueryWrapper<WfNodeConfig>().eq(WfNodeConfig::getProcessVersionId, versionId));
    }

    /** 发布前 7 项校验；返回逐项结果，任一项不通过即禁止发布。 */
    public Map<String, Object> validate(String xml, List<Map<String, Object>> nodes) {
        List<Map<String, Object>> items = new ArrayList<>();
        String safeXml = xml == null ? "" : xml;
        items.add(item("BPMN XML 语法非空", safeXml.contains("<definitions") && safeXml.contains("</definitions>"), "XML 根元素合法"));
        items.add(item("流程定义存在", safeXml.contains("<process"), "包含 process 元素"));
        items.add(item("存在开始事件", safeXml.contains("<startEvent"), "包含 startEvent"));
        items.add(item("存在结束事件", safeXml.contains("<endEvent"), "包含 endEvent"));
        Set<String> nodeIds = new HashSet<>();
        if (nodes != null) for (Map<String, Object> m : nodes) {
            Object id = m.containsKey("bpmnNodeId") ? m.get("bpmnNodeId") : m.get("id");
            if (id != null) nodeIds.add(String.valueOf(id));
        }
        Matcher um = Pattern.compile("<userTask\\s+id=\"([^\"]+)\"").matcher(safeXml);
        List<String> missing = new ArrayList<>();
        while (um.find()) if (!nodeIds.contains(um.group(1))) missing.add(um.group(1));
        items.add(item("所有用户任务均有节点配置", missing.isEmpty(), missing.isEmpty() ? "已覆盖" : "缺失配置：" + String.join(",", missing)));
        boolean condOk = !safeXml.contains("<exclusiveGateway") || safeXml.contains("conditionExpression") || safeXml.contains("<sequenceCondition");
        items.add(item("网关分支条件完整", condOk, condOk ? "条件齐全" : "条件网关缺少分支表达式"));
        boolean decimalOk = formFieldMapper.selectList(new LambdaQueryWrapper<WfFormField>()
                        .eq(WfFormField::getFieldType, "DECIMAL"))
                .stream().allMatch(f -> f.getValidateRules() == null || !f.getValidateRules().contains("precision\":4"));
        items.add(item("金额字段精度一致", decimalOk, decimalOk ? "DECIMAL 精度口径一致" : "金额字段精度不一致"));
        boolean allPass = items.stream().allMatch(i -> Boolean.TRUE.equals(i.get("pass")));
        return Map.of("allPass", allPass, "items", items, "checkedAt", LocalDateTime.now().toString());
    }

    @Transactional(rollbackFor = Exception.class)
    public WfProcessVersion publish(Long versionId, String changeNote) {
        WfProcessVersion v = versionMapper.selectById(versionId);
        if (v == null) throw new BizException(404, "流程版本不存在");
        List<Map<String, Object>> savedNodes = nodeConfigs(versionId).stream().map(c -> {
            Map<String, Object> m = new HashMap<>();
            m.put("bpmnNodeId", c.getBpmnNodeId());
            return m;
        }).toList();
        Map<String, Object> report = validate(v.getBpmnXml(), savedNodes);
        if (!Boolean.TRUE.equals(report.get("allPass"))) {
            throw new BizException("发布前校验未通过：" + report.get("items"));
        }
        String xml = FlowBootstrap.normalizeBpmn(v.getBpmnXml());
        Deployment deployment = repositoryService.createDeployment()
                .name(v.getProcessDefKey() + "-v" + v.getVersionNo())
                .key(v.getProcessDefKey() + "-v" + v.getVersionNo())
                .addString(v.getProcessDefKey() + ".bpmn20.xml", xml)
                .deploy();
        ProcessDefinition pd = repositoryService.createProcessDefinitionQuery()
                .deploymentId(deployment.getId()).singleResult();
        v.setActivitiDeploymentId(deployment.getId());
        v.setActivitiProcessDefId(pd == null ? null : pd.getId());
        v.setPublishStatus("PUBLISHED").setPublishedTime(LocalDateTime.now()).setPublishedBy("U1001");
        if (changeNote != null && !changeNote.isBlank()) v.setChangeNote(changeNote);
        versionMapper.updateById(v);
        // 归档旧版本，不删除，保证在途实例与审计可追溯
        versionMapper.selectList(new LambdaQueryWrapper<WfProcessVersion>()
                        .eq(WfProcessVersion::getProcessDefinitionId, v.getProcessDefinitionId())
                        .eq(WfProcessVersion::getPublishStatus, "PUBLISHED")
                        .ne(WfProcessVersion::getId, versionId))
                .forEach(old -> { old.setPublishStatus("ARCHIVED"); versionMapper.updateById(old); });
        return v;
    }

    public Page<WfFormTemplate> pageForms(Integer pageNum, Integer pageSize, String keyword) {
        LambdaQueryWrapper<WfFormTemplate> q = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) q.like(WfFormTemplate::getFormName, keyword).or().like(WfFormTemplate::getFormCode, keyword);
        return formTemplateMapper.selectPage(new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : Math.min(pageSize, 200)), q);
    }

    @Transactional(rollbackFor = Exception.class)
    public WfFormTemplate createForm(String formCode, String formName, String formType) {
        WfFormTemplate t = new WfFormTemplate().setFormCode(formCode).setFormName(formName)
                .setFormType(formType == null ? "START" : formType).setEnabled(1);
        formTemplateMapper.insert(t);
        return t;
    }

    public List<WfFormField> formFields(Long formId) {
        return formFieldMapper.selectList(new LambdaQueryWrapper<WfFormField>()
                .eq(WfFormField::getFormTemplateId, formId).orderByAsc(WfFormField::getSortNo));
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveFormFields(Long formId, List<Map<String, Object>> fields) {
        formFieldMapper.delete(new LambdaQueryWrapper<WfFormField>().eq(WfFormField::getFormTemplateId, formId));
        int i = 0;
        for (Map<String, Object> m : fields) {
            WfFormField f = new WfFormField()
                    .setFormTemplateId(formId).setFieldCode(str(m, "fieldCode", "field_" + i))
                    .setFieldName(str(m, "fieldName", "字段" + i))
                    .setFieldType(str(m, "fieldType", "STRING"))
                    .setRequired(Boolean.TRUE.equals(m.get("required")) ? 1 : 0)
                    .setDefaultValue(str(m, "defaultValue", null))
                    .setValidateRules(str(m, "validateRules", null))
                    .setDictCode(str(m, "dictCode", null))
                    .setSortNo(m.get("sortNo") == null ? (i + 1) * 10 : Integer.valueOf(String.valueOf(m.get("sortNo"))));
            formFieldMapper.insert(f);
            i++;
        }
    }

    private static String str(Map<String, Object> m, String key, String def) {
        Object v = m.get(key);
        return v == null ? def : String.valueOf(v);
    }

    private static Map<String, Object> item(String name, boolean pass, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("pass", pass);
        m.put("message", message);
        return m;
    }

    public static String sha256(String text) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
