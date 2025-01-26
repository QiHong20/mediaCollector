package com.qihong.utils;


import com.qihong.common.Handler;
import com.qihong.exception.ErrorCodeEnum;
import com.qihong.exception.ServiceException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author bt
 */
public class ValidateUtils {


    public static void notNull(Object o, String msg) {
        notNull(o, msg, null);
    }

    public static void notNull(Object o, ErrorCodeEnum errorCodeEnum) {
        if (o == null) {
            throw new ServiceException(errorCodeEnum);
        }
    }

    public static void notNull(Object o, Integer code, String msg) {
        if (o == null) {
            throw new ServiceException(code, msg);
        }

    }

    public static void notNull(Object o, String msg, ErrorCall errorCall) {
        if (o == null) {
            if (errorCall != null) {
                errorCall.call(o);
            }
            throw new ServiceException(msg);
        }
    }

    public static void notNull(Object o, ErrorCodeEnum errorCodeEnum, ErrorCall errorCall) {
        if (o == null) {
            if (errorCall != null) {
                errorCall.call(o);
            }
            throw new ServiceException(errorCodeEnum);
        }
    }

    public static void notEmpty(String s, String msg) {
        notEmpty(s, msg, null);
    }

    public static void notEmpty(String s, ErrorCodeEnum errorCodeEnum) {
        if (StringUtils.isEmpty(s)) {
            throw new ServiceException(errorCodeEnum);
        }
    }

    public static void notEmpty(String s, String msg, ErrorCall errorCall) {
        if (StringUtils.isEmpty(s)) {
            if (errorCall != null) {
                errorCall.call(s);
            }
            throw new ServiceException(msg);
        }
    }

    /**
     * @param s
     * @param code 错误码
     * @param msg  错误信息
     */
    public static void notEmpty(String s, Integer code, String msg) {
        if (StringUtils.isEmpty(s)) {
            throw new ServiceException(code, msg);
        }
    }

    public static void assertTrue(Boolean flag, String msg) {
        if (!flag) {
            throw new ServiceException(msg);
        }
    }

    public static void assertTrue(Boolean flag, ErrorCodeEnum errorCodeEnum) {
        if (!flag) {
            throw new ServiceException(errorCodeEnum);
        }
    }

    public static void assertTrue(Boolean flag, Integer code, String msg) {
        if (!flag) {
            throw new ServiceException(code, msg);
        }
    }

    public static void assertTrue(Boolean flag, Integer code, String msg, Handler<Boolean> handler) {
        if (!flag) {
            if (handler != null) {
                handler.handle(false);
            }
            throw new ServiceException(code, msg);
        }
    }

    public static void assertNull(Object o, Integer code, String msg) {
        assertNull(o, code, msg, null);
    }

    public static void assertNull(Object o, String msg, ErrorCall errorCall) {
        if (o != null) {
            if (errorCall != null) {
                errorCall.call(o);
            }
            throw new ServiceException(msg);
        }
    }

    public static void assertNull(Object o, ErrorCodeEnum errorCodeEnum, ErrorCall errorCall) {
        if (o != null) {
            if (errorCall != null) {
                errorCall.call(o);
            }
            throw new ServiceException(errorCodeEnum);
        }
    }

    public static void assertNull(Object o, ErrorCodeEnum errorCodeEnum) {
        if (o != null) {
            throw new ServiceException(errorCodeEnum);
        }
    }


    public static void assertNull(Object o, Integer code, String msg, ErrorCall errorCall) {
        if (o != null) {
            if (errorCall != null) {
                errorCall.call(o);
            }
            throw new ServiceException(code, msg);
        }
    }


    public static boolean isPattern(String text, String pattern) {
        if (StringUtils.isEmpty(text)) {
            return false;
        }
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(text);
        if (m.matches()) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 断言 数组不为空
     *
     * @param list
     * @param msg
     */
    public static void notEmpty(List list, String msg) {
        notEmpty(list, msg, null);
    }

    public static void notEmpty(List list, String msg, ErrorCall errorCall) {
        if (CollectionUtils.isEmpty(list)) {
            if (errorCall != null) {
                errorCall.call(list);
            }
            throw new ServiceException(msg);
        }
    }

    /**
     * @param list
     * @param code 错误码
     * @param msg  错误信息
     */
    public static void notEmpty(List list, Integer code, String msg) {
        if (CollectionUtils.isEmpty(list)) {
            throw new ServiceException(code, msg);
        }
    }

    public static void notEmpty(List list, ErrorCodeEnum errorCodeEnum) {
        if (CollectionUtils.isEmpty(list)) {
            throw new ServiceException(errorCodeEnum);
        }
    }

    /**
     * @param arr
     * @param code 错误码
     * @param msg  错误信息
     */
    public static void notEmpty(Object[] arr, Integer code, String msg) {
        if (ArrayUtils.isEmpty(arr)) {
            throw new ServiceException(code, msg);
        }
    }

    /**
     * 断言 数组为空
     *
     * @param list
     * @param msg
     */
    public static void empty(List list, String msg) {
        if (!CollectionUtils.isEmpty(list)) {
            throw new ServiceException(msg);
        }
    }


    /**
     * 错误回调
     */
    @FunctionalInterface
    public interface ErrorCall {
        void call(Object o);
    }


//    private static final Validator validator =
//            Validation.buildDefaultValidatorFactory().getValidator();
//
//    /**
//     * 校验实体类
//     */
//    public static <T> void validate(T t) {
//        Set<ConstraintViolation<T>> constraintViolations = validator.validate(t);
//        if (!CollectionUtils.isEmpty(constraintViolations)) {
//            throw new ConstraintViolationException(constraintViolations);
//        }
//    }
//
//    /**
//     * 通过组来校验实体类
//     */
//    public static <T> void validate(T t, Class<?>... groups) {
//        Set<ConstraintViolation<T>> constraintViolations = validator.validate(t, groups);
//        if (!CollectionUtils.isEmpty(constraintViolations)) {
//            throw new ConstraintViolationException(constraintViolations);
//        }
//    }
}
