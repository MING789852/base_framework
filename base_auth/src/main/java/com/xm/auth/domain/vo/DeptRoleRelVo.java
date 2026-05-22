package com.xm.auth.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DeptRoleRelVo implements Serializable {
    private String deptId;
    private List<String> roleIdList;

    public DeptRoleRelVo(String deptId, List<String> roleIdList) {
        this.deptId = deptId;
        this.roleIdList = roleIdList;
    }
}
