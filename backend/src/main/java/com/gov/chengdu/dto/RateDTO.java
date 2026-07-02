package com.gov.chengdu.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RateDTO {
    @NotNull(message = "工单ID不能为空")
    private Long orderId;
    @NotNull(message = "评分不能为空")
    @Min(1) @Max(5)
    private Integer rating;
    private String ratingComment;
}
