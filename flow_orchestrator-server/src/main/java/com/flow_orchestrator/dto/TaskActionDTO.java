package com.flow_orchestrator.dto;

import lombok.Data;
import java.util.Map;

@Data
public class TaskActionDTO {
    private String operatorId = "U1001";
    private String comment;
    private String targetUserId;
    private String targetNode;
    private Map<String, Object> variables;
}
