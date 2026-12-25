package com.flow_orchestrator.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SaveVersionDTO {
    @NotNull(message = "缺少流程定义ID")
    private Long processDefinitionId;
    private String bpmnXml;
    private String changeNote;
    private List<Map<String, Object>> nodes;
}
