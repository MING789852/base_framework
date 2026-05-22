package com.xm.module.eventLog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xm.module.eventLog.domain.entity.TcEventLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TcEventLogMapper extends BaseMapper<TcEventLog> {
}