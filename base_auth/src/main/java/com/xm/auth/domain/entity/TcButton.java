package com.xm.auth.domain.entity;

import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户
 */
@Data
public class TcButton implements Serializable {
    /**
    * 主键
    */
    @Size(max = 32,message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
    * 路由id
    */
    @Size(max = 32,message = "路由id最大长度要小于 32")
    @NotBlank(message = "路由id不能为空")
    private String routerId;

    /**
    * 按钮图标(预留)
    */
    @Size(max = 100,message = "按钮图标(预留)最大长度要小于 100")
    private String buttonIcon;

    /**
    * 按钮编码
    */
    @Size(max = 100,message = "按钮编码最大长度要小于 100")
    private String buttonCode;

    /**
    * 按钮名称
    */
    @Size(max = 100,message = "按钮名称最大长度要小于 100")
    private String buttonName;

    /**
    * 是否可用
    */
    @NotNull(message = "是否可用不能为null")
    private Integer judgeEnable;

    /**
    * 创建人员
    */
    @Size(max = 50,message = "创建人员最大长度要小于 50")
    private String createUser;

    /**
    * 创建日期
    */
    private Date createDate;

    /**
    * 修改人员
    */
    @Size(max = 50,message = "修改人员最大长度要小于 50")
    private String updateUser;

    /**
    * 修改日期
    */
    private Date updateDate;
}