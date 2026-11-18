package com.sxixiy.loopforgelearn.workflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWorkflowRequest(

        @NotBlank(message = "工作流名称不能为空")
        @Size(max = 128)
        String name,

        @Size(max = 1000)
        String description

) {
}
