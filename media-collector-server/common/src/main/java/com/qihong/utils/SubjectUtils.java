package com.qihong.utils;

import com.qihong.model.vo.UserAuthenticationVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.NoArgsConstructor;

public class SubjectUtils {
    private static ThreadLocal<UserAuthenticationVO> user = new ThreadLocal<>();

    @Data
    @NoArgsConstructor
    public static class PlatformVO {
        private String deviceName;

        private String os;

        private String platform;


        public PlatformVO(HttpServletRequest request) {
            if (request != null) {
                this.deviceName = request.getHeader("deviceName");
                this.os = request.getHeader("os");
                this.platform = request.getHeader("platform");
            }
        }
    }

    private static ThreadLocal<PlatformVO> platform = new ThreadLocal<>();

    public static String getUsername() {
        return user.get().getUsername();
    }

    public static String getOs() {
        return platform.get().getOs();
    }

    public static String getDeviceName() {
        return platform.get().getDeviceName();
    }

    public static String getToken() {
        return user.get().getToken();
    }


    public static String getPlatform() {
        return platform.get().getPlatform();
    }



    public static UserAuthenticationVO getUser() {
        return user.get();
    }

    public static void clear() {
        user.remove();
        platform.remove();
    }

    public static Integer getUserId() {
        return user.get().getId();
    }


    public static void init(UserAuthenticationVO userVo) {
        user.set(userVo);
        platform.set(new PlatformVO(SpringContextUtils.getRequest()));

    }
}
