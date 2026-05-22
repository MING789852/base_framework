package com.xm.auth.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xm.auth.domain.entity.TcDept;
import com.xm.auth.domain.vo.TcDeptVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TcDeptMapper extends BaseMapper<TcDept> {
    List<TcDeptVo> selectByList(@Param("ew") Wrapper<TcDeptVo> queryWrapper);

    TcDeptVo findById(@Param("id") String id);

    //查询部门并带出部门所对应的子父部门
    List<TcDept> getAllDeptWithParentAndChild(@Param("ew") Wrapper<TcDept> wrapper);

    //查询部门并带出部门所对应的子部门
    List<TcDept> getAllDeptWithChild(@Param("ew") Wrapper<TcDept> wrapper);

    //查询部门并带出部门所对应的父部门
    List<TcDept> getAllDeptWithParent(@Param("ew") Wrapper<TcDept> wrapper);
}