package com.qihong.service;

import com.qihong.model.vo.DoubanConfigVo;
import com.qihong.model.vo.DoubanDetailVO;
import com.qihong.model.vo.DoubanSearchJsonVO;
import com.qihong.model.vo.search.douban.DoubanMovieSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.JsonUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class DoubanApi {


    @Autowired
    protected IConfigService configService;

    private ScriptEngine engine;

    @PostConstruct
    public void init() {
        try {
            log.info("正在初始化豆瓣解析js");
            ScriptEngineManager manager = new ScriptEngineManager();
            engine = manager.getEngineByName("js");
            Resource resource = new ClassPathResource("doubanApiParse.js");
            try (InputStream inputStream = resource.getInputStream()) {
                String s = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
                engine.eval(s);
                log.info("初始化豆瓣解析js结束");
            }
        } catch (Exception e) {
            log.error("error is", e);
        }
    }

    private DoubanConfigVo getConfig() {
//        ConfigVo doubanConfig = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "douban ");
//        if (doubanConfig == null || StringUtils.isEmpty(doubanConfig.getValue())) {
//            throw new RuntimeException("请先配置doubanapi");
//        }
//
//        return JsonUtils.parse(doubanConfig.getValue(), DoubanConfigVo.class);

        DoubanConfigVo doubanConfigVo = new DoubanConfigVo();

        doubanConfigVo.setUseProxy(false);
        return doubanConfigVo;
    }


    /**
     * 通过关键字搜索影片
     *
     * @param query 查询条件
     * @param page  页数
     */
    public SearchPage<DoubanMovieSearchVo> searchMovie(String query, Integer page) {
        DoubanConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        String body = HttpClientUtil.get(String.format("https://search.douban.com/movie/subject_search?search_text=%s&cat=1002&start=%s", query, (page - 1) * 10));
        SearchPage<DoubanMovieSearchVo> objectSearchPage = new SearchPage<>();
        objectSearchPage.setPage(page);
        objectSearchPage.setQuery(query);


        try {
            Pattern compile = Pattern.compile("window.__DATA__ = \"(.+?)\"");
            Matcher matcher = compile.matcher(body);
            if (matcher.find()) {
                String group = matcher.group(1);
                Object eval = engine.eval("decrypt(\"" + group + "\")");
                DoubanSearchJsonVO doubanSearchJsonVO = JsonUtils.parse((String) eval, DoubanSearchJsonVO.class);
                for (DoubanSearchJsonVO.PayloadVO.ItemVO item : doubanSearchJsonVO.getPayload().getItems()) {
                    if (item.getId() == null) {
                        continue;
                    }
                    DoubanMovieSearchVo doubanMovieSearchVo = new DoubanMovieSearchVo();
                    doubanMovieSearchVo.setTitle(item.getTitle());
                    doubanMovieSearchVo.setPosterUrl(item.getCoverUrl());
                    doubanMovieSearchVo.setId(item.getId().toString());
                    objectSearchPage.getResults().add(doubanMovieSearchVo);
                }

            }
        } catch (Exception e) {
            log.error("error is", e);
        }


        return objectSearchPage;
    }

    public DoubanDetailVO getMovieDetail(Integer doubanId) {
        DoubanConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        String body = HttpClientUtil.get(String.format("https://movie.douban.com/subject/%s/", doubanId));
        Pattern compile = Pattern.compile("<script type=\"application/ld\\+json\">(.+?)</script>", Pattern.DOTALL);
        Matcher matcher = compile.matcher(body);
        if (!matcher.find()) {
            return null;
        }
        String group = matcher.group(1);
        DoubanDetailVO parse = JsonUtils.parse(group, DoubanDetailVO.class);
        return parse;
    }


}
