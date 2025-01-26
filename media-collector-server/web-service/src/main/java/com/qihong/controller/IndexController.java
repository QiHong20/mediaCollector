package com.qihong.controller;

import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.qihong.config.JwtIgnore;
import com.qihong.model.entity.User;
import com.qihong.model.vo.Result;
import com.qihong.model.vo.UserLoginCodeVO;
import com.qihong.model.vo.UserLoginResponseVO;
import com.qihong.model.vo.UserLoginVO;
import com.qihong.service.IUserService;
import com.qihong.utils.JWTUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URISyntaxException;
import java.util.UUID;

@RestController
@RequestMapping
@Slf4j
public class IndexController extends BaseController {

    @Autowired
    private IUserService userService;

    @RequestMapping("/index")
    @JwtIgnore
    public String index() {
        return "this is index";
    }

    /**
     * 用户登录
     */
    @JwtIgnore
    @PostMapping("/login")
    public Result<UserLoginResponseVO> login(@RequestBody @Validated UserLoginVO userLoginVO) throws InterruptedException, URISyntaxException {
        User user = userService.login(userLoginVO.getUsername(), userLoginVO.getPassword());
        //生成一个uuid
        String uuid = UUID.randomUUID().toString();
        user.setUuid(uuid);
        String jwt = JWTUtils.createJWT(user);
//        redisUtils.set(RedisKeyUtils.getUserUniLoginUUID(user.getId()), uuid);
//        redisUtils.delete(RedisKeyUtils.getContainerWordKey("*", user.getId()));
        UserLoginResponseVO userLoginResponseVO = new UserLoginResponseVO();
        userLoginResponseVO.setUserId(user.getId());
        userLoginResponseVO.setToken(jwt);
        userLoginResponseVO.setUuid(uuid);
        userLoginResponseVO.setUsername(user.getUsername());
        return success(userLoginResponseVO);
    }

    /**
     * 用户登录
     */
    @JwtIgnore
    @PostMapping("/loginCode")
    public Result<UserLoginResponseVO> loginCode(@RequestBody @Validated UserLoginCodeVO userLoginVO) throws InterruptedException, URISyntaxException {
        try {
            DecodedJWT verify = JWTUtils.verify(userLoginVO.getToken());
        } catch (TokenExpiredException e) {

        }
        User user = userService.loginCode(userLoginVO.getUsername(), userLoginVO.getCode());
        //生成一个uuid
        String uuid = UUID.randomUUID().toString();
        user.setUuid(uuid);
        String jwt = JWTUtils.createJWT(user);
//        redisUtils.set(RedisKeyUtils.getUserUniLoginUUID(user.getId()), uuid);
//        redisUtils.delete(RedisKeyUtils.getContainerWordKey("*", user.getId()));
        UserLoginResponseVO userLoginResponseVO = new UserLoginResponseVO();
        userLoginResponseVO.setUserId(user.getId());
        userLoginResponseVO.setToken(jwt);
        userLoginResponseVO.setUuid(uuid);
        userLoginResponseVO.setUsername(user.getUsername());
        return success(userLoginResponseVO);
    }


}
