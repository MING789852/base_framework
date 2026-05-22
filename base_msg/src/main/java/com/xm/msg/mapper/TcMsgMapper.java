package com.xm.msg.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.msg.domain.entity.TcMsg;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TcMsgMapper extends BaseMapper<TcMsg> {
    List<TcMsg> selectWithUserPage(Page<TcMsg> page,@Param("ew") Wrapper<TcMsg> wrapper);
}