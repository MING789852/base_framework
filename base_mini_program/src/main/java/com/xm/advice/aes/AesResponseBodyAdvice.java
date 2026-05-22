package com.xm.advice.aes;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.xm.advice.aes.annotation.AesEncrypt;
import com.xm.util.miniprogram.MiniProgramUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.Objects;

@Slf4j
@RestControllerAdvice(basePackages={"com.tc.module"})
public class AesResponseBodyAdvice implements ResponseBodyAdvice<Object> {
    @Override
    public boolean supports(MethodParameter returnType, @NotNull Class converterType) {
        return returnType.hasMethodAnnotation(AesEncrypt.class);
    }

    @Override
    public Object beforeBodyWrite(Object body, @NotNull MethodParameter returnType, @NotNull MediaType selectedContentType, @NotNull Class selectedConverterType, @NotNull ServerHttpRequest request, @NotNull ServerHttpResponse response) {
        log.info("执行AES加密");
        try {
            if (body==null){
                return null;
            } else {
                String temp;
                if (!(body instanceof String)){
                    temp= JSONUtil.toJsonStr(body);
                }else {
                    temp=body.toString();
                }
                return MiniProgramUtil.encryptParam(temp);
            }
        } catch (Exception e) {
            String msg=StrUtil.format("\n 类 {} \n 方法 {} \n 返回值 {} 加密失败"
                    ,returnType.getExecutable().getDeclaringClass().getName(), Objects.requireNonNull(returnType.getMethod()).getName(),body.toString());
            log.error(msg,e);
            return body;
        }
    }
}
