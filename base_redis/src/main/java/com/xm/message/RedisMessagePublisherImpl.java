package com.xm.message;

import com.xm.core.redis.RedisMessage;
import com.xm.core.redis.RedisMessagePublisher;
import com.xm.util.redis.RedisTemplateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisMessagePublisherImpl implements RedisMessagePublisher {
    @Override
    public Long publish(RedisMessage<?> message) {
        return RedisTemplateUtil.getRedisTemplate().convertAndSend(RedisMessageConst.MESSAGE_CHANNEL,message);
    }
}
