package com.xm.util.dingding.event.userChange;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class UserLeaveEvent {
    private String eventType;
    private long eventTime;
    private String corpId;
    private String bizId;
    private String eventId;
    private String timeStamp;
    private List<String> userId;
}
