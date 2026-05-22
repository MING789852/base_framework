package com.xm.configuration.mvc;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

//过滤器的执行时机是先于拦截器的，所以利用过滤器对请求进行处理，解决跨域问题
@Configuration
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE) // 确保跨域处理在所有业务逻辑和权限校验之前
public class CorsFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        //获取跨域请求头来源
        String origin = httpRequest.getHeader("origin");
        String method = httpRequest.getMethod();
        // 设置跨域相关的HTTP头
        if (StrUtil.isNotBlank(origin)) {
            log.info("跨域请求来源->{}，method->{}",origin,method);
            // 允许携带Cookie凭证
            httpResponse.setHeader("Access-Control-Allow-Credentials", "true");
            // 设置动态 Origin 以支持 Credentials 为 true 的场景
            httpResponse.setHeader("Access-Control-Allow-Origin", origin);
        }else {
            log.info("跨域请求来源为空，method->{}",method);
            httpResponse.setHeader("Access-Control-Allow-Origin", "*");
        }
//        //允许的 Header 列表
//        httpResponse.setHeader("Access-Control-Allow-Headers",
//                "Content-Type, accesstoken, authorization, X-Requested-With, Accept, Origin");
//        // 允许的请求方法
//        httpResponse.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        httpResponse.setHeader("Access-Control-Allow-Methods", "*");
        httpResponse.setHeader("Access-Control-Allow-Headers", "*");
        //预检请求结果缓存 1 小时（3600秒），减少 OPTIONS 请求频率
        httpResponse.setHeader("Access-Control-Max-Age", "3600");

        // 对于预检请求，直接返回
        if ("OPTIONS".equalsIgnoreCase(method)) {
            httpResponse.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        // 继续请求处理
        chain.doFilter(request, response);
    }
}

