package com.xm.systemFront.domain.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class TcSystemFrontToken implements Serializable {
    /**
    * token
    */
    @Size(max = 100,message = "token最大长度要小于 100")
    @NotBlank(message = "token不能为空")
    private String accessToken;

    /**
    * 名称
    */
    @Size(max = 50,message = "名称最大长度要小于 50")
    @NotBlank(message = "名称不能为空")
    private String name;

    @Serial
    private static final long serialVersionUID = 1L;
}