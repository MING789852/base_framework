package com.xm.auth.service;

import com.xm.auth.domain.entity.TcRole;
import com.xm.auth.domain.vo.DeptRoleRelVo;
import com.xm.auth.domain.vo.RoleRelDeptVo;
import com.xm.auth.domain.vo.RoleRelUserVo;
import com.xm.module.core.params.QueryData;

import java.util.List;

public interface TcDeptRoleRelService {
    //根据角色ID获取部门ID
    List<String> getDeptIdListByRole(List<String> roleIdList);
    //根据部门ID获取角色ID
    List<String> getRoleIdListByDept(List<String> deptIdList);
    //根据部门ID获取角色
    List<TcRole> getRoleListByDept(List<String> deptIdList);
    //角色添加用户
    String roleAddDept(String roleId,List<String> deptIdList);
    //根据角色ID添加部门(删除之后再新增)
    String saveDeptRoleRel(DeptRoleRelVo deptRoleRelVo);
    //根据条件和角色ID删除关联
    String deleteRelDeptAndRoleAll(String roleId, QueryData<RoleRelDeptVo> queryData);
    //根据角色ID和部门ID删除关联
    String deleteRelDeptAndRole(String roleId,String deptId);
    //根据角色ID删除所有关联
    void deleteRelByRoleIdList(List<String> roleIdList);
    //根据部门ID删除所有关联
    void deleteRelByDeptIdList(List<String> deptIdList);
}
