package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_certificate")
public class BizCertificate {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String certName;
    private String certNo;
    private Long userId;
    private String userName;
    private String holderName;
    private Long orderId;
    private String orderNo;
    private String itemName;
    private String deptName;
    private String issueDept;
    private LocalDate issueDate;
    private LocalDate expireDate;
    private String status;
    private String deliveryInfo;
    private String electronicCertUrl;
    private LocalDateTime completeTime;
    private LocalDateTime createTime;
    
    /** 前端用：是否过期 */
    public Boolean getIsExpired() {
        return expireDate != null && expireDate.isBefore(LocalDate.now());
    }
}
