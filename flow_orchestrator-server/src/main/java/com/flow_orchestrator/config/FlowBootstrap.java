package com.flow_orchestrator.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flow_orchestrator.entity.WfProcessVersion;
import com.flow_orchestrator.mapper.WfProcessVersionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.Deployment;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** 启动后把已发布但未部署的 BPMN 版本幂等部署到 Activiti，并回写部署ID。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FlowBootstrap implements ApplicationRunner {

    private final WfProcessVersionMapper versionMapper;
    private final RepositoryService repositoryService;

    @Override
    public void run(ApplicationArguments args) {
        List<WfProcessVersion> versions = versionMapper.selectList(
                new LambdaQueryWrapper<WfProcessVersion>()
                        .eq(WfProcessVersion::getPublishStatus, "PUBLISHED"));
        for (WfProcessVersion v : versions) {
            if (v.getActivitiDeploymentId() != null
                    && repositoryService.createDeploymentQuery().deploymentId(v.getActivitiDeploymentId()).count() > 0) {
                continue;
            }
            String xml = normalizeBpmn(v.getBpmnXml());
            Deployment deployment = repositoryService.createDeployment()
                    .name(v.getProcessDefKey() + "-v" + v.getVersionNo())
                    .key(v.getProcessDefKey() + "-v" + v.getVersionNo())
                    .addString(v.getProcessDefKey() + ".bpmn20.xml", xml)
                    .deploy();
            ProcessDefinition pd = repositoryService.createProcessDefinitionQuery()
                    .deploymentId(deployment.getId()).singleResult();
            v.setActivitiDeploymentId(deployment.getId());
            v.setActivitiProcessDefId(pd == null ? null : pd.getId());
            versionMapper.updateById(v);
            log.info("Deployed BPMN version {}: deployment={}, definition={}", v.getId(), deployment.getId(), v.getActivitiProcessDefId());
        }
    }

    /** 为种子/设计态 BPMN 补齐命名空间与 HTTP 服务任务执行委托，保证发布即可运行。 */
    public static String normalizeBpmn(String xml) {
        String out = xml;
        if (!out.contains("xmlns:activiti=")) {
            out = out.replace("<definitions", "<definitions xmlns:activiti=\"http://activiti.org/bpmn\"");
        }
        if (!out.contains("targetNamespace=")) {
            out = out.replace("<definitions", "<definitions targetNamespace=\"http://flow-orchestrator.com/bpmn\"");
        }
        out = out.replaceAll("(<serviceTask\\s+id=['\"][^'\"]+['\"])(?!\\s+activiti:class)",
                "$1 activiti:class=\"com.flow_orchestrator.engine.HttpConnectorDelegate\" activiti:async=\"true\"");
        return out;
    }
}
