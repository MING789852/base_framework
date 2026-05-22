package com.xm.configuration.interceptor;

import com.xm.configuration.dingding.DingdingConfigContextHolder;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class DingDingHandlerInterceptor implements HandlerInterceptor {
    @Override
    public void afterCompletion(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
        DingdingConfigContextHolder.clear();
    }
}
