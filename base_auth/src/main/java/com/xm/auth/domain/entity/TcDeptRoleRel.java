package com.xm.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
@TableName(value = "tc_dept_role_rel")
public class TcDeptRoleRel implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 部门主键
     */
    @TableField(value = "dept_id")
    private String deptId;

    /**
     * 角色主键
     */
    @TableField(value = "role_id")
    private String roleId;

    /**
     * 是否可用
     */
    @TableField(value = "judge_enable")
    private Integer judgeEnable;

    /**
     * 创建人员
     */
    @TableField(value = "create_user")
    private String createUser;

    /**
     * 创建日期
     */
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * 修改人员
     */
    @TableField(value = "update_user")
    private String updateUser;

    /**
     * 修改日期
     */
    @TableField(value = "update_date")
    private Date updateDate;
}