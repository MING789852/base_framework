package com.xm.auth.service;

import com.xm.auth.domain.entity.TcDept;
import com.xm.auth.domain.entity.TcRole;
import com.xm.auth.domain.entity.TcUser;
import com.xm.auth.domain.vo.DeptInfoVo;
import com.xm.auth.domain.vo.TcDeptVo;
import com.xm.core.params.dictTree.DictTree;
import com.xm.module.core.params.QueryData;

import java.util.List;

public interface TcDeptService {
    /**
     * 初始化部门
     */
    String initDept();
    /**
     * 查询部门列表(带层级关系)
     */
    List<TcDeptVo> selectAllWithLevelByList(QueryData<TcDeptVo> queryData);
    /**
     * 查询部门列表(不带层级关系)
     */
    List<TcDeptVo> selectAllByList(QueryData<TcDeptVo> queryData);
    /**
     * 根据部门id查询其子父部门
     */
    List<TcDept> getAllDeptWithParentAndChild(List<String> deptIdList);
    /**
     * 根据部门id查询其子部门
     */
    List<TcDept> getAllDeptWithChild(List<String> deptIdList);
    /**
     * 根据id查询部门层级
     */
    TcDeptVo selectOne(String id);
    /**
     * 根据部门id查询部门信息
     */
    DeptInfoVo findInfoByDeptId(String deptId);
    /**
     * 根据部门id刷新并创建用户
     */
    List<TcUser> createTcUserWithDeptId(List<String> deptIdList);

    /**
     * 根据部门id查询部门角色
     */
    List<TcRole> getDeptRoleByDeptId(String deptId);

    /**
     * 删除部门角色关系
     */
    String unRelDeptAndRole(String roleId,String deptId);

    /**
     * 获取部门树
     */
    List<DictTree> getDeptTree();
}
