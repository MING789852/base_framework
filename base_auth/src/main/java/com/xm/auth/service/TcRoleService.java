package com.xm.auth.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.auth.domain.entity.TcRole;
import com.xm.auth.domain.params.RoleUserExportExcel;
import com.xm.auth.domain.vo.RoleRelDeptVo;
import com.xm.auth.domain.vo.RoleRelUserVo;
import com.xm.module.core.params.QueryData;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

public interface TcRoleService {
    List<TcRole>  getRoleList();

    Page<TcRole> selectByPage(QueryData<TcRole> queryData);

    String deleteData(List<TcRole> tcRoleList);

    String saveOrUpdateData(List<TcRole> tcRoleList);

    Page<RoleRelUserVo> selectUserPageByRoleId(String roleId, QueryData<RoleRelUserVo> queryData);

    Page<RoleRelDeptVo> selectDeptPageByRoleId(String roleId, QueryData<RoleRelDeptVo> queryData);

    void exportRoleUsersExcel(RoleUserExportExcel params, HttpServletResponse  response);

    //分配角色给部门
    String allocateRoleToDept(String deptId,List<String> roleIdList);

    //分配角色给部门下的用户
    String allocateRoleToDeptUser(String deptId,List<String> roleIdList);

    TcRole selectOne(String id);
    //根据用户ID获取用户角色
    List<TcRole>  getRoleListByUser(List<String> userIdList);
    //根据用户id查询部门角色（其父部门和子部门角色也包含其中）
    List<TcRole> getDeptRoleListByUser(List<String> userIdList);
}
