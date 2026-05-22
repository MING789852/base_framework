package com.xm.flowable.listener;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.xm.core.enums.MsgActionTypeEnum;
import com.xm.core.msg.consts.MsgTypeConst;
import com.xm.core.msg.params.JumpUrlParam;
import com.xm.flowable.domain.params.CallBackOtherParams;
import com.xm.flowable.domain.params.FlowableMeta;
import com.xm.flowable.domain.res.FlowableMsgCreate;
import com.xm.flowable.domain.vo.ProcessInstanceVo;
import com.xm.flowable.domain.vo.TaskInfoVo;
import com.xm.flowable.enums.TaskStatusEnum;
import com.xm.util.id.SnowIdUtil;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FlowableTestTipListener implements FlowableTaskListener {
    @Override
    public void execute(ProcessInstanceVo processInstance, List<String> currentApproveUserIdList, TaskInfoVo taskInfoVo, TaskStatusEnum taskStatusEnum, boolean isFinish, CallBackOtherParams params) {

    }

    @Override
    public List<FlowableMsgCreate> getMsglist(ProcessInstanceVo processInstance, List<String> currentApproveUserIdList, TaskInfoVo taskInfoVo, TaskStatusEnum taskStatusEnum, boolean isFinish, CallBackOtherParams params) {
        JumpUrlParam jumpUrlParam=new JumpUrlParam();
        jumpUrlParam.setMsgActionTypeEnum(MsgActionTypeEnum.outDirectLink);
        jumpUrlParam.setOutDirectLink("https://www.baidu.com/");

        //待办消息
        FlowableMsgCreate taskTip=new FlowableMsgCreate();
        Date now=new Date();
        taskTip.setTitle(DateUtil.formatDate(now) +"测试流程审批提醒");
        Map<String,Object> otherMap=new LinkedHashMap<>();
        otherMap.put("测试1",Math.random());
        otherMap.put("测试2",now);
        otherMap.put("测试3",SnowIdUtil.getSnowId());
        otherMap.put("测试4",Math.E);
        taskTip.setOtherMap(otherMap);
        taskTip.setJumpUrlParam(jumpUrlParam);
        taskTip.setMsgTypeList(Arrays.asList(MsgTypeConst.ddTaskTip,MsgTypeConst.ddOAWorkMsg));
        taskTip.setUserIdList(currentApproveUserIdList);
        return Collections.singletonList(taskTip);
    }

    @Override
    public List<FlowableMsgCreate> getCcMsglist(DelegateExecution delegateExecution, String category, List<String> ccUserList) {
        JumpUrlParam jumpUrlParam=new JumpUrlParam();
        jumpUrlParam.setMsgActionTypeEnum(MsgActionTypeEnum.outDirectLink);
        jumpUrlParam.setOutDirectLink("https://www.baidu.com/");

        //机器人消息
        FlowableMsgCreate robotMsg=new FlowableMsgCreate();
        robotMsg.setTitle("测试抄送提醒");
        robotMsg.setContent(StrUtil.format("测试抄送提醒,category->{}",category));
        robotMsg.setJumpUrlParam(jumpUrlParam);
        robotMsg.setMsgTypeList(Collections.singletonList(MsgTypeConst.ddRobotMsg));
        robotMsg.setUserIdList(ccUserList);
        return Collections.singletonList(robotMsg);
    }

    @Override
    public List<FlowableMeta> getMeta() {
        return Collections.emptyList();
    }
}
