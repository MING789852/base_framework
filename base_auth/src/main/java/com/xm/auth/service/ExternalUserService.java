package com.xm.auth.service;

import com.xm.auth.domain.result.UserTypeResult;

import java.util.List;

public interface ExternalUserService {

    /**
     * 获取用户类型
     */
    List<UserTypeResult> getUserTypeMapping();


    /**
     * 同步用户
     */
    String initUser();
}
