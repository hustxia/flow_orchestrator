package com.flow_orchestrator.controller;

import com.flow_orchestrator.common.Result;
import com.flow_orchestrator.dto.StartProcessDTO;
import com.flow_orchestrator.dto.TaskActionDTO;
import com.flow_orchestrator.entity.WfInstance;
import com.flow_orchestrator.service.RuntimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wf/instances")
@RequiredArgsConstructor
public class RuntimeController {

    private final RuntimeService service;

    @PostMapping("/start")
    public Result<WfInstance> start(@Valid @RequestBody StartProcessDTO dto) {
        return Result.ok(service.start(dto));
    }

    @PostMapping("/page")
    public Result<?> page(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                          @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                          @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> q = body == null ? Map.of() : body;
        Long defId = q.get("processDefinitionId") == null ? null : Long.valueOf(String.valueOf(q.get("processDefinitionId")));
        String keyword = q.get("keyword") == null ? null : String.valueOf(q.get("keyword"));
        String status = q.get("status") == null ? null : String.valueOf(q.get("status"));
        return Result.ok(service.pageInstances(pageNum, pageSize, keyword, status, defId));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable("id") Long id) {
        return Result.ok(service.detail(id));
    }

    @GetMapping("/{id}/trace")
    public Result<Map<String, Object>> trace(@PathVariable("id") Long id) {
        return Result.ok(service.trace(id));
    }

    @PostMapping("/{id}/withdraw")
    public Result<Void> withdraw(@PathVariable("id") Long id, @RequestBody(required = false) TaskActionDTO dto) {
        TaskActionDTO body = dto == null ? new TaskActionDTO() : dto;
        service.withdraw(id, body.getOperatorId(), body.getComment());
        return Result.ok();
    }
}
