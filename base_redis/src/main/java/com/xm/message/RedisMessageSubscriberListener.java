package com.xm.message;

import cn.hutool.core.collection.CollectionUtil;
import com.xm.core.redis.RedisMessage;
import com.xm.core.redis.RedisMessageSubscriber;
import com.xm.util.redis.RedisTemplateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisMessageSubscriberListener implements MessageListener {

    private final List<RedisMessageSubscriber> subscribers;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        if (CollectionUtil.isNotEmpty(subscribers)){
            RedisSerializer<?> valueSerializer = RedisTemplateUtil.getRedisTemplate().getValueSerializer();
            Object deserialize = valueSerializer.deserialize(message.getBody());
            if (deserialize instanceof RedisMessage<?> redisMessage){
                String businessType = redisMessage.getBusinessType();
                Map<String, List<RedisMessageSubscriber>> businessTypeMap =
                        subscribers.stream().collect(Collectors.groupingBy(RedisMessageSubscriber::getBusinessType));
                businessTypeMap.getOrDefault(
                        businessType,
                        CollectionUtil.newArrayList())
                        .forEach(subscriber -> subscriber.onMessage(redisMessage));
            }
        }
    }
}
