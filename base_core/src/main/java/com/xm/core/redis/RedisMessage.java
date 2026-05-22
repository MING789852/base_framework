package com.xm.core.redis;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * Redis 消息包装类
 * 1. 保留泛型 <T> 以支持编译期类型检查，但在 content 上指定类型处理方式。
 * 2. @JsonTypeInfo: 确保 content 字段始终携带类名，解决反序列化为 Map 的问题。
 * 3. @JsonFormat: 强制 Date 格式化，防止多态模式下 Date 序列化为数组导致的反序列化失败。
 * 4. @JsonIgnoreProperties: 忽略未知属性，增强版本兼容性（高可用）。
 */
@Data
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class RedisMessage<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 业务类型标识
     */
    private String businessType;

    /**
     * 消息内容
     * use = CLASS: 写入类的全限定名
     * include = PROPERTY: 作为 JSON 属性写入
     * property = "@class": 属性名为 @class
     */
    @JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, include = JsonTypeInfo.As.PROPERTY, property = "@class")
    private T content;

    /**
     * 消息产生时间
     * 显式指定格式化，不仅可读性好，而且比 Jackson 默认的多态处理（数组形式）性能更高
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date timestamp = new Date();

    /**
     * 显式无参构造函数：Jackson 反序列化核心入口
     */
    @JsonCreator
    public RedisMessage() {
    }

    /**
     * 全参构造函数：方便业务调用
     */
    public RedisMessage(String businessType, T content) {
        this.content = content;
        this.businessType = businessType;
        this.timestamp = new Date();
    }
}