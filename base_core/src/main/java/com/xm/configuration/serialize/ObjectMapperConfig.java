package com.xm.configuration.serialize;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.type.WritableTypeId;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ObjectMapperConfig {

    /*
     * 获取JavaTimeModule,支持LocalDateTime等类型
     */
    public static SimpleModule getJavaTimeModule(){
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        javaTimeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(DateTimeFormatter.ofPattern("HH:mm:ss")));
        javaTimeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(DateTimeFormatter.ofPattern("HH:mm:ss")));

        return javaTimeModule;
    }


    /*
     * 获取DateModule,支持Date类型
     * 同时兼容yyyy-MM-dd和yyyy-MM-dd HH:mm:ss
     */
    public static SimpleModule getDateModule(){
        SimpleModule dateModule = new SimpleModule();
        dateModule.addSerializer(Date.class, new JsonSerializer<>() {
            @Override
            public void serialize(Date value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                // 统一序列化为 yyyy-MM-dd HH:mm:ss 格式
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                gen.writeString(sdf.format(value));
            }

            @Override
            public void serializeWithType(Date value, JsonGenerator gen, SerializerProvider serializers,
                                          TypeSerializer typeSer) throws IOException {
                // 写入类型信息
                WritableTypeId typeId = typeSer.typeId(value, JsonToken.VALUE_STRING);
                typeSer.writeTypePrefix(gen, typeId);
                serialize(value, gen, serializers);
                typeSer.writeTypeSuffix(gen, typeId);
            }
        });
        dateModule.addDeserializer(Date.class, new JsonDeserializer<>() {
            @Override
            public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String dateStr = p.getText();
                try {
                    // 尝试解析 yyyy-MM-dd HH:mm:ss 格式
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    return sdf.parse(dateStr);
                } catch (Exception e1) {
                    try {
                        // 如果失败，尝试解析 yyyy-MM-dd 格式
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                        return sdf.parse(dateStr);
                    } catch (Exception e2) {
                        throw new IOException("Failed to parse date: " + dateStr, e2);
                    }
                }
            }

            // 添加类型信息反序列化支持
            @Override
            public Date deserializeWithType(JsonParser p, DeserializationContext ctxt,
                                            TypeDeserializer typeDeserializer) throws IOException {
                return (Date) typeDeserializer.deserializeTypedFromAny(p, ctxt);
            }
        });
        dateModule.addDeserializer(java.sql.Date.class, new JsonDeserializer<>() {
            @Override
            public java.sql.Date deserialize(JsonParser p, DeserializationContext ctxt)
                    throws IOException {
                String dateStr = p.getText();
                try {
                    // 尝试解析多种格式
                    if (dateStr.contains(" ")) {
                        // 格式: yyyy-MM-dd HH:mm:ss
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        java.util.Date utilDate = sdf.parse(dateStr);
                        return new java.sql.Date(utilDate.getTime());
                    } else {
                        // 格式: yyyy-MM-dd
                        return java.sql.Date.valueOf(dateStr);
                    }
                } catch (Exception e) {
                    throw new IOException("Failed to parse date: " + dateStr, e);
                }
            }
        });

        return dateModule;
    }

    public static SimpleModule getTimestampModule() {
        SimpleModule module = new SimpleModule();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        module.addSerializer(java.sql.Timestamp.class, new JsonSerializer<>() {

            @Override
            public void serialize(java.sql.Timestamp value, JsonGenerator gen,
                                  SerializerProvider serializers) throws IOException {
                LocalDateTime ldt = value.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();
                gen.writeString(formatter.format(ldt));
            }

            @Override
            public void serializeWithType(java.sql.Timestamp value,
                                          JsonGenerator gen,
                                          SerializerProvider serializers,
                                          TypeSerializer typeSer) throws IOException {

                WritableTypeId typeId = typeSer.typeId(
                        value,
                        JsonToken.VALUE_STRING
                );
                typeSer.writeTypePrefix(gen, typeId);
                serialize(value, gen, serializers);
                typeSer.writeTypeSuffix(gen, typeId);
            }
        });

        module.addDeserializer(java.sql.Timestamp.class, new JsonDeserializer<>() {
            @Override
            public java.sql.Timestamp deserialize(JsonParser p, DeserializationContext ctxt)
                    throws IOException {
                String str = p.getText();
                try {
                    LocalDateTime ldt = LocalDateTime.parse(str, formatter);
                    return java.sql.Timestamp.valueOf(ldt);
                } catch (Exception e) {
                    throw new IOException("Failed to parse Timestamp: " + str, e);
                }
            }
        });

        return module;
    }

    public static ObjectMapper getObjectMapper(boolean withTypeInfo){
        ObjectMapper objectMapper = new ObjectMapper();
        //设置所有属性（包括私有字段）在序列化/反序列化时都可见。
        //PropertyAccessor.ALL：表示所有属性访问器（字段、getter、setter、创建者等）
        //JsonAutoDetect.Visibility.ANY：表示所有访问级别的属性都可见（包括private、protected、package-private）
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);

        if (withTypeInfo){
            //无法将JSON转化为对象，会转化成Map类型
            //激活默认的类型信息注入，支持多态类型的序列化和反序列化。
            //LaissezFaireSubTypeValidator.instance：类型验证器，允许所有子类型（"放任"策略，不进行安全验证）
            //在序列化时，JSON中会包含类的类型信息（@class字段）
            //反序列化时，可以根据类型信息正确还原对象
            objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
        }

        //禁用将日期类型序列化为时间戳（数字）。
        //禁用前：{"date": 1672531199000}
        //禁用后：{"date": "2023-01-01T12:00:00"}
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 设置时区
        objectMapper.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        objectMapper.setLocale(Locale.CHINA);

        // 注册自定义的日期/时间模块
        objectMapper.registerModule(getJavaTimeModule()); // 注册Java8时间模块
        objectMapper.registerModule(getDateModule());     // 注册传统Date模块
        objectMapper.registerModule(getTimestampModule());

        return objectMapper;
    }
}
