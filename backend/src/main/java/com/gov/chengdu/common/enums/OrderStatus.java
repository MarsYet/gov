package com.gov.chengdu.common.enums;

import lombok.Getter;

@Getter
public enum OrderStatus {
    PENDING_ASSIGN("待分配"),
    PROCESSING("处理中"),
    PENDING_FEEDBACK("待反馈"),
    COMPLETED("已完成"),
    RETURNED("已退回");

    private final String desc;

    OrderStatus(String desc) { this.desc = desc; }
}
