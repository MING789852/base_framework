package com.xm.auth.controller;

import com.xm.auth.domain.entity.TcRole;
import com.xm.auth.domain.entity.TcUser;
import com.xm.auth.domain.vo.DeptInfoVo;
import com.xm.auth.domain.vo.TcDeptVo;
import com.xm.auth.service.TcDeptService;
import com.xm.auth.service.TcRoleService;
import com.xm.core.params.dictTree.DictTree;
import com.xm.module.core.params.QueryData;
import com.xm.core.params.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("dept")
@RequiredArgsConstructor
public class TcDeptController {
    private final TcDeptService deptService;

    private final TcRoleService roleService;

    @PostMapping("selectByList")
    public Result<List<TcDeptVo>> selectByList(@RequestBody QueryData<TcDeptVo> queryData){
        return Result.successForData(deptService.selectAllWithLevelByList(queryData));
    }

    @GetMapping("findInfoByDeptId")
    public Result<DeptInfoVo> findInfoByDeptId(String deptId){
        return Result.successForData(deptService.findInfoByDeptId(deptId));
    }

    @GetMapping("initDept")
    public Result<String> initDept(){
        //同步部门
        return Result.successForData(deptService.initDept());
    }

    @PostMapping("createTcUserWithDeptId")
    public Result<List<TcUser>> createTcUserWithDeptId(@RequestBody List<String> deptIdList){
        return Result.successForData(deptService.createTcUserWithDeptId(deptIdList));
    }

    @GetMapping("getDeptRoleByDeptId")
    public Result<List<TcRole>> getDeptRoleByDeptId(String deptId){
        return Result.successForData(deptService.getDeptRoleByDeptId(deptId));
    }

    @PostMapping("allocateRoleToDept")
    public Result<String> allocateRoleToDept(String deptId,@RequestBody List<String> roleIdList){
        return Result.successForData(roleService.allocateRoleToDept(deptId, roleIdList));
    }

    @PostMapping("allocateRoleToDeptUser")
    public Result<String> allocateRoleToDeptUser(String deptId,@RequestBody List<String> roleIdList){
        return Result.successForData(roleService.allocateRoleToDeptUser(deptId, roleIdList));
    }

    @GetMapping("unRelDeptAndRole")
    public Result<String> unRelDeptAndRole(String roleId,String deptId){
        return Result.successForData(deptService.unRelDeptAndRole(roleId, deptId));
    }

    @GetMapping("getDeptTree")
    public Result<List<DictTree>> getDeptTree(){
        return Result.successForData(deptService.getDeptTree());
    }

}
