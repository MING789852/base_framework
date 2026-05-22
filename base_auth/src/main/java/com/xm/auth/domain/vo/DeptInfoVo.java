package com.xm.auth.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class DeptInfoVo {
    private List<DeptAndUserVo> deptAndUserVoList;
    private List<DeptAndRoleVo> deptAndRoleVoList;
}
