package com.xm.util.event;


import cn.hutool.core.collection.CollectionUtil;
import com.xm.core.event.EventLogService;
import com.xm.util.bean.SpringBeanUtil;

import java.util.List;

public class EventLogUtil {
    private final static List<EventLogService> eventLogServiceList;

    static {
        eventLogServiceList = SpringBeanUtil.getBeanListOfType(EventLogService.class);
    }

    public static void saveEventLog(String eventGroup,String eventType,String eventMsg){
        if (CollectionUtil.isNotEmpty(eventLogServiceList)){
            for (EventLogService eventLogService:eventLogServiceList){
                eventLogService.saveEventLog(eventGroup,eventType,eventMsg);
            }
        }
    }
}
