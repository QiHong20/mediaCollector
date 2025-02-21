package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.User;
import com.qihong.model.vo.UserAuthenticationVO;

import java.io.Serializable;

/**
 * @author lovec
 * @description 针对表【user】的数据库操作Service
 * @createDate 2022-08-29 21:14:24
 */
public interface IUserService extends IService<User> {


    String encode(String password);

    UserAuthenticationVO getUserAuthentication(User tokenUser);

    User login(String username, String password);

    User loginCode(String username, String code);


}


interface Operate<T> {
    void handle(T t);
}

interface MyService<T> extends IService<T> {
    default <T> T getByIdAndOperate(Serializable id, Operate<T> operate) {
        T byId = (T) getById(id);
        if (byId != null) {
            operate.handle(byId);
        }
        return byId;
    }
}

