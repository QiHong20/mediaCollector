package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.model.enums.orderType.ActorOrderTypeEnum;
import com.qihong.model.mapper.ActorMapper;
import com.qihong.model.vo.ActorHeadImgUpdateRequestVO;
import com.qihong.model.vo.ActorVO;
import com.qihong.model.vo.MovieActorVO;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.TmdbActorDetailVO;
import com.qihong.service.*;
import com.qihong.service.api.DmmDvdApi;
import com.qihong.service.api.JavMooApi;
import com.qihong.service.api.WebScraperActorVO;
import com.qihong.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 */
@Service
@Slf4j
public class ActorServiceImpl extends ServiceImpl<ActorMapper, Actor>
        implements IActorService {

    @Autowired
    private IActorService actorService;

    @Autowired
    private IActorImagesResourceService actorImagesResourceService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private DmmDvdApi dmmDvdApi;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private JavMooApi javMooApi;

    @Autowired
    private IMovieActorService movieActorService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private TmdbBaseApi tmdbBaseApi;

    public static String tryToGetChinaName(String aliasListJson, String plot, String originalName, String placeOfBirth) {
        try {
            List<String> aliasList = JsonUtils.parse(aliasListJson, new TypeReference<List<String>>() {
            });
            String japName = null;
            String chineseName = null;
            String simpleChineseName = null;
            for (String alias : aliasList) {


                if (!StringUtils.isEmpty(plot)) {
                    if (TextUtils.isChinese(alias) && StringUtils.contains(TextUtils.nameHandle(plot), TextUtils.nameHandle(alias))) {
                        return alias;
                    }
                    String name = getNameByPlot(plot, alias);
                    if (!StringUtils.isEmpty(name)) {
                        return name;
                    }
                }


                alias = StringUtils.trim(alias);
                if (japName == null && TextUtils.isJapanese(alias)) {
                    japName = alias;
                }
                if (chineseName == null && TextUtils.isChinese(alias)) {
                    chineseName = alias;
                }
                if (TextUtils.isSimpleChinese(alias)) {
                    simpleChineseName = alias;
                }
            }

            if (!StringUtils.isEmpty(plot)) {
                String name = getNameByPlot(plot, originalName);
                if (!StringUtils.isEmpty(name)) {
                    return name;
                }
            }


            if (!StringUtils.isEmpty(simpleChineseName)) {
                return simpleChineseName;
            }
            if (!StringUtils.isEmpty(chineseName)) {
                return chineseName;
            }
            if (StringUtils.containsIgnoreCase(placeOfBirth, "Japan") && !StringUtils.isEmpty(japName)) {
                return japName;
            }
            if (StringUtils.containsIgnoreCase(placeOfBirth, "USA")) {
                return originalName;
            }
            return null;

        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    private static String getNameByPlot(String plot, String originalName) {

        Pattern compile1 = Pattern.compile("^\s*(.+?)（" + originalName + "）");
        Matcher matcher = compile1.matcher(plot);
        if (matcher.find()) {
            return matcher.group(1);
        }
//        休·杰克曼 (Hugh Jackman)
//        Pattern compile2 = Pattern.compile("^\s*(.+?)\s*\\(" + originalName + "\\)");
//        Matcher matcher2 = compile2.matcher(plot);
//        if (matcher2.find()) {
//            return matcher2.group(1);
//        }
        return null;

    }

    @Override
    public Actor getByTmdbId(Integer tmdbId) {
        return actorService.getOne(new QueryWrapper<Actor>().eq("tmdb_id", tmdbId));
    }

    @Override
    public List<Actor> list(ActorVO actorVO) {
        QueryWrapper<Actor> queryWrapper = this.getWrapper(actorVO);
        return actorService.list(queryWrapper);
    }


    @Override
    public Page<Actor> selectPage(Page<Actor> page, ActorVO actorVO) {
        QueryWrapper<Actor> queryWrapper = this.getWrapper(actorVO);
        return this.getBaseMapper().selectActiveList(page, queryWrapper, actorVO);
    }

    @Override
    public List<Actor> selectList(ActorVO actorVO) {
        QueryWrapper<Actor> queryWrapper = this.getWrapper(actorVO);
        return this.getBaseMapper().selectActiveList(queryWrapper, actorVO);
    }

    private QueryWrapper<Actor> getWrapper(ActorVO actorVO) {
        QueryWrapper<Actor> queryWrapper = new QueryWrapper<>();
        queryWrapper.like(StringUtils.isNotEmpty(actorVO.getName()), "`actor`.name", actorVO.getName());
        queryWrapper.like(StringUtils.isNotEmpty(actorVO.getKeyword()), "`actor`.name", actorVO.getKeyword());
        queryWrapper.apply("1=1");
        queryWrapper.eq(actorVO.getId() != null, "`actor`.id", actorVO.getId());
        if (actorVO.getLibraryId() != null) {
            Library library = libraryService.getById(actorVO.getLibraryId());
            switch (library.getTypeEnum()) {
                case MOVIE -> {
                    if (actorVO.getIsCast() != null) {
//                        if (actorVO.getIsCast()) {
//                            String sql = "\tselect a.actor_id from( " +
//                                    "\t  SELECT movie_actor.actor_id, " +
//                                    "         (@row_number := IF(@current_movie = movie_id, @row_number + 1, 1)) AS row_num, " +
//                                    "         (@current_movie := movie_id) AS movie_id " +
//                                    "  FROM movie_actor " +
//                                    "left join movie on  `movie`.id = `movie_actor`.movie_id " +
//                                    "where movie.library_id=" + actorVO.getLibraryId() +
//                                    "  ORDER BY movie_actor.movie_id,movie_actor.id " +
//                                    ")a where a.row_num <= 10";
//                            log.info("sql is {}", sql);
//                            queryWrapper.inSql("actor.id",
//                                    sql);
//                        } else {
//                            queryWrapper.notInSql("actor.id", "select distinct movie_actor.actor_id  from movie left join movie_actor on `movie`.id=`movie_actor`.movie_id where `movie`.library_id=" + actorVO.getLibraryId());
//                        }
                        if (actorVO.getIsCast()) {
                            queryWrapper.inSql("actor.id",
                                    "select movie_actor.actor_id from movie_actor where movie_actor.actor_id=actor.id and movie_actor.sort<=10 and movie_actor.library_id =" + actorVO.getLibraryId());
                        } else {
                            queryWrapper.notInSql("actor.id", "select distinct movie_actor.actor_id  from movie left join movie_actor on `movie`.id=`movie_actor`.movie_id where `movie`.library_id=" + actorVO.getLibraryId());
                        }

                    }
                    if (actorVO.getIsDirector() != null) {
                        String role = "'director'";
                        String sql = "select distinct movie_producer.producer_id  from movie left join movie_producer on `movie`.id=`movie_producer`.movie_id where `movie`.library_id=" + actorVO.getLibraryId() + " and movie_producer.role=" + role;
                        if (actorVO.getIsDirector()) {
                            queryWrapper.inSql("actor.id", sql);
                        } else {
                            queryWrapper.notInSql("actor.id", sql);
                        }
                    }
                    if (actorVO.getIsProducer() != null) {
                        String role = "'producer'";
                        String sql = "select distinct movie_producer.producer_id  from movie left join movie_producer on `movie`.id=`movie_producer`.movie_id where `movie`.library_id=" + actorVO.getLibraryId() + " and movie_producer.role=" + role;
                        if (actorVO.getIsProducer()) {
                            queryWrapper.inSql("actor.id", sql);
                        } else {
                            queryWrapper.notInSql("actor.id", sql);
                        }
                    }
                    if (actorVO.getIsWriter() != null) {
                        String role = "'writer'";
                        String sql = "select distinct movie_producer.producer_id  from movie left join movie_producer on `movie`.id=`movie_producer`.movie_id where `movie`.library_id=" + actorVO.getLibraryId() + " and movie_producer.role=" + role;
                        if (actorVO.getIsWriter()) {
                            queryWrapper.inSql("actor.id", sql);
                        } else {
                            queryWrapper.notInSql("actor.id", sql);
                        }
                    }

                }
                case TV -> {

                    if (actorVO.getIsCast() != null) {
                        if (actorVO.getIsCast()) {
//                            String sql = "\tselect a.actor_id from( " +
//                                    "\t  SELECT tv_actor.actor_id, " +
//                                    "         (@row_number := IF(@current_tv = tv_id, @row_number + 1, 1)) AS row_num, " +
//                                    "         (@current_tv := tv_id) AS tv_id " +
//                                    "  FROM tv_actor " +
//                                    "left join tv on  `tv`.id = `tv_actor`.tv_id " +
//                                    "where tv.library_id=" + actorVO.getLibraryId() +
//                                    "  ORDER BY tv_actor.tv_id,tv_actor.id " +
//                                    ")a where a.row_num <= 8";
//                            log.info("sql is {}", sql);
//                            queryWrapper.inSql("actor.id",
//                                    sql);

                            queryWrapper.inSql("actor.id",
                                    "select tv_actor.actor_id from tv_actor where tv_actor.actor_id=actor.id and tv_actor.sort<=8 and tv_actor.library_id =" + actorVO.getLibraryId());
                        } else {
                            queryWrapper.notInSql("actor.id", "select distinct tv_actor.actor_id  from tv left join tv_actor on `tv`.id=`tv_actor`.tv_id where `tv`.library_id=" + actorVO.getLibraryId());
                        }
                    }
                    if (actorVO.getIsDirector() != null) {
                        String role = "'director'";
                        String sql = "select distinct tv_producer.producer_id  from tv left join tv_producer on `tv`.id=`tv_producer`.tv_id where `tv`.library_id=" + actorVO.getLibraryId() + " and tv_producer.role=" + role;
                        if (actorVO.getIsDirector()) {
                            queryWrapper.inSql("actor.id", sql);
                        } else {
                            queryWrapper.notInSql("actor.id", sql);
                        }
                    }
                    if (actorVO.getIsProducer() != null) {
                        String role = "'producer'";
                        String sql = "select distinct tv_producer.producer_id  from tv left join tv_producer on `tv`.id=`tv_producer`.tv_id where `tv`.library_id=" + actorVO.getLibraryId() + " and tv_producer.role=" + role;
                        if (actorVO.getIsProducer()) {
                            queryWrapper.inSql("actor.id", sql);
                        } else {
                            queryWrapper.notInSql("actor.id", sql);
                        }
                    }
                    if (actorVO.getIsWriter() != null) {
                        String role = "'writer'";
                        String sql = "select distinct tv_producer.producer_id  from tv left join tv_producer on `tv`.id=`tv_producer`.tv_id where `tv`.library_id=" + actorVO.getLibraryId() + " and tv_producer.role=" + role;
                        if (actorVO.getIsWriter()) {
                            queryWrapper.inSql("actor.id", sql);
                        } else {
                            queryWrapper.notInSql("actor.id", sql);
                        }
                    }
                }
            }

        }


        if (!StringUtils.isEmpty(actorVO.getOrderType())) {
            ActorOrderTypeEnum orderTypeEnum = actorVO.getOrderTypeEnum();
            if (actorVO.getAsc()) {

//                wrapper.orderByAsc(orderTypeEnum.sql);
                queryWrapper.last(" order by " + orderTypeEnum.sql + " asc");
            } else {
//                wrapper.orderByDesc(orderTypeEnum.sql);
                queryWrapper.last(" order by " + orderTypeEnum.sql + " desc");
            }
        } else {
            queryWrapper.orderByDesc("`actor`.name");
        }

        if (actorVO.getLimit() != null) {
            queryWrapper.last("limit " + actorVO.getLimit());
        }


        return queryWrapper;
    }

    @Override
    public ResponseEntity<byte[]> getThumbResponse(Integer id, Integer width, Double quality) {
        Actor actor = actorService.getById(id);
        if (actor != null) {
            return resourceService.getImageByteData(actor.getThumbResourceUuid(), width, quality);
        }
        return null;
    }

    @Override
    @Transactional
    public void updateHeadImg(ActorHeadImgUpdateRequestVO actorHeadImgUpdateRequestVO) {
        ActorImagesResource actorImagesResource = actorImagesResourceService.getById(actorHeadImgUpdateRequestVO.getImageId());
        ValidateUtils.assertTrue(!Objects.equals(actorImagesResource.getSelected(), 1), "已经是头像");

        Actor actor = actorService.getById(actorHeadImgUpdateRequestVO.getId());
        resourceService.removeByUuid(actor.getThumbResourceUuid());
        actor.setThumbUrl(actorImagesResource.getUuid());
        actor.setThumbVersion(actor.getThumbVersion() + 1);
        actor.setThumbResourceUuid(UuidUtils.getStringUuid());
//        actor.setNeedDownloadThumb(1);
        actorService.updateById(actor);

        resourceService.newResource(ResourceSourceTypeEnum.ACTOR,
                actor.getThumbResourceUuid(),
                Base64.decodeBase64(actorImagesResource.getData()), ".webp");
        ActorImagesResource byActorIdAndSelectedWithoutData = actorImagesResourceService.getByActorIdAndSelectedWithoutData(actor.getId(), 1);
        byActorIdAndSelectedWithoutData.setSelected(0);
        actorImagesResourceService.updateById(byActorIdAndSelectedWithoutData);

        actorImagesResource.setSelected(1);
        actorImagesResourceService.updateById(actorImagesResource);
    }

    @Override
    public List<Actor> search(String keyword, Integer libraryId, Integer limit) {


        QueryWrapper<Actor> genreQueryWrapper = new QueryWrapper<>();
        genreQueryWrapper.and(v -> v.or(vv -> vv.isNotNull("movie_actor.id")).or(vv -> vv.isNotNull("tv_actor.id")));
        if (libraryId != null) {
            genreQueryWrapper.and(v -> v.or(vv -> vv.eq("movie.library_id", libraryId)).or(vv -> vv.eq("tv.library_id", libraryId)));
        }

        genreQueryWrapper.and(v -> v.or(vv -> vv.like("actor.name", keyword)).or(vv -> vv.like("actor.original_name", keyword)));

        genreQueryWrapper.groupBy("actor.id");

        genreQueryWrapper.last("limit " + limit);

        return this.getBaseMapper().search(genreQueryWrapper);
    }

    @Override
    public void refreshInfo(Integer actorId) {
        Actor actor = actorService.getById(actorId);
        switch (actor.getScraperTypeEnum()) {
            case TMDB -> {
                log.info("正在重新获取{}的详情", actor.getName());
                TmdbActorDetailVO actorDetail = tmdbBaseApi.getActorDetail(actor.getTmdbId());
                actor.setAlias(JsonUtils.toJson(actorDetail.getAlsoKnownAs()));
                actor.setBirthday(actorDetail.getBirthday());
                actor.setDeathday(actorDetail.getDeathDay());
                actor.setOriginalName(actorDetail.getName());
                actor.setPlaceOfBirth(actorDetail.getPlaceOfBirth());
                actor.setSex(Objects.equals(actorDetail.getGender(), 2) ? "男" : "女");
                //        TmdbActorTranslationVO actorDetailTranslation = tmdbBaseApi.getActorDetailTranslation(actor.getTmdbId());
                //        if (actorDetailTranslation != null) {
                //            TmdbActorTranslationVO.TranslateVO langTranslations = actorDetailTranslation.getLangTranslations();
                //            if (langTranslations != null) {
                //                actor.setPlot(langTranslations.getData().getBiography());
                //            }
                //        }
                actor.setPlot(actorDetail.getBiography());
                actor.setName(tryToGetChinaName(actor.getAlias(), actor.getPlot(), actor.getOriginalName(), actor.getPlaceOfBirth()));
                actorService.updateById(actor);
                log.info("重新获取{}的详情成功", actor.getName());
            }
            case DMM_DVD, DMM, DMM_ANIMATE, DMM_DIGITAL_ANIMATE, DMM_DIGITAL_VIDEO, DMM_DOUJIN, DMM_MONO_DOUJIN,
                 DMM_RENTAL, DMM_MonthlyAnimech -> {
                Integer dmmId = actor.getDmmId();
                WebScraperActorVO actorDetail = dmmDvdApi.getActorDetail(dmmId.toString());

                if (StringUtils.isNotEmpty(actorDetail.getUrl()) && !StringUtils.equals(actor.getThumbUrl(), actorDetail.getUrl())) {
                    //刷新头像
                    resourceService.removeByUuid(actor.getThumbResourceUuid());
                    actor.setThumbUrl(actorDetail.getUrl());
                    actor.setNeedDownloadThumb(1);
                    actor.setThumbResourceUuid("");
                }


                BeanUtils.copy(actorDetail, actor);
                actorService.updateById(actor);
            }
            case JAVMOO -> {
                String thirdId = actor.getThirdId();
                if (StringUtils.isEmpty(thirdId)) {
                    //重新获取人物id
                    log.info("正在重新获取{}的第三方id", actor.getName());
                    MovieActorVO movieActorVO = new MovieActorVO();
                    movieActorVO.setActorId(actorId);

                    List<MovieActor> movieActors = movieActorService.selectAllList(movieActorVO);
                    boolean isMatch = false;
                    for (MovieActor movieActor : movieActors) {
                        Movie movie = movieService.getById(movieActor.getMovieId());
                        if (movie == null) {
                            continue;
                        }
                        if (movie.getScraperTypeEnum() != MovieScraperTypeEnum.JAVMOO) {
                            continue;
                        }

                        XXXSearchVo detail = javMooApi.getDetail(movie.getMatchedId());
                        if (detail == null) {
                            continue;
                        }
                        for (WebScraperActorVO detailActor : detail.getActors()) {
                            if (StringUtils.equals(detailActor.getName(), actor.getName())) {
                                //重新设置第三方id
                                actor.setThirdId(detailActor.getThirdId());
                                actorService.updateById(actor);
                                isMatch = true;
                                log.info("重新获取{}的第三方id成功", actor.getName());
                                break;
                            }
                        }
                        if (isMatch) {
                            break;
                        }
                    }
                }
                if (StringUtils.isEmpty(actor.getThirdId())) {
                    log.error("未找到演员信息:{}", actor.getName());
                    return;
                }
                String name = actor.getName();
                //获取人物信息
                log.info("正在获取{}的个人信息", name);
                WebScraperActorVO actorDetail = javMooApi.getActorDetail(actor.getThirdId());
                BeanUtils.copy(actorDetail, actor);
                actorService.updateById(actor);
                log.info("获取{}的个人信息成功", name);
            }
        }


    }

    @Override
    public Actor getByNameAndScraperType(String name, Integer scraperType) {
        return actorService.getOne(new QueryWrapper<Actor>().eq("name", name).eq("scraper_type", scraperType));

    }

    @Override
    public Actor getByName(String name) {
        return actorService.getOne(new QueryWrapper<Actor>().eq("name", name).isNull("tmdb_id"));
    }

    @Override
    public void checkDb(Actor actor) {
        if (actor == null) {
            return;
        }
        if (actor.getId() != null) {
            return;
        }
        Actor actorDb;
        if (actor.getTmdbId() != null) {
            actorDb = actorService.getByTmdbId(actor.getTmdbId());
        } else {
            actorDb = actorService.getByName(actor.getName());
        }

        if (actorDb == null) {
            if (StringUtils.isNotEmpty(actor.getThumbUrl())) {
                actor.setNeedDownloadThumb(1);
            }
            actorService.save(actor);
        } else {
            if (actorDb.getScraperTypeEnum() == MovieScraperTypeEnum.JAVMOO && actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM_DVD) {
                actorDb.setDmmId(actor.getDmmId());
                actorDb.setScraperType(actor.getScraperTypeEnum().getType());
                actorService.updateById(actorDb);

                asyncHandleService.runDataUpdateFfmpegTask((o) -> {
                    try {
                        Thread.sleep(15000);
                    } catch (Exception e) {

                    }
                    actorService.refreshInfo(actorDb.getId());
                });

            }

            if (actorDb.getScraperTypeEnum() == MovieScraperTypeEnum.Getchu &&
                    (actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM_ANIMATE ||
                            actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM_RENTAL ||
                            actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM_DOUJIN ||
                            actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM_DIGITAL_ANIMATE ||
                            actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM_MONO_DOUJIN ||
                            actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM_MonthlyAnimech ||
                            actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM_DIGITAL_VIDEO ||
                            actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM ||
                            actor.getScraperTypeEnum() == MovieScraperTypeEnum.DMM_DVD
                    )

            ) {
                actorDb.setDmmId(actor.getDmmId());
                actorDb.setScraperType(actor.getScraperTypeEnum().getType());
                actorService.updateById(actorDb);

                asyncHandleService.runDataUpdateFfmpegTask((o) -> {
                    try {
                        Thread.sleep(15000);
                    } catch (Exception e) {

                    }
                    actorService.refreshInfo(actorDb.getId());
                });

            }

            if (StringUtils.isEmpty(actorDb.getThumbUrl()) && !StringUtils.isEmpty(actor.getThumbUrl())) {
                actorDb.setThumbUrl(actor.getThumbUrl());
                actorService.updateById(actorDb);
            }

            actor.setId(actorDb.getId());
        }
    }
}




