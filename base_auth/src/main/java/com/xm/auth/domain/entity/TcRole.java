package com.xm.auth.domain.entity;

import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 角色
 */
@Data
public class TcRole implements Serializable {
    /**
    * 主键
    */
    @Size(max = 32,message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
    * 角色编码
    */
    @Size(max = 50,message = "角色编码最大长度要小于 50")
    @NotBlank(message = "角色编码不能为空")
    private String roleCode;

    /**
    * 角色名称
    */
    @Size(max = 100,message = "角色名称最大长度要小于 100")
    @NotBlank(message = "角色名称不能为空")
    private String roleName;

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