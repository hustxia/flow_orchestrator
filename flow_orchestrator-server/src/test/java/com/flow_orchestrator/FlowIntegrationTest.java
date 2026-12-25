package com.flow_orchestrator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FlowIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    private JsonNode postJson(String url, Object body, String token) throws Exception {
        var req = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(body == null ? Map.of() : body));
        if (token != null) req.header("Authorization", "Bearer " + token);
        MvcResult r = mvc.perform(req).andExpect(status().isOk()).andReturn();
        return mapper.readTree(r.getResponse().getContentAsString());
    }

    @Test
    void loginAndAuthGate() throws Exception {
        JsonNode login = postJson("/api/auth/login", Map.of("username", "admin", "password", "123456"), null);
        assertEquals(200, login.get("code").asInt());
        String token = login.get("data").get("token").asText();
        assertEquals("flow-demo-token", token);

        JsonNode denied = postJson("/api/wf/definitions/page", Map.of(), null);
        assertEquals(401, denied.get("code").asInt());

        JsonNode badPwd = postJson("/api/auth/login", Map.of("username", "admin", "password", "wrong"), null);
        assertEquals(401, badPwd.get("code").asInt());
    }

    @Test
    void definitionsAndValidate() throws Exception {
        JsonNode page = postJson("/api/wf/definitions/page", Map.of("pageNum", 1, "pageSize", 10), "flow-demo-token");
        assertEquals(200, page.get("code").asInt());
        assertTrue(page.get("data").get("total").asInt() >= 3);

        String goodXml = "<definitions xmlns='http://www.omg.org/spec/BPMN/20100524/MODEL' targetNamespace='http://x'>"
                + "<process id='p'><startEvent id='s'/><userTask id='deptApprove' name='审批'/>"
                + "<endEvent id='e'/></process></definitions>";
        JsonNode ok = postJson("/api/wf/versions/validate",
                Map.of("bpmnXml", goodXml, "nodes", java.util.List.of(Map.of("bpmnNodeId", "deptApprove"))), "flow-demo-token");
        assertTrue(ok.get("data").get("allPass").asBoolean(), ok.toString());

        JsonNode bad = postJson("/api/wf/versions/validate", Map.of("bpmnXml", ""), "flow-demo-token");
        assertFalse(bad.get("data").get("allPass").asBoolean());
    }

    @Test
    void startIdempotentAndReconcile() throws Exception {
        String idem = "IDEM-TEST-" + UUID.randomUUID();
        Map<String, Object> body = Map.of(
                "processCode", "PROC_CONTRACT",
                "title", "集成测试-采购合同审批",
                "bizType", "CONTRACT",
                "bizId", "TEST-" + idem,
                "idempotencyKey", idem,
                "operatorId", "U1003",
                "formData", Map.of("contract_name", "测试合同", "contract_amount", "120000.00",
                        "supplier_name", "远达智能科技有限公司", "dept_code", "D_INFO"));
        JsonNode first = postJson("/api/wf/instances/start", body, "flow-demo-token");
        assertEquals(200, first.get("code").asInt(), first.toString());
        String id1 = first.get("data").get("id").asText();
        assertNotNull(first.get("data").get("activitiInstanceId").asText());

        JsonNode second = postJson("/api/wf/instances/start", body, "flow-demo-token");
        assertEquals(id1, second.get("data").get("id").asText(), "同幂等键必须返回同一实例");

        JsonNode missingField = postJson("/api/wf/instances/start",
                Map.of("processCode", "PROC_CONTRACT", "title", "缺字段", "bizType", "CONTRACT",
                        "bizId", "TEST-MISS-" + idem, "idempotencyKey", "IDEM-MISS-" + idem,
                        "operatorId", "U1003", "formData", Map.of("contract_name", "只有合同名")),
                "flow-demo-token");
        assertNotEquals(200, missingField.get("code").asInt(), "必填字段缺失必须被拒绝");

        JsonNode recon = postJson("/api/wf/reconcile/run", Map.of(), "flow-demo-token");
        assertEquals(200, recon.get("code").asInt(), recon.toString());
        assertTrue(recon.get("data").get("allPass").asBoolean(), recon.get("data").toString());
        for (int i = 1; i <= 8; i++) {
            assertEquals("PASS", recon.get("data").get(String.valueOf(i)).get("result").asText(),
                    "对账第 " + i + " 项失败：" + recon.get("data").get(String.valueOf(i)).toString());
        }
    }
}
