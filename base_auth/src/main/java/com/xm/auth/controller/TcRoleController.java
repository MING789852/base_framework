package com.xm.auth.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.auth.domain.entity.TcRole;
import com.xm.auth.domain.params.RoleUserExportExcel;
import com.xm.auth.domain.vo.*;
import com.xm.auth.service.TcDeptRoleRelService;
import com.xm.auth.service.TcRoleRouterRelService;
import com.xm.auth.service.TcRoleService;
import com.xm.auth.service.TcUserRoleRelService;
import com.xm.module.core.params.QueryData;
import com.xm.core.params.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

@RestController
@RequestMapping("role")
@RequiredArgsConstructor
public class TcRoleController {

    private final TcRoleService roleService;

    private final TcUserRoleRelService userRoleRelService;

    private final TcRoleRouterRelService roleRouterRelService;

    private final TcDeptRoleRelService deptRoleRelService;

    @PostMapping("saveUserRoleRel")
    public Result<String> saveUserRoleRel(@RequestBody UserRoleRelVo userRoleRelVo){
        return Result.successForData(userRoleRelService.saveUserRoleRel(userRoleRelVo));
    }

    @PostMapping("saveRoleRouterRel")
    public Result<String> saveRoleRouterRel(@RequestBody RoleRouterVo roleRouterVo){
        return Result.successForData(roleRouterRelService.saveRoleRouterRel(roleRouterVo));
    }

    @GetMapping("getRoleList")
    public Result<List<TcRole>> getRoleList(){
        return Result.successForData(roleService.getRoleList());
    }

    @GetMapping("getUserRoleInfo")
    public Result<UserRoleInfoVo>  getUserRoleInfo(@RequestParam("userId") String userId){
        return Result.successForData(userRoleRelService.getUserRoleInfo(userId));
    }

    @PostMapping("getRouterIdListByRole")
    public Result<List<String>>  getRouterIdListByRole(@RequestBody TcRole tcRole){
        return Result.successForData(roleRouterRelService.getRouterIdListByRole(tcRole.getId()));
    }

    @PostMapping("selectByPage")
    public Result<Page<TcRole>> selectByPage(@RequestBody QueryData<TcRole> queryData){
        return Result.successForData(roleService.selectByPage(queryData));
    }

    @PostMapping("deleteData")
    public Result<String> deleteData(@RequestBody List<TcRole> tcRoleList){
        return Result.successForData(roleService.deleteData(tcRoleList));
    }

    @PostMapping("saveOrUpdateData")
    public Result<String> saveOrUpdateData(@RequestBody List<TcRole> tcRoleList){
        return Result.successForData(roleService.saveOrUpdateData(tcRoleList));
    }

    @PostMapping("selectUserPageByRoleId")
    public Result<Page<RoleRelUserVo>> selectUserPageByRoleId(String roleId, @RequestBody QueryData<RoleRelUserVo> queryData){
        return Result.successForData(roleService.selectUserPageByRoleId(roleId, queryData));
    }

    @PostMapping("selectDeptPageByRoleId")
    public Result<Page<RoleRelDeptVo>> selectDeptPageByRoleId(String roleId, @RequestBody QueryData<RoleRelDeptVo> queryData){
        return Result.successForData(roleService.selectDeptPageByRoleId(roleId, queryData));
    }

    @PostMapping("exportRoleUsersExcel")
    public void exportRoleUsersExcel(@RequestBody RoleUserExportExcel exportExcel, HttpServletResponse response){
        roleService.exportRoleUsersExcel(exportExcel, response);
    }

    @PostMapping("unRelDeptAndRoleAll")
    public Result<String> unRelDeptAndRoleAll(String roleId,@RequestBody QueryData<RoleRelDeptVo> queryData){
        return Result.successForData(deptRoleRelService.deleteRelDeptAndRoleAll(roleId, queryData));
    }

    @GetMapping("unRelDeptAndRole")
    public Result<String> unRelDeptAndRole(String roleId,String deptId){
        return Result.successForData(deptRoleRelService.deleteRelDeptAndRole(roleId,deptId));
    }

    @PostMapping("unRelUserAndRoleAll")
    public Result<String> unRelUserAndRoleAll(String roleId,@RequestBody QueryData<RoleRelUserVo> queryData){
        return Result.successForData(userRoleRelService.deleteRelUserAndRoleAll(roleId, queryData));
    }

    @GetMapping("unRelUserAndRole")
    public Result<String> unRelUserAndRole(String roleId,String userId){
        return Result.successForData(userRoleRelService.deleteRelUserAndRole(roleId,userId));
    }

    @PostMapping("getDeptIdListByRole")
    public Result<List<String>> getDeptIdListByRole(@RequestBody List<String> roleIdList){
        return Result.successForData(deptRoleRelService.getDeptIdListByRole(roleIdList));
    }

    @PostMapping("roleAddUser")
    public Result<String> roleAddUser(String roleId, @RequestBody List<String> userIdList){
        return Result.successForData(userRoleRelService.roleAddUser(roleId,userIdList));
    }

    @PostMapping("roleAddDept")
    public Result<String> roleAddDept(String roleId, @RequestBody List<String> deptIdList){
        return Result.successForData(deptRoleRelService.roleAddDept(roleId,deptIdList));
    }

}
