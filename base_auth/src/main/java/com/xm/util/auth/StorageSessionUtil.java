package com.xm.util.auth;

import cn.hutool.core.util.StrUtil;
import com.xm.util.bean.SpringBeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.session.MapSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.session.data.redis.RedisSessionRepository;

/**
 * Session 存储工具类
 * 适配 Spring Boot 3.2 + JDK 21
 * 增加延迟加载机制，确保高可用性
 */
@Slf4j
public class StorageSessionUtil {

    private static volatile SessionRepository<?> sessionRepository;

    /**
     * 获取 SessionRepository (双重检查锁保证高性能单例)
     */
    private static SessionRepository<?> getRepository() {
        if (sessionRepository == null) {
            synchronized (StorageSessionUtil.class) {
                if (sessionRepository == null) {
                    Environment env = SpringBeanUtil.getBeanByClass(Environment.class);
                    String storeType = env.getProperty("spring.session.store-type", "none");

                    // 并且判断逻辑适配新的 StoreType 枚举
                    if ("none".equalsIgnoreCase(storeType)) {
                        sessionRepository = SpringBeanUtil.getBeanByClass(MapSessionRepository.class);
                        log.info("执行本地 session 存储，sessionRepository => {}", sessionRepository.getClass().getName());
                    } else {
                        sessionRepository = SpringBeanUtil.getBeanByClass(RedisSessionRepository.class);
                        log.info("执行 Redis session 存储，sessionRepository => {}", sessionRepository.getClass().getName());
                    }
                }
            }
        }
        return sessionRepository;
    }

    /**
     * 根据 SessionId 查找 Session
     */
    public static Session findSessionBySessionId(String sessionId) {
        if (StrUtil.isBlank(sessionId)) {
            return null;
        }
        // 使用 getRepository() 替代直接访问变量
        return getRepository().findById(sessionId);
    }

    /**
     * 根据 SessionId 删除 Session
     */
    public static void deleteSessionBySessionId(String sessionId) {
        if (StrUtil.isNotBlank(sessionId)) {
            getRepository().deleteById(sessionId);
        }
    }
}