package com.flow_orchestrator.controller;

import com.flow_orchestrator.common.Result;
import com.flow_orchestrator.dto.CreateDefinitionDTO;
import com.flow_orchestrator.dto.SaveVersionDTO;
import com.flow_orchestrator.entity.WfFormTemplate;
import com.flow_orchestrator.entity.WfNodeConfig;
import com.flow_orchestrator.entity.WfProcessDefinition;
import com.flow_orchestrator.entity.WfProcessVersion;
import com.flow_orchestrator.service.DefinitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wf")
@RequiredArgsConstructor
public class DefinitionController {

    private final DefinitionService service;

    @GetMapping("/categories")
    public Result<List<?>> categories() { return Result.ok(service.categoryTree()); }

    @PostMapping("/definitions/page")
    public Result<?> pageDefinitions(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                     @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                     @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> q = body == null ? Map.of() : body;
        Long catId = q.get("categoryId") == null ? null : Long.valueOf(String.valueOf(q.get("categoryId")));
        Integer enabled = q.get("enabled") == null ? null : Integer.valueOf(String.valueOf(q.get("enabled")));
        return Result.ok(service.pageDefinitions(pageNum, pageSize, str(q.get("keyword")), catId, enabled));
    }

    @PostMapping("/definitions")
    public Result<WfProcessDefinition> createDefinition(@Valid @RequestBody CreateDefinitionDTO dto) {
        return Result.ok(service.createDefinition(dto));
    }

    @PutMapping("/definitions/{id}")
    public Result<Void> updateDefinition(@PathVariable("id") Long id, @Valid @RequestBody CreateDefinitionDTO dto) {
        service.updateDefinition(id, dto);
        return Result.ok();
    }

    @DeleteMapping("/definitions/{id}")
    public Result<Void> deleteDefinition(@PathVariable("id") Long id) {
        service.deleteDefinition(id);
        return Result.ok();
    }

    @GetMapping("/definitions/{id}/versions")
    public Result<List<WfProcessVersion>> versions(@PathVariable("id") Long id) {
        return Result.ok(service.versions(id));
    }

    @PostMapping("/versions")
    public Result<WfProcessVersion> saveVersion(@Valid @RequestBody SaveVersionDTO dto) {
        return Result.ok(service.saveVersion(dto));
    }

    @PostMapping("/versions/validate")
    public Result<Map<String, Object>> validate(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> nodes = (List<Map<String, Object>>) body.get("nodes");
        return Result.ok(service.validate(str(body.get("bpmnXml")), nodes));
    }

    @PostMapping("/versions/{id}/publish")
    public Result<WfProcessVersion> publish(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(service.publish(id, body == null ? null : str(body.get("changeNote"))));
    }

    @PostMapping("/versions/{id}/nodes")
    public Result<Void> saveNodes(@PathVariable("id") Long id, @RequestBody List<Map<String, Object>> nodes) {
        service.saveNodes(id, nodes);
        return Result.ok();
    }

    @GetMapping("/versions/{id}/nodes")
    public Result<List<WfNodeConfig>> nodeConfigs(@PathVariable("id") Long id) {
        return Result.ok(service.nodeConfigs(id));
    }

    @PostMapping("/forms/page")
    public Result<?> pageForms(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                               @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                               @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(service.pageForms(pageNum, pageSize, body == null ? null : str(body.get("keyword"))));
    }

    @PostMapping("/forms")
    public Result<WfFormTemplate> createForm(@RequestBody Map<String, Object> body) {
        return Result.ok(service.createForm(str(body.get("formCode")), str(body.get("formName")), str(body.get("formType"))));
    }

    @GetMapping("/forms/{id}/fields")
    public Result<?> formFields(@PathVariable("id") Long id) { return Result.ok(service.formFields(id)); }

    @PostMapping("/forms/{id}/fields")
    public Result<Void> saveFormFields(@PathVariable("id") Long id, @RequestBody List<Map<String, Object>> fields) {
        service.saveFormFields(id, fields);
        return Result.ok();
    }

    private static String str(Object o) { return o == null ? null : String.valueOf(o); }
}
