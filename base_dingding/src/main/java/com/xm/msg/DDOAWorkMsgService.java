package com.xm.msg;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.xm.advice.exception.exception.CommonException;
import com.xm.core.msg.MsgSaveService;
import com.xm.core.msg.MsgService;
import com.xm.core.msg.consts.MsgTypeConst;
import com.xm.core.msg.params.ErrorSendResult;
import com.xm.core.msg.params.JumpUrlParam;
import com.xm.core.msg.params.Msg;
import com.xm.core.msg.params.MsgSendResult;
import com.xm.util.dingding.jumpUrl.DingDingJumpUrlUtil;
import com.xm.util.dingding.jumpUrl.params.DDJumpUrlParamGenerate;
import com.xm.util.dingding.workMsg.DingDingWorkMsgUtil;
import com.xm.util.dingding.workMsg.enums.DDOAWorkMsgStatus;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgDeleteParams;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgParam;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgParam.*;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgParam.MsgDTO.*;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgParam.MsgDTO.OaDTO.*;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgParam.MsgDTO.OaDTO.BodyDTO.*;
import com.xm.util.dingding.workMsg.requestParams.DDWorkMsgStatusUpdateParams;
import com.xm.util.dingding.workMsg.requestRes.DDWorkMsgRes;
import com.xm.util.dingding.workMsg.requestRes.DDWorkMsgStatusUpdateRes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service(MsgTypeConst.ddOAWorkMsg)
@Slf4j
@RequiredArgsConstructor
public class DDOAWorkMsgService implements MsgService {

    private final MsgSaveService msgSaveService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MsgSendResult createOrUpdateMsg(List<Msg> msgList) {
        MsgSendResult result = new MsgSendResult();
        if (CollectionUtil.isEmpty(msgList)){
            return result;
        }
        for (Msg msg:msgList){
            List<String> userIdList = msg.getToUserIdList();
            if (CollectionUtil.isEmpty(userIdList)){
                throw new CommonException("【钉钉OA工作通知消息】用户为空，无法创建或更新");
            }
            String subject = msg.getTitle();
            String content = msg.getContent();
            String businessType = msg.getBusinessType();
            String businessKey = msg.getBusinessKey();
            boolean done = msg.isJudgeFinish();
            Map<String, Object> otherMap = msg.getOtherMap();
            String creatorId = msg.getCreatorId();
            JumpUrlParam jumpUrlParam = msg.getJumpUrlParam();
            String jumpUrl=null;
            if (jumpUrlParam!=null){
                jumpUrl = jumpUrlParam.generate(DDJumpUrlParamGenerate.class);
                jumpUrl = DingDingJumpUrlUtil.getJumpDDWorkbenchUrl(jumpUrl);
            }
            DDWorkMsgParam params = new DDWorkMsgParam();
            params.setTo_all_user(false);
            params.setUserid_list(String.join(",",userIdList));
            MsgDTO msgDTO = new MsgDTO();
            msgDTO.setMsgtype("oa");
            OaDTO oaDTO=new OaDTO();
            HeadDTO headDTO=new HeadDTO();
            headDTO.setText(subject);
            headDTO.setBgcolor("FF0000FF");
            oaDTO.setHead(headDTO);
            BodyDTO bodyDTO=new BodyDTO();
            bodyDTO.setContent(content);
            List<FormDTO> formDTOList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(otherMap)){
                for (Map.Entry<String,Object> entry:otherMap.entrySet()){
                    FormDTO formDTO=new FormDTO();
                    formDTO.setKey(entry.getKey()+": ");
                    formDTO.setValue(Optional.ofNullable(entry.getValue()).map(Object::toString).orElse(""));
                    formDTOList.add(formDTO);
                }
            }
            bodyDTO.setForm(formDTOList);
            bodyDTO.setTitle(subject);
            oaDTO.setBody(bodyDTO);
            oaDTO.setPc_message_url(jumpUrl);
            StatusBarDTO statusBarDTO=new StatusBarDTO();
            statusBarDTO.setStatus_value(done?DDOAWorkMsgStatus.STATUS_FINISH.getValue():DDOAWorkMsgStatus.STATUS_UN_FINISH.getValue());
            statusBarDTO.setStatus_bg(done?DDOAWorkMsgStatus.STATUS_FINISH.getColor():DDOAWorkMsgStatus.STATUS_UN_FINISH.getColor());
            oaDTO.setStatus_bar(statusBarDTO);
            msgDTO.setOa(oaDTO);
            params.setMsg(msgDTO);

            DDWorkMsgRes ddWorkMsgRes = DingDingWorkMsgUtil.sendMsg(params);
            if (ddWorkMsgRes.isResult()){
                Msg temp=Msg.builder()
                        .id(ddWorkMsgRes.getRequest_id())
                        .businessType(businessType)
                        .businessKey(businessKey)
                        .type(getMsgType())
                        .title(subject)
                        .content(content)
                        .info(JSONUtil.toJsonStr(ddWorkMsgRes))
                        .judgeFinish(false)
                        .toUserIdList(userIdList).build();
                msgSaveService.saveMsg(temp);
                //添加成功结果返回
                result.addSuccessSendMsg(temp);
            }else {
                //添加失败结果返回
                result.addFailSendMsg(msg, new ErrorSendResult(ddWorkMsgRes.getErrcode(), ddWorkMsgRes.getErrmsg(),null));
            }
        }
        return result;
    }

    private void deleteMsg(Msg msg) {
        DDWorkMsgRes bean = JSONUtil.toBean(msg.getInfo(), DDWorkMsgRes.class);
        DDWorkMsgDeleteParams params = new DDWorkMsgDeleteParams();
        params.setMsg_task_id(bean.getTask_id());
        DingDingWorkMsgUtil.deleteMsg(params);
        msgSaveService.deleteMsg(msg.getId());
    }

    @Override
    public boolean deleteMsgList(String businessType, String businessKey) {
        List<Msg> msgList = msgSaveService.getMsgList(businessType, businessKey,getMsgType());
        if (CollectionUtil.isNotEmpty(msgList)){
            for (Msg msg:msgList){
                deleteMsg(msg);
            }
        }
        return true;
    }

    @Override
    public boolean deleteMsg(String businessType, String businessKey, String userId) {
        Msg msg=msgSaveService.getMsg(businessType,businessKey,getMsgType(),userId);
        if (msg!=null){
            deleteMsg(msg);
        }
        return true;
    }

    private void finishMsg(Msg msg) {
        DDWorkMsgRes info= JSONUtil.toBean(msg.getInfo(), DDWorkMsgRes.class);
        if (info!=null){
            DDWorkMsgStatusUpdateParams param=new DDWorkMsgStatusUpdateParams();
            param.setStatus_value(DDOAWorkMsgStatus.STATUS_FINISH.getValue());
            param.setStatus_bg(DDOAWorkMsgStatus.STATUS_FINISH.getColor());
            param.setTask_id(info.getTask_id());
            DDWorkMsgStatusUpdateRes res = DingDingWorkMsgUtil.updateMsgStatus(param);
            log.info("【钉钉OA工作通知消息】完结待办成功->{}", JSONUtil.toJsonStr(res));
            msg.setJudgeFinish(true);
            msg.setType(getMsgType());
            msgSaveService.saveMsg(msg);
        }
    }

    @Override
    public boolean finishMsgList(String businessType, String businessKey) {
        List<Msg> msgList = msgSaveService.getMsgList(businessType, businessKey,getMsgType());
        if (CollectionUtil.isNotEmpty(msgList)){
            for (Msg msg:msgList){
                finishMsg(msg);
            }
        }
        return true;
    }

    @Override
    public boolean finishMsg(String businessType, String businessKey, String userId) {
        Msg msg=msgSaveService.getMsg(businessType,businessKey,getMsgType(),userId);
        if (msg!=null){
            finishMsg(msg);
        }
        return true;
    }

    @Override
    public String getMsgType() {
        return MsgTypeConst.ddOAWorkMsg;
    }
}
