package com.qihong.util;


import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StopWatch;

/**
 * 用户上下文
 */
public class SubjectContextUtils {
//    private static final ThreadLocal<User> userThreadLocal = new ThreadLocal<>();


    private static final ThreadLocal<RequestContextVO> requestContextThreadLocal = new ThreadLocal<>();


    public static class RequestContextVO {
        @Setter
        @Getter
        private String url;
        private StopWatch stopWatch = new StopWatch();
        @Setter
        @Getter
        private double totalTimeSeconds = 0.0;

        public void start() {
            stopWatch.start();
        }

        public void stop() {
            if (stopWatch.isRunning()) {
                stopWatch.stop();
            }
            totalTimeSeconds = (double) stopWatch.getLastTaskTimeMillis() / 1000;
        }
    }

    public static void startRequest(String url) {
        RequestContextVO requestContextVO = new RequestContextVO();
        requestContextThreadLocal.set(requestContextVO);
        requestContextVO.setUrl(url);
        requestContextVO.start();
    }

    public static RequestContextVO completeRequest() {
        RequestContextVO requestContextVO = requestContextThreadLocal.get();
        requestContextVO.stop();
        return requestContextVO;
    }

//    public static void setUser(User user) {
//        userThreadLocal.set(user);
//    }
//
//    public static void remove() {
//        userThreadLocal.remove();
//    }
//
//    public static User getUser() {
//        return userThreadLocal.get();
//    }
//
//    public static String getNickName() {
//        return userThreadLocal.get().getNickName();
//    }
//
//    public static Long getUserId() {
//        return userThreadLocal.get().getId();
//    }
//
//    public static Long getSceneId() {
//        return userThreadLocal.get().getSceneId();
//    }
//
//    public static String getMobile() {
//        return userThreadLocal.get().getMobile();
//    }


}
