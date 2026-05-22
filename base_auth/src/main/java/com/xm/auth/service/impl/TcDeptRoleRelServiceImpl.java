package com.xm.auth.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xm.advice.exception.exception.CommonException;
import com.xm.auth.domain.entity.*;
import com.xm.auth.domain.vo.DeptRoleRelVo;
import com.xm.auth.domain.vo.RoleRelDeptVo;
import com.xm.auth.mapper.TcDeptMapper;
import com.xm.auth.mapper.TcDeptRoleRelMapper;
import com.xm.auth.mapper.TcRoleMapper;
import com.xm.auth.service.TcDeptRoleRelService;
import com.xm.module.core.params.QueryData;
import com.xm.util.id.SnowIdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TcDeptRoleRelServiceImpl implements TcDeptRoleRelService {

    private final TcDeptRoleRelMapper deptRoleRelMapper;

    private final TcRoleMapper roleMapper;

    private final TcDeptMapper deptMapper;

    @Override
    public List<String> getDeptIdListByRole(List<String> roleIdList) {
        List<String> roleList=new ArrayList<>();
        if (CollectionUtil.isEmpty(roleIdList)){
            return roleList;
        }
        LambdaQueryWrapper<TcDeptRoleRel> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(TcDeptRoleRel::getJudgeEnable,1)
                .in(TcDeptRoleRel::getRoleId,roleIdList);
        List<TcDeptRoleRel> userRoleRelList=deptRoleRelMapper.selectList(lambdaQueryWrapper);
        if (CollectionUtil.isEmpty(userRoleRelList)){
            return new ArrayList<>();
        }
        return userRoleRelList.stream().map(TcDeptRoleRel::getDeptId).toList();
    }

    @Override
    public List<String> getRoleIdListByDept(List<String> deptIdList) {
        List<String> roleList=new ArrayList<>();
        if (CollectionUtil.isEmpty(deptIdList)){
            return roleList;
        }
        LambdaQueryWrapper<TcDeptRoleRel> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(TcDeptRoleRel::getJudgeEnable,1)
                .in(TcDeptRoleRel::getDeptId,deptIdList);
        List<TcDeptRoleRel> userRoleRelList=deptRoleRelMapper.selectList(lambdaQueryWrapper);
        if (CollectionUtil.isEmpty(userRoleRelList)){
            return new ArrayList<>();
        }
        return userRoleRelList.stream().map(TcDeptRoleRel::getRoleId).collect(Collectors.toList());
    }

    @Override
    public List<TcRole> getRoleListByDept(List<String> deptIdList) {
        List<String> roleIdList = getRoleIdListByDept(deptIdList);
        if (CollectionUtil.isEmpty(roleIdList)){
            return new ArrayList<>();
        }else {
            if (CollectionUtil.isEmpty(roleIdList)){
                return new ArrayList<>();
            }
            LambdaQueryWrapper<TcRole> lambdaQueryWrapper=new LambdaQueryWrapper<>();
            lambdaQueryWrapper.in(TcRole::getId,roleIdList);
            return roleMapper.selectList(lambdaQueryWrapper);
        }
    }

    @Override
    public String roleAddDept(String roleId, List<String> deptIdList) {
        if (StrUtil.isBlank(roleId)){
            throw new CommonException("角色不能为空");
        }
        if (CollectionUtil.isEmpty(deptIdList)){
            throw new CommonException("添加部门不能为空");
        }
        //先删除(防止重复关联)
        LambdaQueryWrapper<TcDeptRoleRel> roleRelLambdaQueryWrapper=new LambdaQueryWrapper<>();
        roleRelLambdaQueryWrapper
                .eq(TcDeptRoleRel::getRoleId,roleId)
                .in(TcDeptRoleRel::getDeptId,deptIdList);
        deptRoleRelMapper.delete(roleRelLambdaQueryWrapper);
        Date now=new Date();
        //再添加
        for (String deptId:deptIdList){
            TcDeptRoleRel tcUserRoleRel=new TcDeptRoleRel();
            tcUserRoleRel.setRoleId(roleId);
            tcUserRoleRel.setDeptId(deptId);
            tcUserRoleRel.setId(SnowIdUtil.getSnowId());
            tcUserRoleRel.setCreateDate(now);
            tcUserRoleRel.setJudgeEnable(1);
            deptRoleRelMapper.insert(tcUserRoleRel);
        }
        return "操作成功";
    }

    @Override
    public String saveDeptRoleRel(DeptRoleRelVo deptRoleRelVo) {
        String deptId = deptRoleRelVo.getDeptId();
        if (StrUtil.isBlank(deptId)){
            throw new CommonException("部门id为空");
        }
        TcDept dept = deptMapper.selectById(deptId);
        if (dept==null){
            throw new CommonException("部门数据为空");
        }
        List<String> roleIdList=deptRoleRelVo.getRoleIdList();
        //先删除所有关联
        Date now=new Date();
        LambdaQueryWrapper<TcDeptRoleRel> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.clear();
        lambdaQueryWrapper.eq(TcDeptRoleRel::getDeptId,dept.getId());
        deptRoleRelMapper.delete(lambdaQueryWrapper);

        //再关联
        if (CollectionUtil.isNotEmpty(roleIdList)){
            for (String roleId:roleIdList){
                TcDeptRoleRel rel=new TcDeptRoleRel();
                rel.setRoleId(roleId);
                rel.setDeptId(dept.getId());
                rel.setId(SnowIdUtil.getSnowId());
                rel.setCreateDate(now);
                rel.setJudgeEnable(1);
                deptRoleRelMapper.insert(rel);
            }
        }
        return "操作成功";
    }

    @Override
    public String deleteRelDeptAndRoleAll(String roleId, QueryData<RoleRelDeptVo> queryData) {
        QueryWrapper<RoleRelDeptVo> wrapper = queryData.generateQueryWrapperDisUnderlineCase();
        List<RoleRelDeptVo> userAndDeptVos = roleMapper.selectDeptByRoleId(roleId, wrapper,null);
        if (CollectionUtil.isNotEmpty(userAndDeptVos)){
            List<String> deptIdList = userAndDeptVos.stream().map(RoleRelDeptVo::getDeptId).collect(Collectors.toList());
            LambdaQueryWrapper<TcDeptRoleRel> userRoleRelLambdaQueryWrapper=new LambdaQueryWrapper<>();
            userRoleRelLambdaQueryWrapper.eq(TcDeptRoleRel::getRoleId,roleId).in(TcDeptRoleRel::getDeptId,deptIdList);
            deptRoleRelMapper.delete(userRoleRelLambdaQueryWrapper);
        }
        return "操作成功";
    }

    @Override
    public String deleteRelDeptAndRole(String roleId, String deptId) {
        if (StrUtil.isBlank(roleId)){
            throw new CommonException("角色id为空");
        }
        if (StrUtil.isBlank(deptId)){
            throw new CommonException("部门id为空");
        }
        LambdaQueryWrapper<TcDeptRoleRel> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(TcDeptRoleRel::getRoleId,roleId).eq(TcDeptRoleRel::getDeptId,deptId);
        deptRoleRelMapper.delete(lambdaQueryWrapper);
        return "操作成功";
    }

    @Override
    public void deleteRelByRoleIdList(List<String> roleIdList) {
        if (CollectionUtil.isEmpty(roleIdList)){
            return;
        }
        LambdaQueryWrapper<TcDeptRoleRel> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(TcDeptRoleRel::getRoleId,roleIdList);
        deptRoleRelMapper.delete(lambdaQueryWrapper);
    }

    @Override
    public void deleteRelByDeptIdList(List<String> deptIdList) {
        if (CollectionUtil.isEmpty(deptIdList)){
            return;
        }
        LambdaQueryWrapper<TcDeptRoleRel> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(TcDeptRoleRel::getDeptId,deptIdList);
        deptRoleRelMapper.delete(lambdaQueryWrapper);
    }
}
