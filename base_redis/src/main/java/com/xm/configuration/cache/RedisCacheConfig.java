package com.xm.configuration.cache;

import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import com.xm.configuration.serializer.RedisSerializerConfig;
import com.xm.core.cache.config.CustomCacheConfig;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@EnableCaching
@RequiredArgsConstructor
public class RedisCacheConfig {

    @Bean(CustomCacheConfig.keyGeneratorName)
    public KeyGenerator keyGenerator(){
        return new KeyGenerator() {
            /**
             *
             * @param target  类对象
             * @param method  方法
             * @param params 参数
             */
            @NonNull
            @Override
            public Object generate(@NonNull Object target, @NonNull Method method, @NonNull Object... params) {
                String className = target.getClass().getName();
                String methodName = method.getName();
                List<Object> paramList=Arrays.stream(params).collect(Collectors.toList());
                paramList.add(className);
                paramList.add(methodName);
                String jsonStr=JSONUtil.toJsonStr(paramList);
                return DigestUtil.md5Hex(jsonStr);
            }
        };
    }


    @Bean(CustomCacheConfig.cacheManager)
    public CacheManager redisCacheManager(RedisProperties redisProperties){
        RedisStandaloneConfiguration redisStandaloneConfiguration=new RedisStandaloneConfiguration();
        redisStandaloneConfiguration.setHostName(redisProperties.getHost());
        redisStandaloneConfiguration.setPassword(redisProperties.getPassword());
        redisStandaloneConfiguration.setPort(redisProperties.getPort());
        redisStandaloneConfiguration.setDatabase(redisProperties.getDatabase());
        LettuceConnectionFactory lettuceConnectionFactory=new LettuceConnectionFactory(redisStandaloneConfiguration);
        lettuceConnectionFactory.afterPropertiesSet();
        RedisCacheConfiguration redisCacheConfiguration=
                RedisCacheConfiguration
                        .defaultCacheConfig()
                        .prefixCacheNameWith("cache:")
                        .serializeKeysWith(RedisSerializationContext.newSerializationContext(new StringRedisSerializer()).build().getStringSerializationPair())
                        .serializeValuesWith(RedisSerializationContext.newSerializationContext(RedisSerializerConfig.redisSerializer()).build().getValueSerializationPair());
        //返回值为null时禁止缓存
        //               .disableCachingNullValues();
//        return RedisCacheManager.builder(lettuceConnectionFactory).cacheDefaults(redisCacheConfiguration).transactionAware().build();
        RedisCacheWriter cacheWriter = RedisCacheWriter.nonLockingRedisCacheWriter(lettuceConnectionFactory);
        return new CustomRedisCacheManager(cacheWriter, redisCacheConfiguration);
    }
}
