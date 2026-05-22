package com.xm.util.dingding.workMsg;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.xm.advice.exception.exception.CommonException;
import com.xm.configuration.dingding.DingdingProperty;
import com.xm.util.dingding.DingDingUtil;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgDeleteParams;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgParam;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgStatusUpdateParams;
import com.xm.util.dingding.workMsg.requestRes.DDWorkMsgDeleteRes;
import com.xm.util.dingding.workMsg.requestRes.DDWorkMsgRes;
import com.xm.util.dingding.workMsg.requestRes.DDWorkMsgStatusUpdateRes;
import com.xm.util.http.HttpUtils;
import com.xm.util.http.enums.HttpMethodEnum;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DingDingWorkMsgUtil {

    /**
     * 发送工作通知
     */
    public static DDWorkMsgRes sendMsg(DDWorkMsgParam param){
        DingdingProperty dingdingProperty = DingDingUtil.getCurrentDingdingProperty();
        param.setAgent_id(dingdingProperty.getAgentId());
        String url = StrUtil.format("https://oapi.dingtalk.com/topapi/message/corpconversation/asyncsend_v2?access_token={}", DingDingUtil.getAccessToken());
        String resStr= HttpUtils.doJsonRequestReturnString(url, HttpMethodEnum.POST, null, JSONUtil.toJsonStr(param));
        DDWorkMsgRes res=JSONUtil.toBean(resStr, DDWorkMsgRes.class);
        String errcode=res.getErrcode();
        res.setResult("0".equals(errcode));
        return res;
    }

    public static DDWorkMsgStatusUpdateRes updateMsgStatus(DDWorkMsgStatusUpdateParams param){
        DingdingProperty dingdingProperty = DingDingUtil.getCurrentDingdingProperty();
        param.setAgent_id(dingdingProperty.getAgentId());
        String url = StrUtil.format("https://oapi.dingtalk.com/topapi/message/corpconversation/status_bar/update?access_token={}", DingDingUtil.getAccessToken());
        String resStr= HttpUtils.doJsonRequestReturnString(url, HttpMethodEnum.POST, null, JSONUtil.toJsonStr(param));
        DDWorkMsgStatusUpdateRes res=JSONUtil.toBean(resStr, DDWorkMsgStatusUpdateRes.class);
        int errcode=res.getErrcode();
        if (errcode==0){
            return res;
        }else {
            throw new CommonException(StrUtil.format("【更新工作通知消息状态失败】{}",res));
        }
    }

    public static DDWorkMsgDeleteRes deleteMsg(DDWorkMsgDeleteParams params){
        DingdingProperty dingdingProperty = DingDingUtil.getCurrentDingdingProperty();
        params.setAgent_id(dingdingProperty.getAgentId());
        String url = StrUtil.format("https://oapi.dingtalk.com/topapi/message/corpconversation/recall?access_token={}", DingDingUtil.getAccessToken());
        String resStr= HttpUtils.doJsonRequestReturnString(url, HttpMethodEnum.POST, null, JSONUtil.toJsonStr(params));
        DDWorkMsgDeleteRes res=JSONUtil.toBean(resStr, DDWorkMsgDeleteRes.class);
        int errcode=res.getErrcode();
        if (errcode==0){
            log.info("【删除工作通知消息成功】{}",res);
            return res;
        }else {
            log.error("【删除工作通知消息失败】{}",res);
            return res;
        }
    }
}
