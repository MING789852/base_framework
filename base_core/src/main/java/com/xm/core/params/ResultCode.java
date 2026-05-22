package com.xm.core.params;

import lombok.Getter;


@Getter
public enum ResultCode {
    SUCCESS(200,"操作成功"),
    ERROR(400,"操作失败"),
    ERRORDATA(460,"携带data的错误");

    final Integer code;
    final String des;

    ResultCode(Integer code, String des){
        this.code=code;
        this.des=des;
    }
}

