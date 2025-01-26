package com.qihong.service.api;

import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.IConfigService;
import com.qihong.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

@Slf4j
public abstract class AbstractWebMovieScraperApi {

    @Autowired
    protected IConfigService configService;

    /**
     * 搜索
     *
     * @param query 查询条件
     * @param page  页数
     */
    public SearchPage<XXXSearchVo> searchMovie(String query, Integer page) {
        String searchPageUrl = getSearchPageUrl(query, page);
        String body = HttpClientUtil.get(searchPageUrl, getHeader());
        SearchPage<XXXSearchVo> xxxSearchVoSearchPage = searchPageToList(body, searchPageUrl);
        xxxSearchVoSearchPage.setQuery(query);
        return xxxSearchVoSearchPage;

    }


    protected Map<String, String> getHeader() {
        return null;
    }

    /**
     * 获取影片详情
     *
     * @param url url
     */
    public XXXSearchVo getDetail(String url) {
        XXXSearchVo xxxSearchVo = new XXXSearchVo();
        String detailUrl = this.getDetailUrl(url);
        String body = HttpClientUtil.get(detailUrl, getHeader());
        getInfoStart(body, detailUrl);

        xxxSearchVo.setActors(getActors(body, detailUrl));
        xxxSearchVo.setDirector(getDirector(body));
        xxxSearchVo.setRate(getRate(body));
        xxxSearchVo.setReleaseDate(getReleaseDate(body));
        xxxSearchVo.setRuntime(getRuntime(body));
        xxxSearchVo.setStudio(getStudio(body));
        xxxSearchVo.setTags(getTags(body));
        xxxSearchVo.setId(getId(body, detailUrl));
        xxxSearchVo.setThumbs(getThumbs(body));
        xxxSearchVo.setSet(getSet(body));
        xxxSearchVo.setTitle(getTitle(body, detailUrl));
        xxxSearchVo.setPlot(getPlot(body));
        xxxSearchVo.setOutline(getOutline(body));
        xxxSearchVo.setOriginalTitle(getTitle(body, detailUrl));
        xxxSearchVo.setBackgroundUrl(getBackgroundImage(body));
        xxxSearchVo.setPosterUrl(getPosterImage(body));
        xxxSearchVo.setGenres(getGenres(body));
        getInfoEnd();
        return xxxSearchVo;
    }

    protected abstract void getInfoEnd();

    /**
     * 准备开始获取信息
     *
     * @param body html数据
     */
    protected abstract void getInfoStart(String body, String url);

    protected abstract String getDetailUrl(String url);

    /**
     * 搜索得到的页面转换为搜索结果对象
     *
     * @param body 页面内容
     */
    protected abstract SearchPage<XXXSearchVo> searchPageToList(String body, String searchUrl);

    protected abstract String getSearchPageUrl(String query, Integer page);

    protected abstract List<String> getTags(String body);

    protected abstract List<String> getGenres(String body);

    public abstract MovieScraperTypeEnum getScraperType();

    /**
     * 获取影片id
     *
     * @param body 页面html内容
     */
    protected abstract String getId(String body, String url);

    /**
     * 获取影片演员列表
     *
     * @param body 页面html内容
     */
    protected abstract List<WebScraperActorVO> getActors(String body, String url);

    /**
     * 获取影片预览图
     *
     * @param body 页面html内容
     */
    protected abstract List<String> getThumbs(String body);

    /**
     * 获取影片发布时间
     *
     * @param body 页面html内容
     */
    protected abstract String getReleaseDate(String body);

    /**
     * 获取影片导演
     *
     * @param body 页面html内容
     */
    protected abstract String getDirector(String body);


    protected Double getRate(String body) {
        return null;
    }


    /**
     * 获取影片时长
     *
     * @param body 页面html内容
     */
    protected abstract String getRuntime(String body);

    /**
     * 获取影片制作商
     *
     * @param body 页面html内容
     */
    protected abstract String getStudio(String body);

    /**
     * 获取影片标签
     *
     * @param body 页面html内容
     */
    protected abstract String getSet(String body);

    /**
     * 获取影片标签
     *
     * @param body 页面html内容
     */
    protected abstract String getTitle(String body, String url);

    /**
     * 获取影片简介
     *
     * @param body 页面html内容
     */
    protected String getOutline(String body) {
        return null;
    }

    /**
     * 获取影片大纲
     *
     * @param body 页面html内容
     */
    protected String getPlot(String body) {
        return null;
    }

    /**
     * 获取影片图片
     *
     * @param body 页面html内容
     */
    protected abstract String getPosterImage(String body);

    /**
     * 获取背景图片
     */
    protected abstract String getBackgroundImage(String body);

    public abstract WebScraperActorVO getActorDetail(String thirdId);
}
