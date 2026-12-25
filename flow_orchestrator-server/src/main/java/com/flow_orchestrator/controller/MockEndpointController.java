package com.flow_orchestrator.controller;

import com.flow_orchestrator.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 内置演示型外部系统端点，供 HTTP 服务任务连接器真实调用验证。 */
@RestController
@RequestMapping("/api/wf/mock")
public class MockEndpointController {

    @PostMapping("/budget-check")
    public Result<Map<String, Object>> budgetCheck(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(Map.of("budgetOk", true, "available", 950000, "received", body == null ? Map.of() : body));
    }

    @PostMapping("/vendor-verify")
    public Result<Map<String, Object>> vendorVerify(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(Map.of("verified", true, "level", "A"));
    }
}
