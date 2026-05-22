package com.xm.util.dingding.user.requestRes;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class DDUserAccessTokenRes {
    private String accessToken;
    private String refreshToken;
    private int expireIn;
    private String corpId;
}
