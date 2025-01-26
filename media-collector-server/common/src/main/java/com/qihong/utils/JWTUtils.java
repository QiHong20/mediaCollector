package com.qihong.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.qihong.model.entity.User;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

@Slf4j
public class JWTUtils {

    @Data
    public static class TempJwtData {
        /**
         * 类型 1 下载
         */
        private Integer type;
        /**
         * 携带数据
         */
        private String payload;
    }


    public static String createTempJwt(Date expiredTime, TempJwtData data) {
        Algorithm algorithm = Algorithm.HMAC256("secret"); //TODO secret 密钥，只有服务器知道
        String token = JWT.create()
                .withIssuer("auth0")    // 发布者
                .withIssuedAt(new Date())   // 生成签名的时间
//                .withExpiresAt(DateUtils.plusMinutes(new Date(), 1))
                .withExpiresAt(expiredTime)
                .withClaim("data", JsonUtils.toJson(data)) // 插入数据

                .sign(algorithm);
        return token;
    }

    /**
     * @param token
     * @throws SignatureVerificationException 校验失败
     * @throws TokenExpiredException          令牌过期
     * @throws JWTDecodeException             解析错误
     */
    public static TempJwtData parseTempJwt(String token) throws SignatureVerificationException, TokenExpiredException, JWTDecodeException {
        Algorithm algorithm = Algorithm.HMAC256("secret");
        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer("auth0") //匹配指定的token发布者 auth0
                .build();
        DecodedJWT jwt = verifier.verify(token);
        TempJwtData data = JsonUtils.parse(jwt.getClaim("data").asString(), TempJwtData.class);
        if (!jwt.getExpiresAt().after(new Date())) {
            throw new RuntimeException("已过期");
        }
        return data;
    }

    public static DecodedJWT verify(String token) throws SignatureVerificationException, TokenExpiredException, JWTDecodeException {
        Algorithm algorithm = Algorithm.HMAC256("secret");
        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer("auth0") //匹配指定的token发布者 auth0
                .build();
        return verifier.verify(token);
//        TempJwtData data = JsonUtils.parse(jwt.getClaim("data").asString(), TempJwtData.class);
//        if (!jwt.getExpiresAt().after(new Date())) {
//            throw new RuntimeException("已过期");
//        }
//        return data;
    }


    public static String createJWT(User user) {
        Algorithm algorithm = Algorithm.HMAC256("secret"); //TODO secret 密钥，只有服务器知道
        String token = JWT.create()
                .withIssuer("auth0")    // 发布者
                .withIssuedAt(new Date())   // 生成签名的时间
//                .withExpiresAt(DateUtils.plusMinutes(new Date(), 1))
                .withExpiresAt(DateUtils.plusHours(new Date(), 2))
                .withClaim("id", user.getId()) // 插入数据
                .withClaim("username", user.getUsername()) // 插入数据
                .withClaim("uuid", user.getUuid()) // 插入数据
                .withClaim("showNsfw", user.getShowNsfw()) // 插入数据
                .sign(algorithm);
        return token;
    }


    /**
     * @param token
     * @throws SignatureVerificationException 校验失败
     * @throws TokenExpiredException          令牌过期
     * @throws JWTDecodeException             解析错误
     */
    public static User parse(String token) throws SignatureVerificationException, TokenExpiredException, JWTDecodeException {
        Algorithm algorithm = Algorithm.HMAC256("secret");
        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer("auth0") //匹配指定的token发布者 auth0
                .build();
        DecodedJWT jwt = verifier.verify(token);
        final User user = new User();
        user.setId(jwt.getClaim("id").asInt());
        user.setUsername(jwt.getClaim("username").asString());
        user.setShowNsfw(jwt.getClaim("showNsfw").asBoolean());
        user.setUuid(jwt.getClaim("uuid").asString());
        user.setDecodedJWT(jwt);
        return user;
    }

}
