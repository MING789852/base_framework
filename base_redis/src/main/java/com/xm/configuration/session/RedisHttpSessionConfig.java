package com.xm.configuration.session;

import com.xm.configuration.serializer.RedisSerializerConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;


@Configuration
@Slf4j
@RequiredArgsConstructor
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 7200)
@ConditionalOnProperty(name = "spring.session.store-type", havingValue = "REDIS")
public class RedisHttpSessionConfig {
    @Bean
    public RedisSerializer<Object> springSessionDefaultRedisSerializer() {
        // 创建JSON序列化器
        log.info("Spring Session JSON序列化器配置完成");
        return RedisSerializerConfig.springSessionDefaultRedisSerializer();
    }
}
