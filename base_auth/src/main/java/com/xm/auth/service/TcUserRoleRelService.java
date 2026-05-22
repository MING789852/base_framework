package com.xm.auth.service;

import com.xm.auth.domain.vo.RoleRelUserVo;
import com.xm.auth.domain.vo.UserRoleInfoVo;
import com.xm.auth.domain.vo.UserRoleRelVo;
import com.xm.module.core.params.QueryData;

import java.util.List;

public interface TcUserRoleRelService {
    //根据用户ID获取角色ID
    List<String> getRoleIdListByUser(List<String> userIdList);
    //根据用户ID获取多类型角色
    UserRoleInfoVo getUserRoleInfo(String userId);
    //根据角色编码添加用户
    void userAddRoleByRoleCode(List<String> userIdList,List<String> roleCodeList);
    //角色添加用户
    String roleAddUser(String roleId,List<String> userIdList);
    //用户添加角色(删除之后再新增)
    String saveUserRoleRel(UserRoleRelVo userRoleRelVo);
    //根据条件和角色ID删除关联
    String deleteRelUserAndRoleAll(String roleId, QueryData<RoleRelUserVo> queryData);
    //根据用户ID和角色ID删除关联
    String deleteRelUserAndRole(String roleId, String userId);
    //根据角色ID删除所有关联
    void deleteRelByRoleIdList(List<String> roleIdList);
    //根据用户ID删除所有关联
    int deleteRelByUserIdList(List<String> userIdList);
}
