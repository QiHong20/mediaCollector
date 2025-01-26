package com.qihong.service;

import com.qihong.model.entity.Movie;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.MovieScraperMeta;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.api.JavSoxApi;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class JavSoxScraperService extends JavMooScraperService {

    @Autowired

    private JavSoxApi api;

    @Data
    public static class JavSoxConfigVO {
        private String url;
    }


    @Override
    public SearchPage<XXXSearchVo> searchHandle(String keyword, Integer page) {
        return api.searchMovie(keyword, page);
    }

    @Override
    void scraperStart(Movie movie, MovieScraperMeta movieScraperMeta) {
        if (movieScraperMeta.getAttach() instanceof XXXSearchVo vo) {
            XXXSearchVo detail = api.getDetail(vo.getUrl());
            ScraperData value = new ScraperData();
            value.setDetail(detail);
            value.setMovie(movie);
            value.setMovieScraperMeta(movieScraperMeta);
            threadLocal.set(value);
            return;
        }
        throw new RuntimeException("异常");

    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.JAVSOX;
    }

    @Override
    String getPosterUrl() {
        XXXSearchVo attach = (XXXSearchVo) threadLocal.get().getMovieScraperMeta().getAttach();
        return attach.getPosterUrl().split("url=")[1];
    }

}
