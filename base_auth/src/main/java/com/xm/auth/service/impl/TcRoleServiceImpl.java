package com.xm.auth.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.advice.exception.exception.CommonException;
import com.xm.auth.domain.entity.TcDept;
import com.xm.auth.domain.entity.TcRole;
import com.xm.auth.domain.entity.TcUser;
import com.xm.auth.domain.params.RoleUserExportExcel;
import com.xm.auth.domain.vo.DeptRoleRelVo;
import com.xm.auth.domain.vo.RoleRelDeptVo;
import com.xm.auth.domain.vo.RoleRelUserVo;
import com.xm.auth.mapper.TcRoleMapper;
import com.xm.auth.service.*;
import com.xm.core.params.ColumnProps;
import com.xm.module.core.params.QueryData;
import com.xm.util.auth.UserInfoUtil;
import com.xm.util.common.CommonUtil;
import com.xm.util.excel.ExcelUtils;
import com.xm.util.excel.params.DynamicExcelWithMerge;
import com.xm.util.id.SnowIdUtil;
import com.xm.util.valid.ValidationResult;
import com.xm.util.valid.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TcRoleServiceImpl implements TcRoleService {

    private final TcRoleMapper tcRoleMapper;

    private final TcDeptService deptService;

    private final TcRouterActionService routerActionService;

    private final TcUserRoleRelService userRoleRelService;

    private final TcRoleRouterRelService roleRouterRelService;

    private final TcDeptRoleRelService deptRoleRelService;

    private final TcUserDeptRelService userDeptRelService;

    @Override
    public List<TcRole> getRoleList() {
        LambdaQueryWrapper<TcRole> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(TcRole::getJudgeEnable,1);
        return tcRoleMapper.selectList(queryWrapper);
    }

    @Override
    public Page<TcRole> selectByPage(QueryData<TcRole> queryData) {
        queryData.getQueryParams().put("judgeEnable_$_eq",1);
        Page<TcRole> page=new Page<>(queryData.getCurrent(), queryData.getSize());
        return tcRoleMapper.selectPage(page, queryData.generateQueryWrapper());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deleteData(List<TcRole> tcRoleList) {
        List<String> idList=tcRoleList.stream().map(TcRole::getId).filter(StrUtil::isNotBlank).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(idList)) {
            //删除角色主表
            LambdaQueryWrapper<TcRole> tcRoleLambdaQueryWrapper=new LambdaQueryWrapper<>();
            tcRoleLambdaQueryWrapper.in(TcRole::getId,idList);
            tcRoleMapper.delete(tcRoleLambdaQueryWrapper);

            //删除路由角色表
            roleRouterRelService.deleteByRoleIdList(idList);
            //删除角色路由操作关联表
            routerActionService.deleteRouterActionRelByRoleIdList(idList);
            //删除角色用户关联表
            userRoleRelService.deleteRelByRoleIdList(idList);
            //删除部门角色关联表
            deptRoleRelService.deleteRelByRoleIdList(idList);
        }
        return "操作成功";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveOrUpdateData(List<TcRole> tcRoleList) {
        for (int i = 0; i < tcRoleList.size(); i++) {
            TcRole tcRole=tcRoleList.get(i);
            ValidationResult validationResult= ValidationUtils.validateEntityWithResultIgnore(tcRole, Arrays.asList("id","judgeEnable"));
            if (!validationResult.getIsLegal()){
                throw new CommonException(StrUtil.format("第{}行数据错误=>{}",(i+1),validationResult.getMsg()));
            }
            tcRole.setJudgeEnable(1);
            if (StrUtil.isBlank(tcRole.getId())){
                LambdaQueryWrapper<TcRole> roleLambdaQueryWrapper=new LambdaQueryWrapper<>();
                roleLambdaQueryWrapper.eq(TcRole::getRoleCode,tcRole.getRoleCode());
                TcRole dataBase = tcRoleMapper.selectOne(roleLambdaQueryWrapper);
                if (dataBase==null){
                    tcRole.setCreateDate(new Date());
                    tcRole.setId(SnowIdUtil.getSnowId());
                    tcRoleMapper.insert(tcRole);
                }else {
                    tcRole.setId(dataBase.getId());
                    tcRole.setUpdateDate(new Date());
                    tcRoleMapper.updateById(tcRole);
                }
            }else {
                tcRole.setUpdateDate(new Date());
                tcRoleMapper.updateById(tcRole);
            }
        }
        return "操作成功";
    }

    @Override
    public Page<RoleRelUserVo> selectUserPageByRoleId(String roleId, QueryData<RoleRelUserVo> queryData) {
        Page<RoleRelUserVo> page=new Page<>(queryData.getCurrent(), queryData.getSize());
        QueryWrapper<RoleRelUserVo> wrapper = queryData.generateQueryWrapperDisUnderlineCase();
        List<RoleRelUserVo> records = tcRoleMapper.selectUserByRoleId(roleId, wrapper, page);
        page.setRecords(records);
        return page;
    }

    @Override
    public Page<RoleRelDeptVo> selectDeptPageByRoleId(String roleId, QueryData<RoleRelDeptVo> queryData) {
        Page<RoleRelDeptVo> page=new Page<>(queryData.getCurrent(), queryData.getSize());
        QueryWrapper<RoleRelDeptVo> wrapper = queryData.generateQueryWrapperDisUnderlineCase();
        List<RoleRelDeptVo> records = tcRoleMapper.selectDeptByRoleId(roleId, wrapper, page);
        page.setRecords(records);
        return page;
    }

    @Override
    public void exportRoleUsersExcel(RoleUserExportExcel exportExcel, HttpServletResponse response) {
        try {
            QueryData<RoleRelUserVo> queryData = exportExcel.getQueryData();
            List<ColumnProps> columnPropsList = exportExcel.getColumnPropsList();
            String roleId = exportExcel.getRoleId();
            QueryWrapper<RoleRelUserVo> wrapper = queryData.generateQueryWrapperDisUnderlineCase();
            List<RoleRelUserVo> records = tcRoleMapper.selectUserByRoleId(roleId, wrapper, null);
            DynamicExcelWithMerge<Object> dynamicExcelWithMerge=new DynamicExcelWithMerge<>();
            dynamicExcelWithMerge.setRowColumnSpanMap(new HashMap<>());
            dynamicExcelWithMerge.setMainTableData(CommonUtil.toMapList(records));
            dynamicExcelWithMerge.setMainColumns(columnPropsList);
            Workbook workbook = ExcelUtils.exportDynamicDataWithMergeToExcel(dynamicExcelWithMerge);
            ExcelUtils.exportExcel(workbook,response);
        } catch (Exception e) {
            String msg=StrUtil.format("导出excel失败->{}", ExceptionUtil.stacktraceToString(e));
            log.error(msg);
            throw new CommonException(msg);
        }
    }

    @Override
    @DSTransactional(rollbackFor = Exception.class)
    public String allocateRoleToDept(String deptId, List<String> roleIdList) {
        return deptRoleRelService.saveDeptRoleRel(new DeptRoleRelVo(deptId,roleIdList));
    }

    @Override
    @DSTransactional(rollbackFor = Exception.class)
    public String allocateRoleToDeptUser(String deptId, List<String> roleIdList) {
        if (CollectionUtil.isEmpty(roleIdList)){
            return "角色为空";
        }
        List<TcDept> allDeptWithChild = deptService.getAllDeptWithChild(Collections.singletonList(deptId));
        if (CollectionUtil.isNotEmpty(allDeptWithChild)){
            List<String> deptIdList = allDeptWithChild.stream().map(TcDept::getId).toList();
            List<String> userIdListByDeptId = userDeptRelService.getUserIdListByDeptId(deptIdList);
            List<TcUser> userList = UserInfoUtil.getUserListByIdList(userIdListByDeptId);
            if (CollectionUtil.isNotEmpty(userList)){
                for (String roleId:roleIdList){
                    TcRole role = selectOne(roleId);
                    if (role==null){
                        continue;
                    }
                    List<String> userIdList = userList.stream().map(TcUser::getId).collect(Collectors.toList());
                    userRoleRelService.roleAddUser(roleId,userIdList);
                }
            }
        }
        return "操作成功";
    }


    @Override
    public TcRole selectOne(String id) {
        LambdaQueryWrapper<TcRole> roleLambdaQueryWrapper=new LambdaQueryWrapper<>();
        roleLambdaQueryWrapper.clear();
        roleLambdaQueryWrapper.eq(TcRole::getId,id).eq(TcRole::getJudgeEnable,1);
        return tcRoleMapper.selectOne(roleLambdaQueryWrapper);
    }


    @Override
    public List<TcRole> getRoleListByUser(List<String> userIdList) {
        List<String> roleIdListByUser = userRoleRelService.getRoleIdListByUser(userIdList);
        if (CollectionUtil.isEmpty(roleIdListByUser)){
            return new ArrayList<>();
        }else {
            if (CollectionUtil.isEmpty(roleIdListByUser)){
                return new ArrayList<>();
            }
            LambdaQueryWrapper<TcRole> lambdaQueryWrapper=new LambdaQueryWrapper<>();
            lambdaQueryWrapper.in(TcRole::getId,roleIdListByUser);
            return tcRoleMapper.selectList(lambdaQueryWrapper);
        }
    }

    @Override
    public List<TcRole> getDeptRoleListByUser(List<String> userIdList) {
        List<String> deptIdListByUserId = userDeptRelService.getDeptIdListByUserId(userIdList);
        List<TcDept> allDeptWithParentAndChild=new ArrayList<>();
        if (CollectionUtil.isNotEmpty(deptIdListByUserId)){
            allDeptWithParentAndChild = deptService.getAllDeptWithParentAndChild(deptIdListByUserId);
        }
        List<String> deptIdListWithParentAndChild = Optional.ofNullable(allDeptWithParentAndChild).orElse(new ArrayList<>())
                .stream().map(TcDept::getId).toList();
        return deptRoleRelService.getRoleListByDept(deptIdListWithParentAndChild);
    }
}
