package com.xm.util.dingding.event;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.xm.advice.exception.exception.CommonException;
import com.xm.util.bean.SpringBeanUtil;
import com.xm.util.dingding.event.enums.DDEventRabbitMqEnum;
import com.xm.util.dingding.event.enums.DingDingEventControllerActionType;
import com.xm.util.dingding.event.listener.DDEventRabbitMqActionListener;
import com.xm.util.rabbitmq.RabbitMqExecutor;
import com.xm.util.rabbitmq.RabbitMqRegister;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

@Slf4j
@Component
public class DingDingEventManager{

    private static final ConcurrentHashMap<String,DingDingEventHandler> dingDingEventHandlerMap = new ConcurrentHashMap<>();
    private static final LinkedBlockingQueue<EventControllerParams> eventQueue = new LinkedBlockingQueue<>();

    public static void registerEvent(DingDingEventHandler dingDingEventHandler) {
        String eventName = dingDingEventHandler.getEventName();
        if (dingDingEventHandlerMap.containsKey(eventName)){
            String errorMsg = StrUtil.format("eventName->{}已存在", eventName);
            throw new CommonException(errorMsg);
        }
        dingDingEventHandlerMap.put(eventName, dingDingEventHandler);
        log.info("注册钉钉事件成功->{}", eventName);
    }

    public static void handleEvent(String eventName, JSONObject eventJson) {
        DingDingEventHandler dingDingEventHandler = dingDingEventHandlerMap.get(eventName);
        if (dingDingEventHandler != null) {
            dingDingEventHandler.handle(eventJson);
        }
    }

    public static void compensateHandleEvent(String eventName, JSONObject eventJson) {
        DingDingEventHandler dingDingEventHandler = dingDingEventHandlerMap.get(eventName);
        if (dingDingEventHandler != null) {
            dingDingEventHandler.compensationHandle(eventJson);
        }
    }

    public static String getEventRoutingKey(String corpId,String eventType){
        return corpId+"."+eventType;
    }

    public static String getEventQueueName(String corpId,String eventType){
        return DDEventRabbitMqEnum.dingding_event_queue.name()+"."+corpId+"."+eventType;
    }


    /*
    * corpId传应用的Client ID (原 AppKey 和 SuiteKey)
     */
    public static void registerEventController(EventControllerParams params){
        try {
            eventQueue.put(params);
        }catch (Exception e){
            String errorMsg = StrUtil.format("注册钉钉事件controller失败->{}", ExceptionUtil.stacktraceToString(e));
            log.error(errorMsg);
            throw new CommonException(errorMsg);
        }
    }


    @EventListener(ApplicationReadyEvent.class) // 所有 Bean 完全就绪后触发
    public void onApplicationReady() {
        new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    EventControllerParams params = eventQueue.take(); // 阻塞
                    String token = params.getToken();
                    String aesKey = params.getAesKey();
                    String corpId = params.getCorpId();
                    String urlPath = params.getUrlPath();
                    DingDingEventControllerActionType actionType = params.getActionType();
                    Class<DingDingEventController> dingDingEventControllerClass = DingDingEventController.class;
                    DingDingEventController dingDingEventController = new DingDingEventController(token, aesKey, corpId,actionType);
                    //注册事件处理
                    List<DingDingEventHandler> eventHandlerList=SpringBeanUtil.getBeanListOfType(DingDingEventHandler.class);
                    if (CollectionUtil.isNotEmpty(eventHandlerList)){
                        for (DingDingEventHandler eventHandler : eventHandlerList) {
                            DingDingEventManager.registerEvent(eventHandler);
                            //如果是消息队列方式，创建消息队列
                            if (actionType == DingDingEventControllerActionType.rabbitmq){
                                RabbitMqExecutor.addListener(new RabbitMqRegister(
                                        getEventQueueName(corpId, eventHandler.getEventName()),
                                        DDEventRabbitMqEnum.dingding_event_exchange.name(),
                                        getEventRoutingKey(corpId, eventHandler.getEventName()),
                                        new DDEventRabbitMqActionListener()));
                            }
                        }
                    }
                    // 获取接口方法
                    Method method = dingDingEventControllerClass.getMethod(
                            "eventCallBack",
                            String.class, String.class, String.class, JSONObject.class);
                    SpringBeanUtil.registerControllerMapping(RequestMethod.POST,urlPath, dingDingEventController,method);
                }catch (Exception e){
                    String errorMsg = StrUtil.format("注册钉钉事件controller失败->{}", ExceptionUtil.stacktraceToString(e));
                    log.error(errorMsg);
                    throw new CommonException(errorMsg);
                }
            }
        }).start();
    }
}
