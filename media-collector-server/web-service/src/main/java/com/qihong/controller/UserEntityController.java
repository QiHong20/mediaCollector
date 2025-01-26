package com.qihong.controller;

import com.qihong.interceptor.LogInterceptor;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.UserEntity;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.model.vo.Result;
import com.qihong.model.vo.UserEntityRateRequestVO;
import com.qihong.model.vo.UserEntitySettingUploadRequestVO;
import com.qihong.model.vo.UserEntityViewingRequestVO;
import com.qihong.service.ICartoonService;
import com.qihong.service.ILibraryService;
import com.qihong.service.IUserEntityService;
import com.qihong.utils.ValidateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/entity")
@Slf4j
public class UserEntityController extends BaseController {

    @Autowired
    private ICartoonService cartoonService;


    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IUserEntityService userEntityService;




    /**
     * 标记漫画已观看
     */
    @PostMapping("{type}/viewed/{id}")
    public Result<Void> viewed(@PathVariable String type, @PathVariable Integer id) {
        Integer userId = this.getUserId();
        switch (type) {
            case "tv":
                userEntityService.viewedTv(id, userId);
                break;
            case "tvSeason":
                userEntityService.viewedTvSeason(id, userId);
                break;
            case "tvEpisode":
                userEntityService.viewedTvEpisode(id, userId);
                break;
            case "movie":
                userEntityService.viewedMovie(id, userId);
                break;
            case "cartoon":
                userEntityService.viewedCartoon(id, userId);
                break;
        }

        return success();
    }

    /**
     * 标记未观看
     */
    @PostMapping("{type}/unViewed/{id}")
    public Result<Void> unViewed(@PathVariable String type, @PathVariable Integer id) {
        Integer userId = this.getUserId();

        switch (type) {
            case "tv":
                userEntityService.unViewedTv(id, userId);
                break;
            case "tvSeason":
                userEntityService.unViewedTvSeason(id, userId);
                break;
            case "tvEpisode":
                userEntityService.unViewedTvEpisode(id, userId);
                break;
            case "movie":
                userEntityService.unViewedMovie(id, userId);
                break;
            case "cartoon":
                userEntityService.unViewedCartoon(id, userId);
                break;
        }
        return success();
    }


    /**
     * 评价
     */
    @PostMapping("rate")
    public Result<Void> rate(@RequestBody @Validated UserEntityRateRequestVO userEntityRateRequestVO) {
        if (userEntityRateRequestVO.getType() == null) {
            ValidateUtils.notNull(userEntityRateRequestVO.getLibraryId(), "libraryId 不能为空");
            Library library = libraryService.getById(userEntityRateRequestVO.getLibraryId());
            switch (library.getTypeEnum()) {
                case MOVIE -> {
                    UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityRateRequestVO.getLibraryId(), UserEntityTypeEnum.MOVIE, userEntityRateRequestVO.getEntityId(), this.getUserId());
                    userEntity.setRate(userEntityRateRequestVO.getRate());
                    userEntityService.updateById(userEntity);
                }
                case TV -> {
                    UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityRateRequestVO.getLibraryId(), UserEntityTypeEnum.TV, userEntityRateRequestVO.getEntityId(), this.getUserId());
                    userEntity.setRate(userEntityRateRequestVO.getRate());
                    userEntityService.updateById(userEntity);
                }
                case CARTOON -> {
                    UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(
                            userEntityRateRequestVO.getLibraryId(), UserEntityTypeEnum.CARTOON,
                            userEntityRateRequestVO.getEntityId(),
                            this.getUserId());
                    userEntity.setRate(userEntityRateRequestVO.getRate());
                    userEntityService.updateById(userEntity);
                }
            }
        } else {
            switch (userEntityRateRequestVO.getTypeEnum()) {
                default -> {
                    UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityRateRequestVO.getLibraryId(), userEntityRateRequestVO.getTypeEnum(), userEntityRateRequestVO.getEntityId(), this.getUserId());
                    userEntity.setRate(userEntityRateRequestVO.getRate());
                    userEntityService.updateById(userEntity);
                }
            }
        }


        return success();
    }

    /**
     * 正在观看 （用于记录正在观看的点）
     */
    @PostMapping("viewing")
    @LogInterceptor.NoNeedLog
    public Result<Void> viewing(@RequestBody @Validated UserEntityViewingRequestVO userEntityViewingRequestVO) {
        userEntityViewingRequestVO.setUserId(this.getUserId());
        userEntityService.viewing(userEntityViewingRequestVO);
//        asyncHandleService.runSingleQueueTask((o) -> );
        return success();
    }

    /**
     * 设置观看的实体配置
     */
    @PostMapping("setting")
    public Result<Void> setting(@RequestBody @Validated UserEntitySettingUploadRequestVO userEntitySettingUploadRequestVO) {
        userEntitySettingUploadRequestVO.setUserId(this.getUserId());
        userEntityService.setting(userEntitySettingUploadRequestVO);
//        asyncHandleService.runSingleQueueTask((o) -> );
        return success();
    }

}
