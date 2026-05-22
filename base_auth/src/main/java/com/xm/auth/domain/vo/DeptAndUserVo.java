package com.xm.auth.domain.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeptAndUserVo implements Serializable {
    private String userId;
    private String deptId;
    private String deptName;
    private String userName;
    private String nickName;
}
