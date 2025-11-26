package com.qihong.service;

import com.google.common.collect.Lists;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.MovieScraperMeta;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.api.DmmApi;
import com.qihong.utils.DateUtils;
import com.qihong.utils.HttpClientUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public abstract class DmmScraperService extends MovieScraperService {


    abstract DmmApi getApi();

    public boolean isSearchItem(String url) {
        return getApi().isSearchItem(url);
    }


    @Override
    public MovieScraperTypeEnum getScraperType() {

        return getApi().getScraperType();
    }


    @Data
    public static class ScraperData {
        private MovieScraperMeta movieScraperMeta;
        private XXXSearchVo detail;
        private Movie movie;

    }

    protected ThreadLocal<ScraperData> threadLocal = new ThreadLocal<>();

    private void clear() {
        threadLocal.remove();
    }

    @Override
    public SearchPage<? extends BaseMovieSearchVo> searchHandle(String keyword, Integer page) {
        HttpClientUtil.needProxy(true);
        return getApi().searchMovie(keyword, page);
    }

    @Override
    List<Tag> getTagList() {
        XXXSearchVo detail = getDetail();
        return detail.getTags()
                .stream()
                .filter(StringUtils::isNoneEmpty)
                .map(Tag::from)
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(tagService::checkDb)
                .collect(Collectors.toList());

    }

    @Override
    List<Actor> getProducerList() {
        return Lists.newArrayList(getDetail().getDirector())
                .stream()
                .filter(StringUtils::isNoneEmpty)
                .map(Actor::from)
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(v -> v.setRole("Director"))
                .peek(actorService::checkDb)
                .collect(Collectors.toList());
    }

    @Override
    List<Studio> getStudioList() {
        return Lists.newArrayList(getDetail().getStudio()).stream()
                .filter(StringUtils::isNoneEmpty)
                .map(Studio::from)
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(studioService::checkDb)
                .collect(Collectors.toList());
    }

    @Override
    List<Genre> getGenreList() {
        return getDetail().getGenres().stream()
                .filter(StringUtils::isNoneEmpty)
                .map(Genre::from)
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(genreService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Actor> getActorList() {
        return getDetail()
                .getActors()
                .stream()
                .filter(Objects::nonNull)
                .map(v -> {
                    Actor from = Actor.from(v);
                    try {
                        from.setDmmId(Integer.parseInt(v.getThirdId()));
                    } catch (Exception e) {
                        log.error("解析错误：{}", v.getThirdId());
                        throw e;
                    }
                    return from;
                })
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(actorService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Collections> getCollectionList(Integer libraryId) {
        return Lists.newArrayList(getDetail().getSet())
                .stream()
                .filter(StringUtils::isNoneEmpty)
                .map(v -> Collections.from(v, libraryId))
                .peek(v -> v.setType(1))
                .peek(collectionService::checkDb)
                .collect(Collectors.toList());
    }


    @Override
    String getMatchedId() {
        return get().getMovieScraperMeta().getTarget();
    }


    private ScraperData get() {
        return threadLocal.get();
    }

    private Movie getMovie() {
        return threadLocal.get().getMovie();
    }

    private XXXSearchVo getDetail() {
        return get().getDetail();
    }

    @Override
    void scraperStart(Movie movie, MovieScraperMeta movieScraperMeta) {
        XXXSearchVo detail = getApi().getDetail(movieScraperMeta.getTarget());
        ScraperData value = new ScraperData();
        value.setDetail(detail);
        value.setMovie(movie);
        value.setMovieScraperMeta(movieScraperMeta);
        threadLocal.set(value);
    }

    @Override
    String getTitle() {
        XXXSearchVo detail = getDetail();
        return detail.getTitle();
    }

    @Override
    String getRelease() {
        XXXSearchVo detail = getDetail();
        return detail.getReleaseDate();
    }

    @Override
    String getOriginalTitle() {
        XXXSearchVo detail = getDetail();
        return detail.getTitle();
    }

    @Override
    String getOriginalLanguage() {
        return "ja";
    }

    @Override
    void fillMovieCustomProperty(Movie movie) {
        XXXSearchVo detail = getDetail();
        try {
            if (!StringUtils.isEmpty(detail.getRuntime())) {
                movie.setRuntime(Integer.parseInt(detail.getRuntime()));
            }
        } catch (Exception e) {
            log.error("error is ", e);
        }
        movie.setDmmId(detail.getId());
        movie.setVideoId(getApi().handleId(detail.getId()));
        movie.setOriginalTitle(detail.getOriginalTitle());
        movie.setDmmRate(detail.getRate());
        try {
            movie.setYear(DateUtils.format(DateUtils.tryParse(detail.getReleaseDate(), "yyyy/MM/dd", "yyyy/MM/dd HH:mm"), "yyyy"));
        } catch (Exception e) {
            log.error("日期转换失败,value:{}", detail.getReleaseDate(), e);
            movie.setYear("unknown");
        }
        movie.setSortTitle(detail.getTitle());
        movie.setMatched(1);
    }

    @Override
    protected String getPlot() {
        return getDetail().getPlot();
    }

    @Override
    protected String getOutline() {
        return getDetail().getOutline();
    }

    @Override
    String getPosterUrl() {
        return getDetail().getPosterUrl();
    }

    @Override
    String getJacketImgUrl() {
        return getDetail().getBackgroundUrl();
    }


    @Override
    void scraperEnd() {
        clear();
    }

}
