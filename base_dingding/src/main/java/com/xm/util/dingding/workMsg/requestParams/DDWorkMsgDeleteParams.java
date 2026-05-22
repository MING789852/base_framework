package com.xm.util.dingding.workMsg.requestParams;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class DDWorkMsgDeleteParams {
    private String msg_task_id;
    private String agent_id;
}
