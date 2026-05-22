package com.xm.auth.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xm.auth.domain.entity.TcUserDeptRel;
import com.xm.auth.mapper.TcUserDeptRelMapper;
import com.xm.auth.service.TcUserDeptRelService;
import com.xm.util.id.SnowIdUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor
@Service
public class TcUserDeptRelServiceImpl implements TcUserDeptRelService {

    private final TcUserDeptRelMapper userDeptRelMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void relatedDepartments(String userId, List<String> deptIdList) {
        if (CollectionUtil.isEmpty(deptIdList)||StrUtil.isBlank(userId)){
            return;
        }
        //关联部门
        if (CollectionUtil.isNotEmpty(deptIdList)){
            for (String deptId:deptIdList){
                //先删除
                delRelatedByUserId(Collections.singletonList(userId));
                //再关联
                TcUserDeptRel tcUserDeptRel=new TcUserDeptRel();
                tcUserDeptRel.setId(SnowIdUtil.getSnowId());
                tcUserDeptRel.setDeptId(deptId);
                tcUserDeptRel.setUserId(userId);
                tcUserDeptRel.setCreateUser("system");
                userDeptRelMapper.insert(tcUserDeptRel);
            }
        }
    }

    @Override
    public void delRelatedByUserId(List<String> userIdList) {
        LambdaQueryWrapper<TcUserDeptRel> tcUserDeptRelLambdaQueryWrapper=new LambdaQueryWrapper<>();
        tcUserDeptRelLambdaQueryWrapper.in(TcUserDeptRel::getUserId,userIdList);
        userDeptRelMapper.delete(tcUserDeptRelLambdaQueryWrapper);
    }

    @Override
    public void delRelatedByDeptId(List<String> deptIdList) {
        LambdaQueryWrapper<TcUserDeptRel> tcUserDeptRelLambdaQueryWrapper=new LambdaQueryWrapper<>();
        tcUserDeptRelLambdaQueryWrapper.in(TcUserDeptRel::getDeptId,deptIdList);
        userDeptRelMapper.delete(tcUserDeptRelLambdaQueryWrapper);
    }

    @Override
    public List<String> getUserIdListByDeptId(List<String> deptIdList) {
        if (CollectionUtil.isEmpty(deptIdList)){
            return new ArrayList<>();
        }
        LambdaQueryWrapper<TcUserDeptRel> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.clear();
        lambdaQueryWrapper.in(TcUserDeptRel::getDeptId,deptIdList)
                .eq(TcUserDeptRel::getJudgeEnable,1);
        List<TcUserDeptRel> tcUserDeptRels = userDeptRelMapper.selectList(lambdaQueryWrapper);
        if (CollectionUtil.isEmpty(tcUserDeptRels)){
            return new ArrayList<>();
        }
        return tcUserDeptRels.stream().map(TcUserDeptRel::getUserId).toList();
    }

    @Override
    public List<String> getDeptIdListByUserId(List<String> userIdList) {
        if (CollectionUtil.isEmpty(userIdList)){
            return new ArrayList<>();
        }
        LambdaQueryWrapper<TcUserDeptRel> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.clear();
        lambdaQueryWrapper.in(TcUserDeptRel::getUserId,userIdList)
                .eq(TcUserDeptRel::getJudgeEnable,1);
        List<TcUserDeptRel> tcUserDeptRels = userDeptRelMapper.selectList(lambdaQueryWrapper);
        if (CollectionUtil.isEmpty(tcUserDeptRels)){
            return new ArrayList<>();
        }
        return tcUserDeptRels.stream().map(TcUserDeptRel::getDeptId).toList();
    }

}
