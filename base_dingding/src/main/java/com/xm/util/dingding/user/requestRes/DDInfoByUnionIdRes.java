package com.xm.util.dingding.user.requestRes;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class DDInfoByUnionIdRes {

    private String errcode;
    private String errmsg;
    private ResultDTO result;
    private String request_id;

    @NoArgsConstructor
    @Data
    public static class ResultDTO {
        private String contact_type;
        private String userid;
    }
}
