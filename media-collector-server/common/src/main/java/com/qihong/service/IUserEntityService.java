package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.UserEntity;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.model.vo.UserEntitySettingUploadRequestVO;
import com.qihong.model.vo.UserEntityViewingRequestVO;
import com.qihong.model.vo.UserStatisticsVO;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【user_entity】的数据库操作Service
 * @createDate 2022-08-29 21:36:49
 */
public interface IUserEntityService extends IService<UserEntity> {

    UserEntity getByLibraryIdAndTypeAndEntityIdAndUserId(Integer libraryId, UserEntityTypeEnum userEntityTypeEnum, Integer entityId, Integer userId);

    void viewedCartoon(Integer id, Integer userId);

    void viewing(UserEntityViewingRequestVO userEntityViewingRequestVO);

    void unViewedCartoon(Integer id, Integer userId);

    Double getMovieViewedPercent(Integer movieFileId, String viewPoint);

    Double getCartoonViewedPercent(Integer movieFileId, String viewPoint);

    void viewedMovie(Integer movieId, Integer userId);

    void unViewedMovie(Integer movieId, Integer userId);

    void unViewedTv(Integer tvId, Integer userId);

    void viewedTv(Integer tvId, Integer userId);

    void viewedTvSeason(Integer tvSeasonId, Integer userId);

    void viewedTvEpisode(Integer tvEpisodeId, Integer userId, Boolean needSetViewTime);

    void viewedTvEpisode(Integer tvEpisodeId, Integer userId);

    void viewedTvSeason(Integer tvSeasonId, Integer userId, Boolean needSetViewTime);

    void unViewedTvSeason(Integer tvSeasonId, Integer userId);

    void unViewedTvEpisode(Integer tvEpisodeId, Integer userId);

    long countViewedCount(UserEntityTypeEnum tvSeason, List<Integer> entityIdList, Integer userId);


    UserStatisticsVO getUserStatistics(Integer userId, List<Integer> libraryIdList);

    List<UserEntity> getUserViewHistory(Integer userId, List<Integer> libraryIdList);

    void setting(UserEntitySettingUploadRequestVO userEntitySettingUploadRequestVO);

}
