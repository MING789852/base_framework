package com.xm.util.rabbitmq;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import com.xm.advice.exception.exception.CommonException;
import com.xm.core.rabbitmq.RabbitMqMsg;
import com.xm.core.rabbitmq.RabbitMqService;
import com.xm.util.bean.SpringBeanUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.LinkedBlockingQueue;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMqExecutor {

    private static final LinkedBlockingQueue<RabbitMqRegister> registerQueue = new LinkedBlockingQueue<>();

    public static void addListener(RabbitMqRegister rabbitMqRegister){
        try {
            registerQueue.put(rabbitMqRegister);
        }catch (Exception e){
            String errorMsg = StrUtil.format("添加RabbitMq Listener失败->{}", ExceptionUtil.stacktraceToString(e));
            log.error(errorMsg);
            throw new CommonException(errorMsg);
        }
    }

    public static void deleteListener(String queueName, String exchangeName, String routingKey){
        RabbitMqService rabbitMqService = SpringBeanUtil.getBeanByClass(RabbitMqService.class);
        if (rabbitMqService==null){
            return;
        }
        rabbitMqService.deleteListener(queueName, exchangeName, routingKey);
    }

    public static void convertAndSend(String exchangeName, String routingKey, RabbitMqMsg<?> msg){
        RabbitMqService rabbitMqService = SpringBeanUtil.getBeanByClass(RabbitMqService.class);
        if (rabbitMqService==null){
            return;
        }
        rabbitMqService.convertAndSend(exchangeName, routingKey, msg);
    }

    @EventListener(ApplicationReadyEvent.class) // 所有 Bean 完全就绪后触发
    public void onApplicationReady() {
        new Thread(() -> {
            RabbitMqService rabbitMqService = SpringBeanUtil.getBeanByClass(RabbitMqService.class);
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    RabbitMqRegister rabbitMqRegister = registerQueue.take();
                    rabbitMqService.addListener(rabbitMqRegister);
                }catch (Exception e){
                    String errorMsg = StrUtil.format("添加RabbitMq Listener失败->{}", ExceptionUtil.stacktraceToString(e));
                    log.error(errorMsg);
                    throw new CommonException(errorMsg);
                }
            }
        }).start();
    }
}
