package com.qihong.service;

import com.qihong.model.entity.*;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.vo.BaseTvEpisodeDetailVo;
import com.qihong.model.vo.BaseTvSeasonDetailVo;
import com.qihong.model.vo.TvScraperMeta;
import com.qihong.model.vo.search.base.BaseTvSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.model.vo.search.tvdb.TvdbTvSearchVo;
import com.qihong.service.api.tvdb.TvDbSearchResponseVO;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;

@Slf4j
@Service
public class TvDbScraperService extends TvScraperService {


    @Override
    public SearchPage<? extends BaseTvSearchVo> searchHandle(String keyword, Integer page, String date) {
        HashMap<String, String> header = new HashMap<>();
        String url = "https://tvshowtime-dsn.algolia.net/1/indexes/*/queries?x-algolia-agent=Algolia%20for%20vanilla%20JavaScript%20(lite)%203.32.0%3Binstantsearch.js%20(3.5.3)%3BJS%20Helper%20(2.28.0)&x-algolia-application-id=tvshowtime&x-algolia-api-key=c9d5ec1316cec12f093754c69dd879d3";
//        String url = "https://tvshowtime-dsn.algolia.net/1/indexes/*/queries";
        header.put("Referer", "https://thetvdb.com/");
        header.put("Origin", "https://thetvdb.com");
//        header.put("Host", "tvshowtime-3.algolianet.com");
//        TvDbSearchResponseVO tvDbSearchResponseVO = HttpClientUtil.postJson(url, "{\"requests\":[{\"indexName\":\"TVDB\",\"params\":\"query=" + keyword + "&maxValuesPerFacet=10&page=" + page + "&analytics=true&analyticsTags=%5B%22tvdb_web%22%5D&highlightPreTag=__ais-highlight__&highlightPostTag=__%2Fais-highlight__&filters=NOT%20is_official%3D0&facets=%5B%22type%22%2C%22year%22%2C%22network%22%2C%22status%22%2C%22type%22%2C%22year%22%2C%22network%22%2C%22status%22%5D&tagFilters=\"}]}"
//                , header, TvDbSearchResponseVO.class);
        TvDbSearchResponseVO tvDbSearchResponseVO = HttpClientUtil.postJson(url, "{\"requests\":[{\"indexName\":\"TVDB\",\"params\":\"query=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8) + "&maxValuesPerFacet=10&page=" + (page - 1) + "&analytics=true&analyticsTags=%5B%22tvdb_web%22%5D&highlightPreTag=__ais-highlight__&highlightPostTag=__%2Fais-highlight__&filters=NOT%20is_official%3D0&facets=%5B%22type%22%2C%22year%22%2C%22network%22%2C%22status%22%2C%22type%22%2C%22year%22%2C%22network%22%2C%22status%22%5D&tagFilters=\"}]}"
                , header, TvDbSearchResponseVO.class);
        log.info("{}", JsonUtils.toJson(tvDbSearchResponseVO));
        SearchPage<TvdbTvSearchVo> pageRes = new SearchPage<>();
        pageRes.getResults().addAll(tvDbSearchResponseVO.getResults().get(0).getHits().stream().map(TvdbTvSearchVo::new).toList());
        return pageRes;


    }

    @Override
    List<BaseTvSeasonDetailVo> getSeasons() {
        return null;
    }

    @Override
    String getTitle() {
        return null;
    }

    @Override
    String getRelease() {
        return null;
    }

    @Override
    List<Tag> getTagList() {
        return null;
    }

    @Override
    List<Actor> getProducerList() {
        return null;
    }

    @Override
    List<Studio> getStudioList() {
        return null;
    }

    @Override
    List<Genre> getGenreList() {
        return null;
    }

    @Override
    List<Actor> getActorList() {
        return null;
    }

    @Override
    void scraperStart(Tv tv, TvScraperMeta tvScraperMeta) {

    }

    @Override
    void scraperEnd() {

    }

    @Override
    void fillTvCustomProperty(Tv tv) {
//TODO tv.setTvdbId();
    }

    @Override
    void fillTvEpisodeCustomProperty(TvEpisode tvEpisode, BaseTvEpisodeDetailVo episode) {

    }

    @Override
    void fillTvSeasonCustomProperty(TvSeason tvSeason, BaseTvSeasonDetailVo season) {

    }

    @Override
    String getPosterUrl() {
        return null;
    }

    @Override
    String getMatchedId() {
        return null;
    }

    @Override
    List<Collections> getCollectionList(Integer libraryId) {
        return null;
    }

    @Override
    public TvScraperTypeEnum getScraperType() {
        return TvScraperTypeEnum.TVDB;
    }
}
