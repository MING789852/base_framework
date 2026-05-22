package com.xm.auth.domain.vo;

import com.xm.auth.domain.entity.TcRole;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class UserRoleInfoVo {
    private String userId;
    private List<TcRole> userRoleList=new ArrayList<>();
    private List<TcRole> deptRoleList=new ArrayList<>();
}
