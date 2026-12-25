package com.flow_orchestrator.controller;

import com.flow_orchestrator.common.BizException;
import com.flow_orchestrator.common.Result;
import com.flow_orchestrator.config.WebConfig;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "");
        String password = body.getOrDefault("password", "");
        if (username.isBlank() || password.isBlank()) {
            throw new BizException("请输入账号和密码");
        }
        if (!"admin".equals(username) || !"123456".equals(password)) {
            throw new BizException(401, "账号或密码错误");
        }
        return Result.ok(Map.of(
                "token", WebConfig.DEMO_TOKEN,
                "user", Map.of("id", "U1001", "name", "林致远", "username", "admin", "role", "FLOW_ADMIN")));
    }
}
