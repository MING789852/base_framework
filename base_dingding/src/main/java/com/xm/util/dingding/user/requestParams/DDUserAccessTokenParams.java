package com.xm.util.dingding.user.requestParams;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class DDUserAccessTokenParams {
    //企业内部应用传应用的AppKey
    //第三方企业应用传应用的SuiteKey
    //第三方个人应用传应用的AppId
    private String clientId;
    //企业内部应用传应用的AppSecret
    //第三方企业应用传应用的SuiteSecret
    //第三方个人应用传应用的AppSecret
    private String clientSecret;
    //OAuth 2.0 临时授权码，第三方企业应用需要接入统一授权套件/获取登录用户的访问凭证，获取临时授权码authCode。
    private String code;
    //OAuth 2.0 刷新令牌，从上一次接口返回结果中获取。有效期为 30 天。
    private String refreshToken;
    //如果使用授权码换token：传authorization_code，此时必须填写code参数。
    //使用刷新 token 换新 token：传refresh_token，此时必须填写refreshToken参数。
    private String grantType;
}
