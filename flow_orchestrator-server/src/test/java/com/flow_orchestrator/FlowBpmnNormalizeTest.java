package com.flow_orchestrator;

import com.flow_orchestrator.config.FlowBootstrap;
import com.flow_orchestrator.service.DefinitionService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlowBpmnNormalizeTest {

    @Test
    void normalizeInjectsDelegateAndNamespaces() {
        String raw = "<definitions xmlns='http://www.omg.org/spec/BPMN/20100524/MODEL'>"
                + "<process id='p'><serviceTask id='erpBudgetCheck' name='ERP预算校验'/></process></definitions>";
        String out = FlowBootstrap.normalizeBpmn(raw);
        assertTrue(out.contains("xmlns:activiti=\"http://activiti.org/bpmn\""));
        assertTrue(out.contains("targetNamespace=\"http://flow-orchestrator.com/bpmn\""));
        assertTrue(out.contains("activiti:class=\"com.flow_orchestrator.engine.HttpConnectorDelegate\""));
        assertTrue(out.contains("activiti:async=\"true\""));
        // 幂等：重复规范化不重复注入
        assertEquals(out, FlowBootstrap.normalizeBpmn(out));
    }

    @Test
    void sha256IsStableAndDistinct() {
        assertEquals(DefinitionService.sha256("abc"), DefinitionService.sha256("abc"));
        assertNotEquals(DefinitionService.sha256("abc"), DefinitionService.sha256("abd"));
        assertEquals(64, DefinitionService.sha256("abc").length());
    }
}
