package com.xm.util.dingding.event.bpmsInstanceChange;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xm.util.dingding.event.DingDingEventHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BpmsInstanceChangeEventHandler implements DingDingEventHandler {

    private final List<ProcessCodeHandler> processCodeHandlerList;

    @Override
    public String getEventName() {
        return "bpms_instance_change";
    }

    @Override
    public void handle(JSONObject eventJson) {
        BpmsInstanceChangeEvent bean = JSONUtil.toBean(eventJson, BpmsInstanceChangeEvent.class);
        String processCode = bean.getProcessCode();
        ProcessCodeHandler processCodeHandler = processCodeHandlerList.stream().
                filter(item->processCode.equals(item.getProcessCode())).findFirst().orElse(null);
        if (processCodeHandler != null){
            log.info("【钉钉流程变更】【{}】流程->{}变更",getEventName(),processCodeHandler.getProcessName());
            processCodeHandler.handle(bean);
        }
    }

    @Override
    public void compensationHandle(JSONObject eventJson) {
        //todo 补偿操作
        log.info("【钉钉流程变更】补偿操作->{}",eventJson);
    }
}
