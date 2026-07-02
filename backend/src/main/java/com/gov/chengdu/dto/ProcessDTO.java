package com.gov.chengdu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class ProcessDTO {
    @NotNull(message = "工单ID不能为空")
    private Long orderId;
    private String content;
    private List<String> attachUrls;
    private Boolean complete;
    private String result;
    private List<String> resultAttach;
}
