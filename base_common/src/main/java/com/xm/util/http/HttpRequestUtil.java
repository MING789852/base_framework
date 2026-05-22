package com.xm.util.http;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Slf4j
public class HttpRequestUtil {

    /**
     * 获取当前HttpSessionId
     */
    public static String getCurrentHttpSessionId(){
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes==null){
            return null;
        }
        return requestAttributes.getSessionId();
    }

    /**
     * 获取当前HttpServletRequest
     */
    public static HttpServletRequest getCurrentHttpServletRequest(){
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes==null){
            return null;
        }
        return requestAttributes.getRequest();
    }

    public static HttpServletResponse getCurrentHttpServletResponse(){
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes==null){
            return null;
        }
        return requestAttributes.getResponse();
    }


    /**
     * 获取当前session(不存在则返回null)
     */
    public static HttpSession getCurrentHttpSession(){
        HttpServletRequest currentHttpServletRequest = getCurrentHttpServletRequest();
        if (currentHttpServletRequest==null){
            return null;
        }
        //允许创建session设置为false
        return currentHttpServletRequest.getSession(false);
    }


    /**
     * 获取当前session(不存在则创建)
     */
    public static HttpSession getCurrentHttpSessionWithCreate(){

        HttpServletRequest currentHttpServletRequest = getCurrentHttpServletRequest();
        if (currentHttpServletRequest==null){
            return null;
        }
        return currentHttpServletRequest.getSession(true);
    }
}
