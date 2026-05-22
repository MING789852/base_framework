package com.xm.configuration.interceptor;

import cn.hutool.core.date.DateUtil;
import com.xm.advice.exception.exception.UnAuthException;
import com.xm.annotation.IgnoreAuth;
import com.xm.auth.domain.entity.TcUser;
import com.xm.auth.enums.LoginTypeEnum;
import com.xm.util.auth.UserInfoUtil;
import com.xm.util.auth.params.RequestAction;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Date;

@Slf4j
public class SystemAuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler) {
        // 检查是否是 HandlerMethod（即控制器方法）
        if(!(handler instanceof HandlerMethod handlerMethod)){
            return false;
        }
        // 判断是否直接放行
        Method method=handlerMethod.getMethod();
        Class<?> controllerClass = handlerMethod.getBeanType();
        if (controllerClass.isAnnotationPresent(IgnoreAuth.class)) {
            return true;
        }
        if (method.isAnnotationPresent(IgnoreAuth.class)) {
            return true;
        }
        //先添加访问记录
        String requestURI = request.getRequestURI();
        // 判断是否已登录
        TcUser currentUser = UserInfoUtil.getCurrentLoginUserBySessionOrToken();
        if (currentUser==null){
            log.info("【执行系统授权拦截】url->{},未登录", requestURI);
            throw new UnAuthException("未登录");
        }
        if (currentUser.getJudgeEnable()==0){
            throw new UnAuthException("用户已被禁用");
        }
        LoginTypeEnum currentLoginType = UserInfoUtil.getCurrentLoginType();
        log.info("【执行系统授权拦截】【登录类型:{}】url->{},用户->{}", currentLoginType.name(), requestURI,currentUser.getNickName());
        UserInfoUtil.addRequestAction(new RequestAction(requestURI,DateUtil.format(new Date(),"yyyy-MM-dd HH:mm:ss")),currentUser);

        return true;
    }
}
