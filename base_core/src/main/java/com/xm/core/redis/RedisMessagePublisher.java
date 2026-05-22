package com.xm.core.redis;

public interface RedisMessagePublisher {
    // 返回值含义：
    // 1. 返回0：没有客户端订阅这个频道
    // 2. 返回大于0的正整数：有几个客户端接收到了消息
    // 3. 如果Redis连接失败，会抛出异常而不是返回0
    Long publish(RedisMessage<?> message);
}
