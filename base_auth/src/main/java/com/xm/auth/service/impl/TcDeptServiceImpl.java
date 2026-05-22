package com.xm.auth.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xm.advice.exception.exception.CommonException;
import com.xm.auth.domain.entity.*;
import com.xm.auth.domain.vo.*;
import com.xm.auth.mapper.TcDeptMapper;
import com.xm.auth.service.*;
import com.xm.core.params.dictTree.DictTree;
import com.xm.module.core.params.QueryData;
import com.xm.util.auth.UserInfoUtil;
import com.xm.util.bean.SpringBeanUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TcDeptServiceImpl implements TcDeptService {

    private final TcDeptMapper tcDeptMapper;

    private final TcUserDeptRelService tcUserDeptRelService;

    private final TcDeptRoleRelService tcDeptRoleRelService;

    private final List<ExternalDeptService> externalDeptServiceList;

    @Override
    public String initDept() {
        if (CollectionUtil.isEmpty(externalDeptServiceList)){
            throw new CommonException("无配置部门初始化服务");
        }
        //先获取旧部门
        List<TcDept> oldDeptList = tcDeptMapper.selectList(new QueryWrapper<>());
        //初始化部门
        for (ExternalDeptService externalDeptService : externalDeptServiceList){
            externalDeptService.initDept();
        }
        //判断旧部门是否还存在
        if (CollectionUtil.isNotEmpty(oldDeptList)){
            List<TcDept> newDeptList = tcDeptMapper.selectList(new QueryWrapper<>());
            Map<String, TcDept> newDeptIdMap = Optional.ofNullable(newDeptList).
                    orElse(new ArrayList<>()).stream().collect(Collectors.toMap(TcDept::getId, Function.identity()));

            List<TcDept> deleteDeptList = new ArrayList<>();
            for (TcDept oldDept : oldDeptList){
                if (!newDeptIdMap.containsKey(oldDept.getId())){
                    deleteDeptList.add(oldDept);
                }
            }
            if (CollectionUtil.isNotEmpty(deleteDeptList)){
                List<String> deleteDeptIdList = deleteDeptList.stream().map(TcDept::getId).toList();
                //删除部门用户关联
                tcUserDeptRelService.delRelatedByDeptId(deleteDeptIdList);
                //删除部门角色关联
                tcDeptRoleRelService.deleteRelByDeptIdList(deleteDeptIdList);
            }
        }
        return "操作成功";
    }

    @Override
    public List<TcDeptVo> selectAllWithLevelByList(QueryData<TcDeptVo> queryData) {
        QueryWrapper<TcDeptVo> queryWrapper = queryData.generateQueryWrapper();
        queryWrapper.eq("level",1);
        TcDeptService beanByClass = SpringBeanUtil.getBeanByClass(TcDeptService.class);
        List<TcDeptVo> tcDeptVoList = beanByClass.selectAllByList(queryData);

        if (CollectionUtil.isNotEmpty(tcDeptVoList)) {
            for (TcDeptVo node : tcDeptVoList) {
                List<TcDeptVo> children=recursionFindChildren(node);
                if (CollectionUtil.isNotEmpty(children)){
                    node.setIsLeaf(false);
                    node.setChildren(children);
                }else {
                    node.setIsLeaf(true);
                }
            }
        }

        return tcDeptVoList;
    }

    @Override
    public List<TcDeptVo> selectAllByList(QueryData<TcDeptVo> queryData) {
        QueryWrapper<TcDeptVo> queryWrapper = queryData.getWrapper();
        queryWrapper.eq("judge_enable",1);
        return tcDeptMapper.selectByList(queryWrapper);
    }

    @Override
    public TcDeptVo selectOne(String id) {
        if (StrUtil.isBlank(id)){
            throw new CommonException("部门id不能为空");
        }
        QueryWrapper<TcDeptVo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("id",id);
        List<TcDeptVo> tcDeptVoList=tcDeptMapper.selectByList(queryWrapper);
        if (CollectionUtil.isNotEmpty(tcDeptVoList)){
            TcDeptVo tcDeptVo = tcDeptVoList.getFirst();
            List<TcDeptVo> children=recursionFindChildren(tcDeptVo);
            if (CollectionUtil.isNotEmpty(children)){
                tcDeptVo.setIsLeaf(false);
                tcDeptVo.setChildren(children);
            }else {
                tcDeptVo.setIsLeaf(true);
            }
            return tcDeptVo;
        }else {
            return null;
        }
    }

    @Override
    public DeptInfoVo findInfoByDeptId(String deptId) {
        DeptInfoVo  infoVo=new DeptInfoVo();
        List<DeptAndUserVo> deptAndUserVoList =new ArrayList<>();
        List<DeptAndRoleVo> deptAndRoleVoList = new ArrayList<>();
        infoVo.setDeptAndUserVoList(deptAndUserVoList);
        infoVo.setDeptAndRoleVoList(deptAndRoleVoList);

        LambdaQueryWrapper<TcDept> tcDeptLambdaQueryWrapper=new LambdaQueryWrapper<>();
        tcDeptLambdaQueryWrapper.eq(TcDept::getId,deptId);
        List<TcDept> allDeptWithChild = tcDeptMapper.getAllDeptWithChild(tcDeptLambdaQueryWrapper);
        //部门去重
        allDeptWithChild=Optional.ofNullable(allDeptWithChild)
                .orElse(new ArrayList<>()).stream()
                .collect(Collectors.toMap(TcDept::getId,Function.identity(),(k1,k2)->k1))
                .values().stream().toList();
        //查询部门以及子部门用户
        if (CollectionUtil.isNotEmpty(allDeptWithChild)){
            for (TcDept tcDept : allDeptWithChild){
                List<String> userIdListByDeptId = tcUserDeptRelService.getUserIdListByDeptId(Collections.singletonList(tcDept.getId()));
                if (CollectionUtil.isNotEmpty(userIdListByDeptId)){
                    List<TcUser> userList = UserInfoUtil.getUserListByIdList(userIdListByDeptId);
                    if (CollectionUtil.isNotEmpty(userList)){
                      for (TcUser user : userList){
                          DeptAndUserVo deptAndUserVo = new DeptAndUserVo();
                          deptAndUserVo.setUserId(user.getId());
                          deptAndUserVo.setUserName(user.getUsername());
                          deptAndUserVo.setNickName(user.getNickName());
                          deptAndUserVo.setDeptName(tcDept.getName());
                          deptAndUserVo.setDeptId(tcDept.getId());
                          deptAndUserVoList.add(deptAndUserVo);
                      }
                    }
                }
            }
        }

        //查询父子部门角色
        if (CollectionUtil.isNotEmpty(allDeptWithChild)){
            for (TcDept dept:allDeptWithChild){
                List<TcRole> roleListByDept = tcDeptRoleRelService.getRoleListByDept(Collections.singletonList(dept.getId()));
                if (CollectionUtil.isNotEmpty(roleListByDept)){
                    for (TcRole role : roleListByDept){
                        DeptAndRoleVo deptAndRoleVo = new DeptAndRoleVo();
                        deptAndRoleVo.setRoleId(role.getId());
                        deptAndRoleVo.setRoleName(role.getRoleName());
                        deptAndRoleVo.setRoleCode(role.getRoleCode());
                        deptAndRoleVo.setDeptName(dept.getName());
                        deptAndRoleVo.setDeptId(dept.getId());
                        deptAndRoleVoList.add(deptAndRoleVo);
                    }
                }
            }
        }
        return infoVo;
    }

    private List<TcDeptVo> recursionFindChildren(TcDeptVo parent){
        QueryWrapper<TcDeptVo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("parent_id",parent.getId());
        List<TcDeptVo> tcDeptVoList=tcDeptMapper.selectByList(queryWrapper);
        if (CollectionUtil.isNotEmpty(tcDeptVoList)){
            for (TcDeptVo node:tcDeptVoList){
                List<TcDeptVo> children=recursionFindChildren(node);
                if (CollectionUtil.isNotEmpty(children)){
                    node.setIsLeaf(false);
                    node.setChildren(children);
                }else {
                    node.setIsLeaf(true);
                }
            }
        }
        return tcDeptVoList;
    }


    @Override
    @DSTransactional(rollbackFor = Exception.class)
    public List<TcUser> createTcUserWithDeptId(List<String> deptIdList) {
        ExternalDeptService externalDeptService=SpringBeanUtil.getBeanByClass(ExternalDeptService.class);
        return externalDeptService.createTcUserWithDeptId(deptIdList);
    }

    @Override
    public List<TcDept> getAllDeptWithParentAndChild(List<String> deptIdList) {
        LambdaQueryWrapper<TcDept> wrapper=new LambdaQueryWrapper<>();
        wrapper.in(TcDept::getId,deptIdList);
        return tcDeptMapper.getAllDeptWithParentAndChild(wrapper);
    }

    @Override
    public List<TcDept> getAllDeptWithChild(List<String> deptIdList) {
        LambdaQueryWrapper<TcDept> wrapper=new LambdaQueryWrapper<>();
        wrapper.in(TcDept::getId,deptIdList);
        return tcDeptMapper.getAllDeptWithChild(wrapper);
    }

    @Override
    public List<TcRole> getDeptRoleByDeptId(String deptId) {
        if (StrUtil.isEmpty(deptId)){
            return new ArrayList<>();
        }
        List<TcRole> roleListByDept = tcDeptRoleRelService.getRoleListByDept(Collections.singletonList(deptId));
        return Optional.ofNullable(roleListByDept).orElse(new ArrayList<>());
    }

    @Override
    public String unRelDeptAndRole(String roleId, String deptId) {
        if (StrUtil.isBlank(roleId)){
            throw new CommonException("角色id为空");
        }
        if (StrUtil.isBlank(deptId)){
            throw new CommonException("部门id为空");
        }
        return tcDeptRoleRelService.deleteRelDeptAndRole(roleId,deptId);
    }

    @Override
    public List<DictTree> getDeptTree() {
        int level=1;
        List<TcDeptVo> tcDeptVos = selectAllByList(new QueryData<>());
        List<TcDeptVo> topDeptVoList = tcDeptVos.stream().filter(item -> level == item.getLevel()).collect(Collectors.toList());
        Map<String, List<TcDeptVo>> parentIdMapping = tcDeptVos.stream().collect(Collectors.groupingBy(TcDeptVo::getParentId));
        List<DictTree> deptDictTreeList=convertDeptToDictTreeRecursion(topDeptVoList,parentIdMapping);
        if (CollectionUtil.isEmpty(deptDictTreeList)){
            deptDictTreeList=new ArrayList<>();
        }
        return deptDictTreeList;
    }

    private List<DictTree> convertDeptToDictTreeRecursion(List<TcDeptVo> deptVoList,Map<String, List<TcDeptVo>> parentIdMapping){
        if (CollectionUtil.isEmpty(parentIdMapping)){
            return null;
        }
        if (CollectionUtil.isEmpty(deptVoList)){
            return null;
        }
        List<DictTree> dictTreeList=new ArrayList<>();
        for (TcDeptVo tcDeptVo:deptVoList){
            DictTree tree=new DictTree();
            tree.setLabel(tcDeptVo.getName());
            tree.setValue(tcDeptVo.getId());

            List<TcDeptVo> childrenDeptVoList=parentIdMapping.get(tcDeptVo.getId());
            if (CollectionUtil.isEmpty(childrenDeptVoList)){
                tree.setChildren(null);
                tree.setIsLeaf(true);
            }else {
                tree.setChildren(convertDeptToDictTreeRecursion(childrenDeptVoList,parentIdMapping));
                tree.setIsLeaf(false);
            }
            dictTreeList.add(tree);
        }
        return dictTreeList;
    }
}
