package com.flow_orchestrator.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.Map;

@Data
public class StartProcessDTO {
    @NotBlank(message = "请输入流程编码")
    private String processCode;
    @NotBlank(message = "请输入实例标题")
    private String title;
    @NotBlank(message = "请输入业务类型")
    private String bizType;
    @NotBlank(message = "请输入业务单据ID")
    private String bizId;
    @NotBlank(message = "缺少幂等键")
    private String idempotencyKey;
    private String operatorId = "U1001";
    private Map<String, Object> formData;
}
