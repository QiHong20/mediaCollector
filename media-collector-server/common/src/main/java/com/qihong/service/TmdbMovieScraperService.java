package com.qihong.service;

import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.enums.TmdbImageSizeEnum;
import com.qihong.model.vo.MovieScraperMeta;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.model.vo.search.tmdb.TmdbMovieCreditVo;
import com.qihong.model.vo.search.tmdb.TmdbMovieDetailVo;
import com.qihong.model.vo.search.tmdb.TmdbMovieKeywordsVo;
import com.qihong.utils.DateUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TmdbMovieScraperService extends MovieScraperService {
    @Autowired
    private TmdbBaseApi api;


    @Data
    public static class TmdbScraperData {
        private MovieScraperMeta movieScraperMeta;
        /**
         * 演员工作人员
         */
        private TmdbMovieCreditVo movieCredits;
        /**
         * 关键词相关
         */
        private TmdbMovieKeywordsVo movieKeywords;
        /**
         * 详情
         */
        private TmdbMovieDetailVo movieDetail;
    }

    private ThreadLocal<TmdbScraperData> threadLocal = new ThreadLocal<>();

    private TmdbScraperData get() {
        return threadLocal.get();
    }

    private void clear() {
        threadLocal.remove();
    }

    private TmdbScraperData getScraperData() {
        return threadLocal.get();
    }


    @Override
    public SearchPage<? extends BaseMovieSearchVo> searchHandle(String keyword, Integer page) {
        return api.searchMovie(keyword, page);
    }

    @Override
    List<Tag> getTagList() {
        return getTmdbKeyword().getKeywords().stream().map(Tag::from).peek(tagService::checkDb).collect(Collectors.toList());

    }

    @Override
    String getMatchedId() {
        return get().getMovieScraperMeta().getTarget();
    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.TMDB;
    }

    @Override
    List<Actor> getProducerList() {
        return getTmdbMovieCredit().getCrew().stream().map(TmdbMovieCreditVo.Crew::toProducer).peek(actorService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Studio> getStudioList() {
        return getTmdbMovieDetail().getProductionCompanies().stream().map(Studio::from).peek(studioService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Genre> getGenreList() {
        return getTmdbMovieDetail().getGenres().stream().map(Genre::from).peek(genreService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Actor> getActorList() {
        return getTmdbMovieCredit().getCast().stream()
                .map(TmdbMovieCreditVo.Cast::toActor)
                .peek(actorService::checkDb)
                .collect(Collectors.toList());
    }

    @Override
    public byte[] getPosterImgBytes(String url) {
        return api.getImageData(url, TmdbImageSizeEnum.w500);
    }

    public byte[] getPosterImgBytes(String url, TmdbImageSizeEnum size) {
        return api.getImageData(url, size);
    }

    @Override
    List<Collections> getCollectionList(Integer libraryId) {
        return new ArrayList<>();
    }

    private TmdbMovieCreditVo getTmdbMovieCredit() {
        return getScraperData().getMovieCredits();
    }

    private TmdbMovieKeywordsVo getTmdbKeyword() {
        return getScraperData().getMovieKeywords();
    }

    private TmdbMovieDetailVo getTmdbMovieDetail() {
        return getScraperData().getMovieDetail();
    }

    @Override
    void scraperStart(Movie movie, MovieScraperMeta movieScraperMeta) {
        int tmdbId = Integer.parseInt(movieScraperMeta.getTarget());
        TmdbScraperData value = new TmdbScraperData();
        value.setMovieScraperMeta(movieScraperMeta);
        value.setMovieCredits(api.getMovieCredits(tmdbId));
        value.setMovieKeywords(api.getMovieKeywords(tmdbId));
        value.setMovieDetail(api.getMovieDetail(tmdbId));
        threadLocal.set(value);
    }

    @Override
    String getTitle() {
        TmdbMovieDetailVo movieDetail = getTmdbMovieDetail();
        return movieDetail.getTitle();
    }

    @Override
    String getOriginalLanguage() {
        TmdbMovieDetailVo movieDetail = getTmdbMovieDetail();
        return movieDetail.getOriginalLanguage();
    }

    @Override
    String getOriginalTitle() {
        TmdbMovieDetailVo movieDetail = getTmdbMovieDetail();
        return movieDetail.getOriginalTitle();
    }

    @Override
    String getRelease() {
        TmdbMovieDetailVo movieDetail = getTmdbMovieDetail();
        return movieDetail.getReleaseDate();
    }

    @Override
    void fillMovieCustomProperty(Movie movie) {
        TmdbMovieDetailVo movieDetail = getTmdbMovieDetail();
//        movie.setMpaa(movieDetail.getTitle());
        movie.setPremiered(movieDetail.getReleaseDate());
        movie.setRuntime(movieDetail.getRuntime());
        movie.setImdbId(movieDetail.getImdbId());
        movie.setTmdbId(movieDetail.getId());
        movie.setOutline(movieDetail.getOverview());
        movie.setTmdbRate(movieDetail.getVoteAverage());
        movie.setTmdbRateCount(movieDetail.getVoteCount());
        movie.setRelease(movieDetail.getReleaseDate());
        movie.setSortTitle(movieDetail.getTitle());
        movie.setTagline(movieDetail.getTagline());
        try {
            if (!StringUtils.isEmpty(movie.getRelease())) {
                Date parse = DateUtils.parse(movie.getRelease(), "yyyy-MM-dd");
                String yyyy = DateUtils.format(parse, "yyyy");
                movie.setYear(yyyy);
            }
        } catch (Exception e) {
            log.error("error", e);
        }
    }

    @Override
    String getPosterUrl() {
        TmdbMovieDetailVo tmdbMovieDetail = this.getTmdbMovieDetail();
        return tmdbMovieDetail.getPosterPath();
    }

    @Override
    String getBackgroundUrl() {
        TmdbMovieDetailVo tmdbMovieDetail = this.getTmdbMovieDetail();
        return tmdbMovieDetail.getBackdropPath();
    }

    @Override
    protected String getPlot() {
        return null;
    }

    @Override
    protected String getOutline() {
        return getTmdbMovieDetail().getOverview();
    }

    @Override
    void scraperEnd() {
        clear();
    }





}
