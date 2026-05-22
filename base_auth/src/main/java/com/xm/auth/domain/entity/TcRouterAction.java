package com.xm.auth.domain.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 路由操作
 */
@Data
@ToString
public class TcRouterAction implements Serializable {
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
    * 操作编码
    */
    @Size(max = 100,message = "操作编码最大长度要小于 100")
    @NotBlank(message = "操作编码不能为空")
    private String actionCode;

    /**
    * 操作名称
    */
    @Size(max = 100,message = "操作名称最大长度要小于 100")
    private String actionName;

    /**
    * 操作类型0、按钮 1、函数 2、其它
    */
    @Size(max = 100,message = "操作类型0、按钮 1、函数 2、其它最大长度要小于 100")
    private String actionType;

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

    @Serial
    private static final long serialVersionUID = 1L;
}