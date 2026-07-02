package com.gov.chengdu.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private String gender;
    private String phone;
    private String email;
    private String avatar;
    private String workNo;
    private String position;
    private Long districtId;
    private String districtName;
    private Long deptId;
    private String deptName;
    private String roleCode;
    private String roleName;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
}
