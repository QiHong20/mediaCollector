package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.User;
import com.qihong.model.entity.UserEntity;
import com.qihong.model.vo.Result;
import com.qihong.model.vo.UserInfoResponseVO;
import com.qihong.model.vo.UserStatisticsVO;
import com.qihong.model.vo.ViewHistoryResponseVO;
import com.qihong.service.IUserEntityService;
import com.qihong.service.IUserService;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController extends BaseController {

    @Autowired
    private IUserEntityService userEntityService;

    @Autowired
    private IUserService userService;


    /**
     * 用户信息
     */
    @GetMapping("info")
    public Result<UserInfoResponseVO> userInfo() {
        User user = userService.getById(this.getUserId());
        List<Integer> list = libraryService.list(new QueryWrapper<Library>().eq(!this.isShowNsfw(), "nsfw", 0)).stream().map(Library::getId).toList();
        UserStatisticsVO userStatisticsVO = userEntityService.getUserStatistics(this.getUserId(), list);
        if (userStatisticsVO == null) {
            userStatisticsVO = new UserStatisticsVO();
        }
        userStatisticsVO.setUserId(this.getUserId());
        UserInfoResponseVO userInfoResponseVO = new UserInfoResponseVO();
        userInfoResponseVO.setUsername(user.getUsername());
        userInfoResponseVO.setCreateTime(user.getCreateTime());
        userInfoResponseVO.setUserStatistics(userStatisticsVO);
        return success(userInfoResponseVO);
    }

    /**
     * 观看历史
     */
    @GetMapping("viewHistory")
    public Result<List<ViewHistoryResponseVO>> viewHistory() {
        List<Integer> list = libraryService.list(new QueryWrapper<Library>().eq(!this.isShowNsfw(), "nsfw", 0)).stream().map(Library::getId).toList();
        List<UserEntity> userEntityList = userEntityService.getUserViewHistory(this.getUserId(), list);

        return success(userEntityList.stream().map(ViewHistoryResponseVO::from).toList());
    }


    @Data
    public static class UserEditRequestVO {
        @NotEmpty
        private String username;

        private String password;
    }

    /**
     * 修改用户
     */
    @PostMapping("edit")
    public Result<Void> edit(@RequestBody @Validated UserEditRequestVO userEditRequestVO) {


        User user = userService.getById(this.getUserId());
        user.setUsername(userEditRequestVO.getUsername());
        if (StringUtils.isNotEmpty(userEditRequestVO.getPassword())) {
            user.setPassword(userService.encode(userEditRequestVO.getPassword()));
        }
        userService.updateById(user);

        return success();
    }


}
