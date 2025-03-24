package com.qihong.service;

import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.*;
import com.qihong.model.enums.TmdbImageSizeEnum;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.model.vo.search.base.BaseTvSearchVo;
import com.qihong.model.vo.search.tmdb.*;
import com.qihong.utils.JsonUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TmdbTvScraperService extends TvScraperService {
    @Autowired
    private TmdbBaseApi api;

    @Data
    public static class TmdbScraperData {
        /**
         * 刮削参数
         */
        private TvScraperMeta tvScraperMeta;
        /**
         * 电视剧详情
         */
        private TmdbTvDetailVo tmdbTvDetailVo;
        /**
         * 演员相关信息
         */
        private TmdbTvCreditVo tmdbTvCreditVo;

        /**
         * 关键词 （tag 标签
         */
        private TmdbTvKeywordsVo tmdbTvKeywordsVo;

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
    public SearchPage<? extends BaseTvSearchVo> searchHandle(String keyword, Integer page, String date) {
        return api.searchTv(keyword, page, date);


    }

    @Override
    public byte[] getPosterImgBytes(String url) {
        return api.getTvImage(url, TmdbImageSizeEnum.w500);
    }

    public byte[] getPosterImgBytes(String url, TmdbImageSizeEnum size) {
        return api.getTvImage(url, size);
    }

    @Override
    List<? extends BaseTvSeasonDetailVo> getSeasons() {
        List<TmdbTvDetailVo.Seasons> seasons = get().getTmdbTvDetailVo().getSeasons();
        seasons = seasons.stream().filter(v -> !StringUtils.isEmpty(v.getAirDate())).collect(Collectors.toList());
        for (TmdbTvDetailVo.Seasons season : seasons) {
            TmdbTvSeasonDetailVo tvSeasonDetail = api.getTvSeasonDetail(get().getTmdbTvDetailVo().getId(), season.getSeasonNumber());
            //填充季主演
            tvSeasonDetail.setCredits(api.getTvSeasonCredits(get().getTmdbTvDetailVo().getId(), season.getSeasonNumber()));

            season.setTmdbTvSeasonDetailVo(tvSeasonDetail);
        }


        return seasons;
    }


    @Override
    List<Tag> getTagList() {
        return get().getTmdbTvKeywordsVo().getResults().stream().map(Tag::from).peek(tagService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Actor> getProducerList() {
        return get().getTmdbTvCreditVo().getCrew().stream().map(TmdbTvCreditVo.Crew::toActor).peek(actorService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Studio> getStudioList() {
        return get().getTmdbTvDetailVo().getProductionCompanies().stream().map(Studio::from).peek(studioService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Genre> getGenreList() {
        return get().getTmdbTvDetailVo().getGenres().stream().map(Genre::from).peek(genreService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Actor> getActorList() {
        return get().getTmdbTvCreditVo().getCast().stream()
                .map(TmdbTvCreditVo.Cast::toActor)
                .peek(actorService::checkDb)
                .collect(Collectors.toList());
    }

    @Override
    void scraperStart(Tv Tv, TvScraperMeta TvScraperMeta) {
        int tmdbId = Integer.parseInt(TvScraperMeta.getTarget());
        TmdbScraperData value = new TmdbScraperData();
        value.setTvScraperMeta(TvScraperMeta);
        value.setTmdbTvDetailVo(api.getTvDetail(tmdbId));
        value.setTmdbTvCreditVo(api.getTvCredits(tmdbId));
        value.setTmdbTvKeywordsVo(api.getTvKeywords(tmdbId));
        threadLocal.set(value);
    }

    @Override
    void scraperEnd() {

    }

    @Override
    void fillTvCustomProperty(Tv tv) {
        TmdbTvDetailVo tmdbTvDetailVo = get().getTmdbTvDetailVo();
        tv.setTmdbId(tmdbTvDetailVo.getId());
        tv.setTmdbRate(tmdbTvDetailVo.getVoteAverage());
        tv.setOriginalTitle(tmdbTvDetailVo.getOriginalName());
        tv.setOriginalLanguage(tmdbTvDetailVo.getOriginalLanguage());
    }

    @Override
    void fillTvEpisodeCustomProperty(TvEpisode tvEpisode, BaseTvEpisodeDetailVo episode) {
        if (episode instanceof TmdbTvEpisodeDetailVo data) {
            tvEpisode.setTmdbId(Integer.parseInt(data.getId()));
        }
        if (episode instanceof TmdbTvSeasonDetailVo.Episodes data) {
            tvEpisode.setTmdbId(Integer.parseInt(data.getId()));
        }
    }

    @Override
    void fillTvSeasonCustomProperty(TvSeason tvSeason, BaseTvSeasonDetailVo season) {
        if (season instanceof TmdbTvSeasonDetailVo data) {
            tvSeason.setTmdbId(data.getId());
        }
        if (season instanceof TmdbTvDetailVo.Seasons data) {
            tvSeason.setTmdbId(data.getId());
        }

    }

    @Override
    String getTitle() {
        TmdbTvDetailVo tmdbTvDetailVo = get().getTmdbTvDetailVo();
        return tmdbTvDetailVo.getName();
    }

    @Override
    String getRelease() {
        TmdbTvDetailVo tmdbTvDetailVo = get().getTmdbTvDetailVo();
        return tmdbTvDetailVo.getFirstAirDate();
    }

    @Override
    String getPosterUrl() {
        TmdbTvDetailVo tmdbTvDetailVo = get().getTmdbTvDetailVo();
        return tmdbTvDetailVo.getPosterPath();
    }

    @Override
    String getBackgroundUrl() {
        TmdbTvDetailVo tmdbTvDetailVo = get().getTmdbTvDetailVo();
        return tmdbTvDetailVo.getBackdropPath();
    }

    @Override
    String getMatchedId() {
        return get().getTvScraperMeta().getTarget();
    }

    @Override
    List<Collections> getCollectionList(Integer libraryId) {
        return null;
    }

    @Override
    protected String getPlot() {
        return get().getTmdbTvDetailVo().getOverview();
    }


    @Override
    protected String getOutline() {
        return get().getTmdbTvDetailVo().getOverview();
    }

    @Override
    public TvScraperTypeEnum getScraperType() {
        return TvScraperTypeEnum.TMDB;
    }

    private TmdbConfigVo getConfig() {
        ConfigVo tmdbConfig = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "tmdb");
        if (tmdbConfig == null || StringUtils.isEmpty(tmdbConfig.getValue())) {
            throw new RuntimeException("请先配置tmdbapi");
        }

        return JsonUtils.parse(tmdbConfig.getValue(), TmdbConfigVo.class);
    }


}
