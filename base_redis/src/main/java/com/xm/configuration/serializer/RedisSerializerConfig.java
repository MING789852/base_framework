package com.xm.configuration.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xm.configuration.serialize.ObjectMapperConfig;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;

public class RedisSerializerConfig {

    //redis普通
    public static RedisSerializer<Object> redisSerializer() {
        ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper(true);
        //创建JSON序列化器
        return new Jackson2JsonRedisSerializer<>(objectMapper,Object.class);
    }

    //Spring redis Session
    public static RedisSerializer<Object> springSessionDefaultRedisSerializer() {
        ObjectMapper objectMapper = ObjectMapperConfig.getObjectMapper(true);
        return new GenericJackson2JsonRedisSerializer(objectMapper);
    }

}
