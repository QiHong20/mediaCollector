package com.qihong.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.core.util.VersionUtil;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.text.SimpleDateFormat;
import java.util.TimeZone;

import static java.util.Locale.CHINA;

public class MyJackson2ObjectMapperBuilderCustomizer implements Jackson2ObjectMapperBuilderCustomizer {
    @Override
    public void customize(Jackson2ObjectMapperBuilder jacksonObjectMapperBuilder) {
//                //Xss攻击
//        SimpleModule module = new SimpleModule("HTML XSS Serializer",
//                VersionUtil.versionFor(getClass()));
//                module.addSerializer(new JsonHtmlXssSerializer(String.class));
//        module.addDeserializer(String.class, new StringArraySplitFilterDeserializer(String.class));
//        module.addDeserializer(Long.class, new MyLongDeserializer(Long.class));
//        module.addDeserializer(Integer.class, new MyIntegerDeserializer(Integer.class));
//        module.addDeserializer(Date.class, new DateDeserializer());
//        module.addSerializer(Double.class, new MyDoubleSerializer());
        jacksonObjectMapperBuilder
                //date
                .dateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"))
                //locale
                .locale(CHINA)
                //时区
                .timeZone(TimeZone.getTimeZone("GMT+8"))
                .featuresToEnable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS.mappedFeature())
                //key 按自然序排序
//                .featuresToEnable(DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS)
//                .featuresToEnable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
                .serializationInclusion(JsonInclude.Include.NON_NULL)
                //设置xss过滤
//                .modules(module)
                //设置跳过xss过滤逻辑
                .annotationIntrospector(AnnotationIntrospector.pair(new AnnotationIntrospector() {
                    @Override
                    public Version version() {
                        return VersionUtil.versionFor(getClass());
                    }

                    @Override
                    public Object findSerializer(Annotated am) {
                        //如果有该注解，则跳过xss过滤
//                                    if (am.getAnnotation(NormalStringNotXssFilter.class) != null) {
//                                        return JacksonConfig.normalStringSerializer;
//                                    }
                        return super.findSerializer(am);
                    }

                    @Override
                    public Object findDeserializer(Annotated am) {
//                                    //如果有该注解，则跳过xss过滤
//                                    if (am.getAnnotation(StringArraySplitFilter.class) != null) {
//                                        return stringArraySplitFilterDeSerializer;
//                                    }
                        return super.findSerializer(am);
                    }
                }, new JacksonAnnotationIntrospector()));

    }
}
