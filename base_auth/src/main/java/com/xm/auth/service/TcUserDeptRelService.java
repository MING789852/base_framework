package com.xm.auth.service;


import java.util.List;

public interface TcUserDeptRelService {
    /**
     * 关联部门
     */
    void relatedDepartments(String userId, List<String> deptIdList);

    void delRelatedByUserId(List<String> userIdList);

    void delRelatedByDeptId(List<String> deptIdList);

    List<String> getUserIdListByDeptId(List<String> deptIdList);

    List<String> getDeptIdListByUserId(List<String> userIdList);
}
