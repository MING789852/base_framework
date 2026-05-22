package com.xm.util.dingding.user.requestRes;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class DDContactUserRes {
    private String nick;
    private String avatarUrl;
    private String mobile;
    private String openId;
    private String unionId;
    private String email;
    private String stateCode;
}
