package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public enum CartoonFileTypeEnum {
    IMAGE(1, "图片"),
    PDF(2, "pdf");
    private static final Map<Integer, CartoonFileTypeEnum> DICT = new HashMap<>();

    public final Integer type;
    public final String message ;

    static {

        for (CartoonFileTypeEnum item : values()) {
            DICT.put(item.type, item);
        }
    }

     CartoonFileTypeEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static CartoonFileTypeEnum parse(Integer type) {

        try {

            return DICT.get(type);

        } catch (NullPointerException ex) {
            log.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }



}
