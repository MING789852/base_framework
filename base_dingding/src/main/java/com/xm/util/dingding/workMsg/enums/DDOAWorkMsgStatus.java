package com.xm.util.dingding.workMsg.enums;

import lombok.Getter;

@Getter
public enum DDOAWorkMsgStatus {

    STATUS_FINISH("0xFF78C06E", "已完成"),
    STATUS_DELETE("0xFF858E99", "已删除"),
    STATUS_UN_FINISH("0xFFFF9D46", "未完成");

    private final String color;
    private final String value;

    DDOAWorkMsgStatus(String color, String value) {
        this.color = color;
        this.value = value;
    }

    public String getColor() { return color; }
    public String getValue() { return value; }
}
