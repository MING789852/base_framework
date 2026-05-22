package com.xm.auth.domain.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class RoleRelDeptVo implements Serializable {
    private String deptName;
    private String deptId;
    private String parentDeptName;
}
