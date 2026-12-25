package com.flow_orchestrator.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateDefinitionDTO {
    @NotBlank(message = "请输入流程编码")
    private String processCode;
    @NotBlank(message = "请输入流程名称")
    private String processName;
    @NotNull(message = "请选择流程分类")
    private Long categoryId;
    private String icon;
    private String ownerId;
    private Long formTemplateId;
    private String description;
    private Integer enabled;
}
