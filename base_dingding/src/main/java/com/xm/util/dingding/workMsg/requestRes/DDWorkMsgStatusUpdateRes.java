package com.xm.util.dingding.workMsg.requestRes;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class DDWorkMsgStatusUpdateRes {
    private String request_id;
    //0：成功
    private int errcode;
    private String errmsg;
}
