package com.gov.chengdu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class WorkorderDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    @NotNull(message = "事项分类不能为空")
    private Long categoryId;
    private String categoryName;
    @NotBlank(message = "详细描述不能为空")
    private String content;
    @NotBlank(message = "联系人不能为空")
    private String contactName;
    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;
    @NotNull(message = "所属区不能为空")
    private Long districtId;
    private String districtName;
    @NotBlank(message = "详细地址不能为空")
    private String address;
    private String urgency;
    private Integer isAnonymous;
    private List<String> attachUrls;
    private Long itemId;
    private String targetAudience;
    private String companyName;
    private String legalPerson;
    private String businessLicense;
    private String idCard;
    private String materialsJson;
}
