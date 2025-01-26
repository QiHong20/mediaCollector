package com.qihong.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qihong.config.MyJackson2ObjectMapperBuilderCustomizer;
import com.qihong.exception.ServiceException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

@Slf4j
public final class JsonUtils {
    @Getter
    private static ObjectMapper objectMapper = new ObjectMapper();


    static {
        MyJackson2ObjectMapperBuilderCustomizer myJackson2ObjectMapperBuilderCustomizer = new MyJackson2ObjectMapperBuilderCustomizer();
        Jackson2ObjectMapperBuilder jackson2ObjectMapperBuilder = new Jackson2ObjectMapperBuilder();
        myJackson2ObjectMapperBuilderCustomizer.customize(jackson2ObjectMapperBuilder);
        objectMapper = jackson2ObjectMapperBuilder.build();
    }
    public static String toJson(Object object) {
        if (object instanceof String s) return s;
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            log.error("toJson error", e);
            throw new ServiceException("json error", e);
        }
    }


    public static String toJsonPretty(Object object) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (Exception e) {
            log.error("toJson error", e);
            throw new ServiceException("json error", e);
        }
    }


    public static <T> T parse(String json, Class<T> clazz) {
        try {
            return (T) objectMapper.readValue(json, clazz);
        } catch (Exception e) {

            log.error("parse error:{}", json, e);
            throw new ServiceException("json error", e);
        }
    }

    public static <T> T parse(String json, TypeReference typeReference) {
        try {
            return (T) objectMapper.readValue(json, typeReference);
        } catch (Exception e) {
            log.error("parse error", e);
            throw new ServiceException("json error", e);
        }
    }

}
