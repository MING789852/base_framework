package com.xm.util.bean;

import cn.hutool.core.util.StrUtil;
import com.xm.advice.exception.exception.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component(SpringBeanUtil.beanName)
public class SpringBeanUtil implements ApplicationContextAware {

    private static ApplicationContext context;

    private static RequestMappingHandlerMapping requestMappingHandlerMapping;

    private static final ConcurrentHashMap<String, RequestMappingInfo> requestMappingInfoMap = new ConcurrentHashMap<>();

    public static final String beanName="SpringBeanUtil";

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        SpringBeanUtil.context = applicationContext;
    }

    @Autowired
    public void setRequestMappingHandlerMapping(RequestMappingHandlerMapping requestMappingHandlerMapping){
        SpringBeanUtil.requestMappingHandlerMapping=requestMappingHandlerMapping;
    }

    public static <T> T getBeanByClass(Class<T> beanClass) {
        return context.getBeanProvider(beanClass).getIfAvailable();
    }

    public static <T> Map<String, T> getBeanMapOfType(Class<T> beanClass) {
        return context.getBeansOfType(beanClass);
    }

    public static <T> List<T> getBeanListOfType(Class<T> beanClass){
        return new ArrayList<>(getBeanMapOfType(beanClass).values());
    }

    public static <T> T getBeanByName(String name,Class<T> clazz){
        return context.getBean(name,clazz);
    }

    // 新增：获取泛型类型 Map
    public static <K, V> Map<K, V> getGenericMapBean(String beanName) {
        Object bean = context.getBean(beanName);
        if (bean instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<K, V> result = (Map<K, V>) bean;
            return result;
        }
        throw new CommonException("Bean " + beanName + " is not a Map");
    }

    public static boolean isBeanOfTypeExists(Class<?> beanClass) {
        return context.getBeansOfType(beanClass).values().stream().findFirst().isPresent();
    }

    public static void registerControllerMapping(RequestMethod requestMethod,String urlPath, Object handler, Method method){
        if (requestMappingHandlerMapping == null){
            throw new CommonException("RequestMappingHandlerMapping不能为空");
        }
        if (requestMappingInfoMap.containsKey(urlPath)){
            String errorMsg = StrUtil.format("urlPath->{}已存在", urlPath);
            throw new CommonException(errorMsg);
        }
        RequestMappingInfo.BuilderConfiguration builderConfiguration = requestMappingHandlerMapping.getBuilderConfiguration();
        RequestMappingInfo mappingInfo = RequestMappingInfo
                .paths(urlPath)
                .options(builderConfiguration)
                .methods(requestMethod)
                .build();
        // 注册映射
        requestMappingHandlerMapping.registerMapping(mappingInfo, handler, method);
        // 保存映射信息
        requestMappingInfoMap.put(urlPath,mappingInfo);
        log.info("注册controller成功->{}：{}",requestMethod.name(), urlPath);
    }

}
