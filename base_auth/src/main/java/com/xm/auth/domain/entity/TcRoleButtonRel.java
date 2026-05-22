package com.xm.auth.domain.entity;

import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 角色和按钮关联表
 */
@Data
public class TcRoleButtonRel implements Serializable {
    /**
    * 主键
    */
    @Size(max = 32,message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
    * 按钮主键
    */
    @Size(max = 32,message = "按钮主键最大长度要小于 32")
    @NotBlank(message = "按钮主键不能为空")
    private String buttonId;

    /**
    * 角色主键
    */
    @Size(max = 32,message = "角色主键最大长度要小于 32")
    @NotBlank(message = "角色主键不能为空")
    private String roleId;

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