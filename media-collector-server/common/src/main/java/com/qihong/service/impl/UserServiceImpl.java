package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.Weigher;
import com.qihong.bcrypt.BCryptPasswordEncoder;
import com.qihong.model.entity.User;
import com.qihong.model.mapper.UserMapper;
import com.qihong.model.vo.UserAuthenticationVO;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.DnsService;
import com.qihong.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

/**
 * @author lovec
 * @description 针对表【user】的数据库操作Service实现
 * @createDate 2022-08-29 21:14:24
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
        implements IUserService, ApplicationRunner {
    private LoadingCache<Integer, User> cache;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private DnsService dnsService;

    @Autowired
    private IUserService userService;

    @Autowired
    private AsyncHandleService asyncHandleService;



    @Override
    public String encode(String password) {
        return bCryptPasswordEncoder.encode(password);
    }


    @Override
    public UserAuthenticationVO getUserAuthentication(User tokenUser) {
        try {
            User user = cache.get(tokenUser.getId());
            UserAuthenticationVO userAuthenticationVO = new UserAuthenticationVO();
            userAuthenticationVO.setId(user.getId());
            userAuthenticationVO.setUsername(user.getUsername());
            userAuthenticationVO.setType(user.getType());
            userAuthenticationVO.setShowNsfw(tokenUser.getShowNsfw());
            return userAuthenticationVO;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public User login(String username, String password) {
        User user = userService.getOne(new QueryWrapper<User>().eq("username", username));
        if (user == null) {
            throw new RuntimeException("未找到该用户");
        }

        if (!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码不正确");
        }
        return user;
    }


    @Override
    public User loginCode(String username, String code) {
        User user = userService.getOne(new QueryWrapper<User>().eq("username", username));
        if (user == null) {
            throw new RuntimeException("未找到该用户");
        }

        if (!bCryptPasswordEncoder.matches(code, user.getCode())) {
            throw new RuntimeException("密码不正确");
        }
        return user;
    }


    @Override
    public void run(ApplicationArguments args) throws Exception {
        asyncHandleService.runSqlTask((o) -> {

            //TODO 待优化，界面，初始化用户
            long count = userService.count();

            if (count <= 0) {
                User entity = new User();
                entity.setUsername("admin");
                entity.setPassword(bCryptPasswordEncoder.encode("admin"));
                entity.setShowNsfwCode("admin");
                entity.setCode(bCryptPasswordEncoder.encode("1234"));
                entity.setType(1);
                userService.save(entity);
            }

            cache = CacheBuilder.newBuilder()
                    //最大权重 此处权重用字节数量代替(300MB)
                    .maximumWeight(1024)
                    //计算权重 - 获取resource字节
                    .weigher((Weigher<Integer, User>) (s, resource) -> 1)
//            .expireAfterWrite(5L, TimeUnit.MINUTES)
                    .build(new CacheLoader<>() {
                        @Override
                        public User load(@NotNull Integer key) {
                            return userService.getById(key);
                        }
                    });
//        }
        });
    }
}




