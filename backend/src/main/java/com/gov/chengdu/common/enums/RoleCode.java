package com.gov.chengdu.common.enums;

import lombok.Getter;

@Getter
public enum RoleCode {
    SUPER_ADMIN("super_admin", "超级管理员"),
    CITY_ADMIN("city_admin", "市级管理员"),
    DISTRICT_ADMIN("district_admin", "区管理员"),
    DEPT_ADMIN("dept_admin", "部门管理员"),
    STAFF("staff", "部门工作人员"),
    CITIZEN("citizen", "市民");

    private final String code;
    private final String desc;

    RoleCode(String code, String desc) { this.code = code; this.desc = desc; }
}
