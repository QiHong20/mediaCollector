package com.qihong.service;

import com.google.common.collect.Lists;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.MovieScraperMeta;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.api.Fc2ContentsMarketApi;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * fc2市场
 */
@Slf4j
@Service
public class Fc2ContentsMarketScraperService extends MovieScraperService {


    @Autowired
    private Fc2ContentsMarketApi api;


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
        return api.searchMovie(getFc2Id(keyword), page);
    }

    private static String getFc2Id(String title) {
        Pattern getTitle = Pattern.compile(".*?(\\d{4,}).*?", Pattern.DOTALL);
        Matcher matcher = getTitle.matcher(title);

        while (matcher.find()) {
            return StringUtils.trim(matcher.group(1));
        }
        return title;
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
        return getDetail().getActors().stream()
                .filter(Objects::nonNull)
                .map(Actor::from)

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
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.Fc2ContentsMarket;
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
        ScraperData value = new ScraperData();
        value.setMovie(movie);
        value.setMovieScraperMeta(movieScraperMeta);
        threadLocal.set(value);
        XXXSearchVo detail = api.getDetail(movieScraperMeta.getTarget());
        value.setDetail(detail);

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
    void fillMovieCustomProperty(Movie movie) {
        XXXSearchVo detail = getDetail();
        if (!StringUtils.isEmpty(detail.getRuntime())) {
            movie.setRuntime(Integer.parseInt(detail.getRuntime()));
        }
        movie.setVideoId(detail.getId());
        movie.setFc2Id(detail.getId());
        movie.setFc2Rate(detail.getRate());
        movie.setOriginalTitle(detail.getOriginalTitle());
        movie.setOutline(detail.getTitle());
        try {
            movie.setYear(detail.getYear());
        } catch (Exception e) {
            log.error("日期转换失败,value:{}", detail.getReleaseDate(), e);
            movie.setYear("unknown");
        }
        movie.setSortTitle(detail.getTitle());
        movie.setMatched(1);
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
    String getPosterUrl() {
        return getDetail().getBackgroundUrl();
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
