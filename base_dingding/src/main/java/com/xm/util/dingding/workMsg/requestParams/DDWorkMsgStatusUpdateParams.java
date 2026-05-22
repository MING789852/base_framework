package com.xm.util.dingding.workMsg.requestParams;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class DDWorkMsgStatusUpdateParams {
    private String agent_id;
    private String status_value;
    private String status_bg;
    private String task_id;
}
