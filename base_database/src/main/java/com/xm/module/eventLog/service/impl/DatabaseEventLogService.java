package com.xm.module.eventLog.service.impl;

import com.xm.core.event.EventLogService;
import com.xm.module.eventLog.domain.entity.TcEventLog;
import com.xm.module.eventLog.mapper.TcEventLogMapper;
import com.xm.util.id.SnowIdUtil;
import com.xm.util.thread.ThreadUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseEventLogService implements EventLogService {

    private final TcEventLogMapper eventLogMapper;

    @Override
    public void saveEventLog(String eventGroup, String eventType, String eventMsg) {
        ThreadUtil.getExecutor().execute(()->{
            TcEventLog eventLog = new TcEventLog();
            eventLog.setId(SnowIdUtil.getSnowId());
            eventLog.setEventGroup(eventGroup);
            eventLog.setEventType(eventType);
            eventLog.setEventMsg(eventMsg);
            eventLog.setCreateDate(new Date());
            eventLogMapper.insert(eventLog);
        });
    }
}
