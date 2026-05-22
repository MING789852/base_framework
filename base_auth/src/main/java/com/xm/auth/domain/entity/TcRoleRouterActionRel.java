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
 * 角色和路由操作关联表
 */
@Data
@ToString
public class TcRoleRouterActionRel implements Serializable {
    /**
     * 主键
     */
    @Size(max = 32, message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
     * 路由操作主键
     */
    @Size(max = 32, message = "路由操作主键最大长度要小于 32")
    @NotBlank(message = "路由操作主键不能为空")
    private String routerActionId;

    /**
     * 角色主键
     */
    @Size(max = 32, message = "角色主键最大长度要小于 32")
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
    @Size(max = 50, message = "创建人员最大长度要小于 50")
    private String createUser;

    /**
     * 创建日期
     */
    private Date createDate;

    /**
     * 修改人员
     */
    @Size(max = 50, message = "修改人员最大长度要小于 50")
    private String updateUser;

    /**
     * 修改日期
     */
    private Date updateDate;

    /**
     * 路由主键
     */
    @Size(max = 32, message = "路由主键最大长度要小于 32")
    @NotBlank(message = "路由主键不能为空")
    private String routerId;

    @Serial
    private static final long serialVersionUID = 1L;
}