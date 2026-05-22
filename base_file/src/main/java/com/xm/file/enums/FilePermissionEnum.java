package com.xm.file.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum FilePermissionEnum {
    private_permission("private"),
    public_permission("public");

    private final String value;

    public static final Map<String,FilePermissionEnum> mapping=new HashMap<>();

    static {
        for (FilePermissionEnum mappingEnum : FilePermissionEnum.values()) {
            mapping.put(mappingEnum.getValue(),mappingEnum);
        }
    }

    FilePermissionEnum(String value) {
        this.value = value;
    }
}
