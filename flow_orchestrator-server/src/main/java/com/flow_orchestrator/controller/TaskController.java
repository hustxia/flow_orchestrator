package com.flow_orchestrator.controller;

import com.flow_orchestrator.common.Result;
import com.flow_orchestrator.dto.TaskActionDTO;
import com.flow_orchestrator.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wf/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService service;

    @PostMapping("/mine")
    public Result<?> mine(@RequestBody(required = false) TaskQuery q) {
        return Result.ok(service.pageTasks("mine", q.pageNum(), q.pageSize(), q.operatorId(), q.keyword()));
    }

    @PostMapping("/done")
    public Result<?> done(@RequestBody(required = false) TaskQuery q) {
        return Result.ok(service.pageTasks("done", q.pageNum(), q.pageSize(), q.operatorId(), q.keyword()));
    }

    @PostMapping("/cc")
    public Result<?> cc(@RequestBody(required = false) TaskQuery q) {
        return Result.ok(service.pageTasks("cc", q.pageNum(), q.pageSize(), q.operatorId(), q.keyword()));
    }

    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable("id") Long id, @RequestBody(required = false) TaskActionDTO dto) {
        service.complete(id, dto == null ? new TaskActionDTO() : dto);
        return Result.ok();
    }

    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable("id") Long id, @RequestBody(required = false) TaskActionDTO dto) {
        service.reject(id, dto == null ? new TaskActionDTO() : dto);
        return Result.ok();
    }

    @PostMapping("/{id}/transfer")
    public Result<Void> transfer(@PathVariable("id") Long id, @RequestBody TaskActionDTO dto) {
        service.transfer(id, dto);
        return Result.ok();
    }

    @PostMapping("/{id}/add-sign")
    public Result<Void> addSign(@PathVariable("id") Long id, @RequestBody TaskActionDTO dto) {
        service.addSign(id, dto);
        return Result.ok();
    }

    @PostMapping("/{id}/comment")
    public Result<Void> comment(@PathVariable("id") Long id, @RequestBody(required = false) TaskActionDTO dto) {
        service.addComment(id, dto == null ? new TaskActionDTO() : dto);
        return Result.ok();
    }

    public record TaskQuery(Integer pageNum, Integer pageSize, String operatorId, String keyword) {}
}
