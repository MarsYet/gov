package com.gov.chengdu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignDTO {
    @NotNull(message = "工单ID不能为空")
    private Long orderId;
    @NotNull(message = "办理人员不能为空")
    private Long assigneeId;
}
