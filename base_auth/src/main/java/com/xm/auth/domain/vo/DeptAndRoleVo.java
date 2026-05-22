package com.xm.auth.domain.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeptAndRoleVo implements Serializable {
    private String roleId;
    private String deptId;
    private String deptName;
    private String roleName;
    private String roleCode;
}
