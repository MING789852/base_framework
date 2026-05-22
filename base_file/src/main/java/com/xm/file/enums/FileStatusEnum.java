package com.xm.file.enums;

import lombok.Getter;

@Getter
public enum FileStatusEnum {
    AVAILABLE("1"),
    NOT_AVAILABLE("0");
    private final String value;

    FileStatusEnum(String value) {
        this.value = value;
    }
}
