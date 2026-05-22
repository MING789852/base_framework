package com.xm.core.event;

public interface EventLogService {
    void saveEventLog(String eventGroup,String eventType,String eventMsg);
}
