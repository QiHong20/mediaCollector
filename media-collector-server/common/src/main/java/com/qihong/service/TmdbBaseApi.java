package com.qihong.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.enums.TmdbImageSizeEnum;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.TmdbActorImagesVO;
import com.qihong.model.vo.TmdbConfigVo;
import com.qihong.model.vo.search.tmdb.*;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TmdbBaseApi {


    @Autowired
    protected IConfigService configService;

    private TmdbConfigVo getConfig() {
        ConfigVo tmdbConfig = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "tmdb");
        if (tmdbConfig == null || StringUtils.isEmpty(tmdbConfig.getValue())) {
            throw new RuntimeException("请先配置tmdbapi");
        }

        return JsonUtils.parse(tmdbConfig.getValue(), TmdbConfigVo.class);
    }

    /**
     * 通过关键字搜索影片
     *
     * @param query 查询条件
     * @param page  页数
     */
    public SearchPage<TmdbMovieSearchVo> searchMovie(String query, Integer page) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        SearchPage<TmdbMovieSearchVo> searchPage = HttpClientUtil.get(String.format("https://api.themoviedb.org/3/search/movie?api_key=%s&language=%s&query=%s&page=%s&include_adult=true", config.getApiKey(), config.getLang(), query, page), new TypeReference<>() {
        });
        searchPage.setQuery(query);
        return searchPage;
    }

    public TmdbMovieDetailVo getMovieDetail(Integer tmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/movie/%s?api_key=%s&language=%s", tmdbId, config.getApiKey(), config.getLang()), TmdbMovieDetailVo.class);
    }


    /**
     * 获取影片关键词（tag）
     */
    public TmdbMovieKeywordsVo getMovieKeywords(Integer tmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/movie/%s/keywords?api_key=%s&language=%s", tmdbId, config.getApiKey(), config.getLang()), TmdbMovieKeywordsVo.class);
    }

    public TmdbMovieCreditVo getMovieCredits(Integer tmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/movie/%s/credits?api_key=%s&language=%s", tmdbId, config.getApiKey(), config.getLang()), TmdbMovieCreditVo.class);
    }

    public byte[] getImageData(String imageFile, TmdbImageSizeEnum tmdbImageSizeEnum) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.getBytes(this.getImageUrl(tmdbImageSizeEnum, imageFile));
    }


    public String getImageUrl(TmdbImageSizeEnum tmdbImageSizeEnum, String imageUrl) {
        String size = "w200";
        switch (tmdbImageSizeEnum) {
            case w200:
                size = "w200";
                break;
            case w500:
                size = "w500";
                break;
            case original:
                size = "original";
                break;
            default:
                log.error("未知的分支");
                break;
        }
        return String.format("https://image.tmdb.org/t/p/%s/%s", size, imageUrl);
    }

    /**
     * 通过关键字搜索影片
     *
     * @param query 查询条件
     * @param page  页数
     */
    public SearchPage<TmdbTvSearchVo> searchTv(String query, Integer page, String date) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        SearchPage<TmdbTvSearchVo> searchPage = HttpClientUtil.get(String.format("https://api.themoviedb.org/3/search/tv?api_key=%s&language=%s&query=%s&page=%s&include_adult=true" + (date != null ? "&first_air_date_year=" + date : ""),
                config.getApiKey(),
                config.getLang(),
                query,
                page), new TypeReference<>() {
        });
        searchPage.setQuery(query);
        return searchPage;
    }

    public TmdbTvDetailVo getTvDetail(Integer tmdbTvId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/tv/%s?api_key=%s&language=%s", tmdbTvId, config.getApiKey(), config.getLang()), TmdbTvDetailVo.class);
    }

    public TmdbTvSeasonDetailVo getTvSeasonDetail(Integer tmdbTvId, Integer tmdbSeasonNumber) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/tv/%s/season/%s?api_key=%s&language=%s", tmdbTvId, tmdbSeasonNumber, config.getApiKey(), config.getLang()), TmdbTvSeasonDetailVo.class);
    }


    public TmdbTvEpisodeDetailVo getTvEpisodeDetail(Integer tmdbTvId, Integer tmdbSeasonId, Integer tmdbEpisodeId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/tv/%s/season/%s/episode/%s?api_key=%s&language=%s", tmdbTvId, tmdbSeasonId, tmdbEpisodeId, config.getApiKey(), config.getLang()), TmdbTvEpisodeDetailVo.class);
    }


    /**
     * 获取影片关键词（tag）
     */
    public TmdbTvKeywordsVo getTvKeywords(Integer tmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/tv/%s/keywords?api_key=%s&language=%s", tmdbId, config.getApiKey(), config.getLang()), TmdbTvKeywordsVo.class);
    }

    public TmdbTvCreditVo getTvCredits(Integer tmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/tv/%s/credits?api_key=%s&language=%s", tmdbId, config.getApiKey(), config.getLang()), TmdbTvCreditVo.class);
    }

    public TmdbTvSeasonCreditVo getTvSeasonCredits(Integer tvId, Integer seasonNumber) {

        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/tv/%s/season/%s/credits?api_key=%s&language=%s", tvId, seasonNumber, config.getApiKey(), config.getLang()), TmdbTvSeasonCreditVo.class);
    }

    public byte[] getTvImage(String imageFile, TmdbImageSizeEnum imageSizeEnum) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.getBytes(getImageUrl(imageSizeEnum, imageFile));
    }


    public TmdbActorDetailVO getActorDetail(Integer actorTmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());

        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/person/%s?api_key=%s&language=%s", actorTmdbId, config.getApiKey(), config.getLang()), TmdbActorDetailVO.class);

    }

    public String getActorCombinedCredits(Integer actorTmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());

        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/person/%s/combined_credits?api_key=%s&language=%s", actorTmdbId, config.getApiKey(), config.getLang()));

    }


    public TmdbActorImagesVO getActorImages(Integer actorTmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/person/%s/images?api_key=%s&language=%s", actorTmdbId, config.getApiKey(), config.getLang()), TmdbActorImagesVO.class);
    }

    public String getMovieImages(Integer movieTmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
//        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/movie/%s/images?api_key=%s&language=%s", movieTmdbId, config.getApiKey(), config.getLang()), String.class);
        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/movie/%s/images?api_key=%s", movieTmdbId, config.getApiKey()), String.class);
    }


    public TmdbActorTranslationVO getActorDetailTranslation(Integer actorTmdbId) {
        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        TmdbActorTranslationVO tmdbActorTranslationVO = HttpClientUtil.get(String.format("https://api.themoviedb.org/3/person/%s/translations?api_key=%s&language=%s", actorTmdbId, config.getApiKey(), config.getLang()), TmdbActorTranslationVO.class);

        for (TmdbActorTranslationVO.TranslateVO translation : tmdbActorTranslationVO.getTranslations()) {
            if (StringUtils.equalsIgnoreCase(translation.getIso6391(), config.getLang())) {
                //直接跳过tw
                if (StringUtils.equalsIgnoreCase(config.getLang(), "zh") && StringUtils.equalsIgnoreCase(translation.getIso31661(), "tw")) {
                    continue;
                }

                tmdbActorTranslationVO.setLangTranslations(translation);
            }
        }

        return tmdbActorTranslationVO;
    }


    public TmdbTvExternalIdsVO getTvExternalIds(Integer tmdbId) {

        TmdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());

        return HttpClientUtil.get(String.format("https://api.themoviedb.org/3/tv/%s/external_ids?api_key=%s&language=%s", tmdbId, config.getApiKey(), config.getLang()), TmdbTvExternalIdsVO.class);

    }
}
