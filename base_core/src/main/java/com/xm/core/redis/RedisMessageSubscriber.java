package com.xm.core.redis;

public interface RedisMessageSubscriber {
    void onMessage(RedisMessage<?> message);
    String getBusinessType();
}
