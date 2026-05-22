package com.xm.util.dingding.workMsg.requestRes;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class DDWorkMsgRes {
    private boolean result;

    //0 成功
    private String errcode;
    private String task_id;
    private String request_id;
    private String errmsg;
}
