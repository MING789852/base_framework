package com.xm.util.redis;

import com.xm.core.redis.RedisMessage;
import com.xm.core.redis.RedisMessagePublisher;
import com.xm.util.bean.SpringBeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

@Slf4j
public class RedisMessageUtil {
    private final static RedisMessagePublisher redisMessagePublisher;

    static {
        redisMessagePublisher=SpringBeanUtil.getBeanByClass(RedisMessagePublisher.class);
    }

    public static <T> Long publish(RedisMessage<T> message){
        if (redisMessagePublisher==null){
            log.error("redisMessagePublisher为null，无法发送消息");
            return -1L;
        }else {
            Long publishSubscriberCount = redisMessagePublisher.publish(message);
            log.debug("发送成功,订阅者数->{}",publishSubscriberCount);
            return publishSubscriberCount;
        }
    }

}
