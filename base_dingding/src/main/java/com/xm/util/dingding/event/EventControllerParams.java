package com.xm.util.dingding.event;

import cn.hutool.core.util.StrUtil;
import com.xm.advice.exception.exception.CommonException;
import com.xm.util.dingding.event.enums.DingDingEventControllerActionType;
import lombok.Data;

@Data
public class EventControllerParams {

    private final String urlPath;
    private final String token;
    private final String aesKey;
    private final String corpId;
    private final DingDingEventControllerActionType actionType;

    public EventControllerParams(String urlPath,String token, String aesKey, String corpId,
                                 DingDingEventControllerActionType actionType){
        if (StrUtil.isBlank(urlPath)){
            throw new CommonException("urlPath不能为空");
        }
        if (StrUtil.isBlank(token)){
            throw new CommonException("token不能为空");
        }
        if (StrUtil.isBlank(aesKey)){
            throw new CommonException("aesKey不能为空");
        }
        if (StrUtil.isBlank(corpId)){
            throw new CommonException("corpId不能为空");
        }
        if (actionType == null){
            throw new CommonException("actionType不能为空");
        }
        this.urlPath = urlPath;
        this.token = token;
        this.aesKey = aesKey;
        this.corpId = corpId;
        this.actionType = actionType;
    }
}
