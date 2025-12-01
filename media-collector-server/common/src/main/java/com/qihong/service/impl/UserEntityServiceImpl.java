package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.*;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.model.mapper.UserEntityMapper;
import com.qihong.model.vo.UserEntitySettingUploadRequestVO;
import com.qihong.model.vo.UserEntityViewingRequestVO;
import com.qihong.model.vo.UserStatisticsVO;
import com.qihong.service.*;
import com.qihong.utils.DateUtils;
import com.qihong.utils.JsonUtils;
import com.qihong.utils.SubjectUtils;
import com.qihong.utils.ValidateUtils;
import com.qihong.websocket.WebsocketService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * @author lovec
 * @description 针对表【user_entity】的数据库操作Service实现
 * @createDate 2022-08-29 21:36:49
 */
@Service
public class UserEntityServiceImpl extends ServiceImpl<UserEntityMapper, UserEntity>
        implements IUserEntityService {

    @Autowired
    private IUserEntityService userEntityService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private IMovieFileService movieFileService;


    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;


    @Autowired
    private IViewLogService viewLogService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private WebsocketService websocketService;

    @Override
    @Transactional
    public UserEntity getByLibraryIdAndTypeAndEntityIdAndUserId(Integer libraryId, UserEntityTypeEnum userEntityTypeEnum, Integer entityId, Integer userId) {
        ValidateUtils.notNull(userEntityTypeEnum, "未知的类型");
        UserEntity userEntity = userEntityService.getOne(new QueryWrapper<UserEntity>()
                .eq(libraryId != null, "library_id", libraryId)
                .eq("type", userEntityTypeEnum.type)
                .eq("entity_id", entityId)
                .eq("user_id", userId));

        if (userEntity == null) {
            userEntity = new UserEntity();
            userEntity.setEntityId(entityId);
            userEntity.setUserId(userId);
            userEntity.setType(userEntityTypeEnum.type);
            userEntity.setLibraryId(libraryId);
            userEntityService.save(userEntity);
            userEntity = userEntityService.getOne(new QueryWrapper<UserEntity>()
                    .eq(libraryId != null, "library_id", libraryId)
                    .eq("entity_id", entityId)
                    .eq("type", userEntityTypeEnum.type)
                    .eq("user_id", userId));
        }

        return userEntity;
    }

    @Override
    @Transactional
    public void viewedCartoon(Integer cartoonId, Integer userId) {
        Cartoon cartoon = cartoonService.getById(cartoonId);

        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(cartoon.getLibraryId(),
                UserEntityTypeEnum.CARTOON,
                cartoon.getId(),
                userId);
        this.viewed(userEntity);
//        asyncHandleService.waitTimeAsyncHandle(o -> socketIoService.notifyRefreshInfo("cartoon",cartoonId), 1000);
    }

    @Override
    public void unViewedCartoon(Integer cartoonId, Integer userId) {
        Cartoon cartoon = cartoonService.getById(cartoonId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(cartoon.getLibraryId(),
                UserEntityTypeEnum.CARTOON,
                cartoon.getId(),
                userId);
        this.unViewed(userEntity);

//        asyncHandleService.waitTimeAsyncHandle(o -> socketIoService.notifyRefreshInfo("cartoon",cartoonId), 1000);
    }

    @Override
    public void viewedMovie(Integer movieId, Integer userId) {
        Movie movie = movieService.getById(movieId);
        ValidateUtils.notNull(movie, "未找到该影片");
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(movie.getLibraryId(),
                UserEntityTypeEnum.MOVIE,
                movie.getId(),
                userId);
        this.viewed(userEntity);
    }

    @Override
    public void unViewedMovie(Integer movieId, Integer userId) {
        Movie movie = movieService.getById(movieId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(movie.getLibraryId(),
                UserEntityTypeEnum.MOVIE,
                movie.getId(),
                userId);
        this.unViewed(userEntity);
    }

    @Override
    public void unViewedTv(Integer tvId, Integer userId) {
        Tv tv = tvService.getById(tvId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tv.getLibraryId(),
                UserEntityTypeEnum.TV,
                tv.getId(),
                userId);
        this.unViewed(userEntity);
        //子剧集全部未看
        List<TvSeason> tvSeasonList = tvSeasonService.selectByTvId(tvId);
        tvSeasonList.forEach(v -> userEntityService.unViewedTvSeason(v.getId(), userId));

    }

    @Override
    public void viewedTv(Integer tvId, Integer userId) {
        Tv tv = tvService.getById(tvId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tv.getLibraryId(),
                UserEntityTypeEnum.TV,
                tv.getId(),
                userId);
        this.viewed(userEntity);
        //子剧集全部未看
        List<TvSeason> tvSeasonList = tvSeasonService.selectByTvId(tvId);
        tvSeasonList.forEach(v -> userEntityService.viewedTvSeason(v.getId(), userId, false));

    }

    @Override
    public void viewedTvSeason(Integer tvSeasonId, Integer userId) {
        viewedTvSeason(tvSeasonId, userId, true);
    }

    @Override
    public void viewedTvSeason(Integer tvSeasonId, Integer userId, Boolean needSetChildViewTime) {
        TvSeason tvSeason = tvSeasonService.getById(tvSeasonId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tvSeason.getLibraryId(),
                UserEntityTypeEnum.TV_SEASON,
                tvSeason.getId(),
                userId);
        this.viewed(userEntity, needSetChildViewTime);
        //子剧集全部未看
        List<TvEpisode> tvEpisodeList = tvEpisodeService.selectBySeasonId(tvSeasonId);
        tvEpisodeList.forEach(v -> userEntityService.viewedTvEpisode(v.getId(), userId, false));
    }


    @Override
    public void unViewedTvSeason(Integer tvSeasonId, Integer userId) {
        TvSeason tvSeason = tvSeasonService.getById(tvSeasonId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tvSeason.getLibraryId(),
                UserEntityTypeEnum.TV_SEASON,
                tvSeason.getId(),
                userId);
        this.unViewed(userEntity);
        //子剧集全部未看
        List<TvEpisode> tvEpisodeList = tvEpisodeService.selectBySeasonId(tvSeasonId);
        tvEpisodeList.forEach(v -> userEntityService.unViewedTvEpisode(v.getId(), userId));


    }

    @Override
    public void viewedTvEpisode(Integer tvEpisodeId, Integer userId, Boolean needSetViewTime) {
        TvEpisode tvEpisode = tvEpisodeService.getById(tvEpisodeId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tvEpisode.getLibraryId(),
                UserEntityTypeEnum.TV_EPISODE,
                tvEpisode.getId(),
                userId);
        this.viewed(userEntity, needSetViewTime);
    }

    @Override
    public void viewedTvEpisode(Integer tvEpisodeId, Integer userId) {

        viewedTvEpisode(tvEpisodeId, userId, true);
    }


    @Override
    public void unViewedTvEpisode(Integer tvEpisodeId, Integer userId) {
        TvEpisode tvEpisode = tvEpisodeService.getById(tvEpisodeId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tvEpisode.getLibraryId(),
                UserEntityTypeEnum.TV_EPISODE,
                tvEpisode.getId(),
                userId);
        this.unViewed(userEntity);
    }

    private void viewed(UserEntity userEntity) {
        viewed(userEntity, true);
    }


    private void viewed(UserEntity userEntity, Boolean needSetViewTime) {
        userEntity.setViewCount(userEntity.getViewCount() + 1);
        userEntity.setViewed(1);
        userEntity.setViewedTime(new Date());
        if (needSetViewTime) {
            userEntity.setLastViewTime(new Date());
        }
        userEntityService.updateById(userEntity);
    }

    private void unViewed(UserEntity userEntity) {
        userEntity.setViewed(0);
        userEntityService.updateById(userEntity);
    }

    @Override
    @Transactional
    public void viewing(UserEntityViewingRequestVO userEntityViewingRequestVO) {
        Library library = libraryService.getById(userEntityViewingRequestVO.getLibraryId());
        if (library.getTypeEnum() == LibraryTypeEnum.MOVIE || library.getTypeEnum() == LibraryTypeEnum.TV) {
            this.viewingVideo(userEntityViewingRequestVO);
        } else {
            this.viewingCartoon(userEntityViewingRequestVO);
        }
    }

    private void viewingCartoon(UserEntityViewingRequestVO userEntityViewingRequestVO) {
        MovieFile byId = movieFileService.getById(userEntityViewingRequestVO.getEntityId());
        if (byId == null) {
            return;
        }
        if (byId.getMovieFileTypeEnum() == MovieFileTypeEnum.VIDEO) {
            return;
        }

        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityViewingRequestVO.getLibraryId(),
                UserEntityTypeEnum.CARTOON,
                userEntityViewingRequestVO.getEntityId(),
                userEntityViewingRequestVO.getUserId());
        userEntity.setLastViewPoint(userEntityViewingRequestVO.getViewPoint());
        userEntity.setViewedPercent(this.getCartoonViewedPercent(userEntityViewingRequestVO.getEntityId(), userEntityViewingRequestVO.getViewPoint()));
        if (userEntity.getViewedPercent() > 0.9) {
            userEntity.setViewed(1);
            userEntity.setViewedTime(new Date());
            userEntity.setViewedPercent(0.0d);
        } else {
            userEntity.setViewed(-1);
        }
        userEntity.setLastViewTime(new Date());
        userEntityService.updateById(userEntity);

        Cartoon cartoon = cartoonService.getById(userEntityViewingRequestVO.getEntityId());
        addViewCartoonLog(cartoon.getLibraryId(), userEntityViewingRequestVO.getUserId(), cartoon);
        if (Objects.equals(cartoon.getType(), CartoonTypeEnum.EPISODE.getType())) {
            UserEntity userEntityParent = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityViewingRequestVO.getLibraryId(),
                    UserEntityTypeEnum.PARENT_CARTOON,
                    cartoon.getParentId(),
                    userEntityViewingRequestVO.getUserId());
            userEntityParent.setLastViewPoint(userEntityViewingRequestVO.getEntityId().toString());
            userEntityParent.setLastViewTime(new Date());
            userEntityService.updateById(userEntityParent);
        }
    }


    private void viewingVideo(UserEntityViewingRequestVO userEntityViewingRequestVO) {
        Library library = libraryService.getById(userEntityViewingRequestVO.getLibraryId());
        UserEntity movieFileUserEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityViewingRequestVO.getLibraryId(),
                UserEntityTypeEnum.MOVIE_FILE,
                userEntityViewingRequestVO.getEntityId(),
                userEntityViewingRequestVO.getUserId());
        movieFileUserEntity.setLastViewPoint(userEntityViewingRequestVO.getViewPoint());
        movieFileUserEntity.setViewedPercent(this.getMovieViewedPercent(userEntityViewingRequestVO.getEntityId(), userEntityViewingRequestVO.getViewPoint()));
        if (movieFileUserEntity.getViewedPercent() > 0.85) {
            movieFileUserEntity.setViewed(1);
            movieFileUserEntity.setViewedTime(new Date());
            movieFileUserEntity.setViewedPercent(0.0d);
        } else {
            movieFileUserEntity.setViewed(-1);
        }
        movieFileUserEntity.setLastViewTime(new Date());
        userEntityService.updateById(movieFileUserEntity);

        switch (library.getTypeEnum()) {
            case MOVIE -> {
                MovieFile movieFile = movieFileService.getById(userEntityViewingRequestVO.getEntityId());
                //添加影片的观看点
                UserEntity userEntityParent = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityViewingRequestVO.getLibraryId(),
                        UserEntityTypeEnum.MOVIE,
                        movieFile.getMovieId(),
                        userEntityViewingRequestVO.getUserId());
                userEntityParent.setLastViewPoint(userEntityViewingRequestVO.getEntityId().toString());
                userEntityParent.setLastViewTime(new Date());
                userEntityParent.setViewedPercent(movieFileUserEntity.getViewedPercent());
                userEntityParent.setViewed(movieFileUserEntity.getViewed());
                userEntityService.updateById(userEntityParent);

                this.addViewMovieLog(movieFile.getLibraryId(), userEntityViewingRequestVO.getUserId(), movieFile);


            }
            case TV -> {
                MovieFile movieFile = movieFileService.getById(userEntityViewingRequestVO.getEntityId());
                //添加电视剧的观看点
                UserEntity userEntityParent = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityViewingRequestVO.getLibraryId(),
                        UserEntityTypeEnum.TV,
                        movieFile.getTvId(),
                        userEntityViewingRequestVO.getUserId());
                userEntityParent.setLastViewPoint(movieFile.getTvSeasonId().toString());
                userEntityParent.setLastViewTime(new Date());
                userEntityParent.setViewed(-1);
                userEntityParent.setViewedPercent(this.getTvViewedPercent(movieFile.getTvId(), userEntityViewingRequestVO.getUserId()));
                userEntityService.updateById(userEntityParent);

                //添加电视剧季的观看点
                UserEntity userEntityParent2 = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityViewingRequestVO.getLibraryId(),
                        UserEntityTypeEnum.TV_SEASON,
                        movieFile.getTvSeasonId(),
                        userEntityViewingRequestVO.getUserId());
                userEntityParent2.setLastViewPoint(movieFile.getTvEpisodeId().toString());
                userEntityParent2.setLastViewTime(new Date());
                userEntityParent2.setViewed(-1);
                userEntityParent.setViewedPercent(this.getTvSeasonViewedPercent(movieFile.getTvSeasonId(), userEntityViewingRequestVO.getUserId()));
                userEntityService.updateById(userEntityParent2);

                //添加电视剧季集的观看点
                UserEntity userEntityParent3 = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(userEntityViewingRequestVO.getLibraryId(),
                        UserEntityTypeEnum.TV_EPISODE,
                        movieFile.getTvEpisodeId(),
                        userEntityViewingRequestVO.getUserId());
                userEntityParent3.setLastViewPoint(userEntityViewingRequestVO.getEntityId().toString());
                userEntityParent3.setViewedPercent(movieFileUserEntity.getViewedPercent());
                userEntityParent3.setLastViewTime(new Date());
                userEntityParent3.setViewed(movieFileUserEntity.getViewed());
                userEntityService.updateById(userEntityParent3);
                this.addViewMovieLog(movieFile.getLibraryId(), userEntityViewingRequestVO.getUserId(), movieFile);


            }


        }
    }

    /**
     * 获取已看的百分比
     */
    @Override
    public Double getMovieViewedPercent(Integer movieFileId, String viewPoint) {
        try {
            VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFileId);

            double now = Double.parseDouble(viewPoint);

            return now / videoInfo.getDurationInSeconds();
        } catch (Exception e) {
            return 0.0d;
        }
    }


    /**
     * 获取已看的百分比
     */
    private Double getTvViewedPercent(Integer tvId, Integer userId) {
        try {
            List<TvEpisode> tvEpisodeList = tvEpisodeService.selectByTvId(tvId);
            long viewedCount = userEntityService.countViewedCount(UserEntityTypeEnum.TV_EPISODE, tvEpisodeList.stream().map(TvEpisode::getId).toList(), userId);
            return viewedCount / (tvEpisodeList.size() * 1.0D);
        } catch (Exception e) {
            return 0.0d;
        }
    }


    /**
     * 获取已看的百分比
     */
    private Double getTvSeasonViewedPercent(Integer tvSeasonId, Integer userId) {
        try {
            List<TvEpisode> tvEpisodeList = tvEpisodeService.selectBySeasonId(tvSeasonId);
            long viewedCount = userEntityService.countViewedCount(UserEntityTypeEnum.TV_EPISODE, tvEpisodeList.stream().map(TvEpisode::getId).toList(), userId);
            return viewedCount / (tvEpisodeList.size() * 1.0D);
        } catch (Exception e) {
            return 0.0d;
        }
    }

    @Override
    public long countViewedCount(UserEntityTypeEnum userEntityTypeEnum, List<Integer> entityIdList, Integer userId) {
        if (CollectionUtils.isEmpty(entityIdList)) {
            return 0;
        }
        return userEntityService.count(new QueryWrapper<UserEntity>()
                .in("entity_id", entityIdList)
                .eq("user_id", userId)
                .eq(userEntityTypeEnum != null, "type", userEntityTypeEnum != null ? userEntityTypeEnum.type : null));
    }

    @Override
    public UserStatisticsVO getUserStatistics(Integer userId, List<Integer> libraryIdList) {
        QueryWrapper<UserEntity> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.eq("user_id", userId);
        objectQueryWrapper.in(CollectionUtils.isNotEmpty(libraryIdList), "user_entity.library_id", libraryIdList);
        objectQueryWrapper.and(v -> v.or(vv -> vv.eq("viewed", 1)).or(vv -> vv.isNotNull("last_view_time")));
        return this.getBaseMapper().getUserStatistics(objectQueryWrapper);
    }

    @Override
    public List<UserEntity> getUserViewHistory(Integer userId, List<Integer> libraryIdList) {

        QueryWrapper<UserEntity> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.eq("user_id", userId);
        objectQueryWrapper.in("`user_entity`.type", Stream.of(UserEntityTypeEnum.MOVIE, UserEntityTypeEnum.TV, UserEntityTypeEnum.TV_SEASON, UserEntityTypeEnum.TV_EPISODE, UserEntityTypeEnum.CARTOON)
                .map(v -> v.type)
                .toList());
        objectQueryWrapper.isNotNull("`user_entity`.last_view_time");
        objectQueryWrapper.eq("`user_entity`.viewed", 1);
        objectQueryWrapper.orderByDesc("user_entity.last_view_time");
        objectQueryWrapper.in(CollectionUtils.isNotEmpty(libraryIdList), "user_entity.library_id", libraryIdList);

        return this.getBaseMapper().getUserViewHistory(objectQueryWrapper);
    }

    @Override
    public void setting(UserEntitySettingUploadRequestVO userEntitySettingUploadRequestVO) {
        LambdaUpdateWrapper<UserEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserEntity::getLibraryId, userEntitySettingUploadRequestVO.getLibraryId());
        wrapper.eq(UserEntity::getEntityId, userEntitySettingUploadRequestVO.getEntityId());
        wrapper.set(UserEntity::getViewConfigJson, JsonUtils.toJson(userEntitySettingUploadRequestVO.getConfig()));
        userEntityService.update(wrapper);
    }

    /**
     * 获取已看的百分比
     */
    @Override
    public Double getCartoonViewedPercent(Integer cartoonId, String viewPoint) {
        try {
            List<MovieFile> cartoonPageList = movieFileService.selectByCartoonId(cartoonId);

            Integer pageId = Integer.parseInt(viewPoint);

            int now = 1;
            for (MovieFile cartoonPage : cartoonPageList) {
                if (Objects.equals(cartoonPage.getId(), pageId)) {
                    break;
                }
                now++;
            }


            return now * 1.0D / cartoonPageList.size();

        } catch (Exception e) {
            return 0.0d;
        }

    }

    private void addViewMovieLog(Integer libraryId, Integer userId, MovieFile movieFile) {
        ViewLog dbViewLog = viewLogService.getLastByMovieFileIdAndUserId(movieFile.getId(), userId);
        if (dbViewLog != null && DateUtils.minutesBetween(dbViewLog.getEndTime(), new Date()) <= 30) {
            dbViewLog.setEndTime(new Date());
            viewLogService.updateById(dbViewLog);
            return;
        }
        ViewLog viewLog = new ViewLog();
        viewLog.setUserId(userId);
        viewLog.setLibraryId(libraryId);
        viewLog.setMovieId(movieFile.getMovieId());
        viewLog.setTvId(movieFile.getTvId());
        viewLog.setTvSeasonId(movieFile.getTvSeasonId());
        viewLog.setTvEpisodeId(movieFile.getTvEpisodeId());
        viewLog.setMovieFileId(movieFile.getId());
        viewLog.setStartTime(new Date());
        viewLog.setEndTime(new Date());
        viewLog.setOs(SubjectUtils.getOs());
        viewLog.setPlatform(SubjectUtils.getPlatform());
        viewLog.setDeviceName(SubjectUtils.getDeviceName());

        viewLogService.save(viewLog);
    }

    private void addViewCartoonLog(Integer libraryId, Integer userId, Cartoon cartoon) {
        ViewLog dbViewLog = viewLogService.getLastByCartoonIdAndUserId(cartoon.getId(), userId);
        if (dbViewLog != null && DateUtils.minutesBetween(dbViewLog.getCreateTime(), new Date()) <= 5) {
            dbViewLog.setEndTime(new Date());
            viewLogService.updateById(dbViewLog);
            return;
        }
        ViewLog viewLog = new ViewLog();
        viewLog.setUserId(userId);
        viewLog.setLibraryId(libraryId);
        viewLog.setCartoonId(cartoon.getId());
        viewLog.setStartTime(new Date());
        viewLog.setEndTime(new Date());
        viewLog.setOs(SubjectUtils.getOs());
        viewLog.setPlatform(SubjectUtils.getPlatform());
        viewLog.setDeviceName(SubjectUtils.getDeviceName());
        viewLogService.save(viewLog);
    }
}




