package com.qihong.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.vo.MovieScraperMeta;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class MovieAutoMatchTask {

    @Autowired
    private IMovieService movieService;

    @Autowired
    private DmmDvdScraperService dmmDvdScraperService;
    @Autowired
    private DmmAnimateScraperService dmmAnimateScraperService;


    @Autowired
    private Fc2ContentsMarketScraperService fc2ContentsMarketScraperService;

    @Autowired
    private JavSoxScraperService javSoxScraperService;

    @Autowired
    private TmdbMovieScraperService tmdbMovieScraperService;

    @Autowired
    private GetChuScraperService getChuScraperService;

    @Autowired
    private ILibraryService libraryService;

    @Scheduled(cron = "*/60 * * * * *")
    public void autoMatch() throws InterruptedException {
        log.debug("autoMatch start");
        List<Library> libraryList = libraryService.list();
        for (Library library : libraryList) {
            if (library.getDefaultScraperType() == null) {
                continue;
            }
            List<Movie> movieList = movieService.list(new QueryWrapper<Movie>().eq("library_id",library.getId()).eq("matched", 0).eq("try_matched", 0));
            for (Movie movie : movieList) {
                LambdaUpdateWrapper<Movie> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(Movie::getId, movie.getId());
                boolean matched;
                matched = tryDmmMatch(movie);
                if (!matched) {
                    matched = tryJavSox(movie);
                }
                if (!matched) {
                    matched = tryTmdbMatch(movie);
                }
                if (!matched) {
                    matched = tryFc2ContentsMarket(movie);
                }

                if (!matched) {
                    updateWrapper.set(Movie::getTryMatched, 1);
                    movieService.update(updateWrapper);
                }

                Thread.sleep(5 * 1000);
            }
        }

        log.debug("autoMatch end");
    }

    private boolean tryFc2ContentsMarket(Movie movie) {
        try {
            SearchPage<? extends BaseMovieSearchVo> xxxSearchVoSearchPage = fc2ContentsMarketScraperService.search(movie.getTitle(), 1);
            if (CollectionUtils.size(xxxSearchVoSearchPage.getResults()) == 1) {


                MovieScraperMeta movieScraperMeta = new MovieScraperMeta(fc2ContentsMarketScraperService.getScraperType(),
                        movie.getId(),
                        xxxSearchVoSearchPage.getResults().get(0).getSearchId(),
                        xxxSearchVoSearchPage.getResults().get(0)
                );
                fc2ContentsMarketScraperService.scraper(movieScraperMeta);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("error is ", e);
            return false;
        }
    }

    private boolean tryDmmMatch(Movie movie) {
        try {
            SearchPage<? extends BaseMovieSearchVo> xxxSearchVoSearchPage = dmmDvdScraperService.search(movie.getTitle(), 1);
            if (CollectionUtils.size(xxxSearchVoSearchPage.getResults()) == 1) {


                MovieScraperMeta movieScraperMeta = new MovieScraperMeta(dmmDvdScraperService.getScraperType(),
                        movie.getId(),
                        xxxSearchVoSearchPage.getResults().get(0).getSearchId(),
                        xxxSearchVoSearchPage.getResults().get(0)
                );
                dmmDvdScraperService.scraper(movieScraperMeta);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("error is ", e);
            return false;
        }
    }

    private boolean tryJavSox(Movie movie) {
        try {
            SearchPage<? extends BaseMovieSearchVo> xxxSearchVoSearchPage = javSoxScraperService.search(movie.getTitle(), 1);
            if (CollectionUtils.size(xxxSearchVoSearchPage.getResults()) == 1) {

                MovieScraperMeta movieScraperMeta = new MovieScraperMeta(javSoxScraperService.getScraperType(),
                        movie.getId(),
                        xxxSearchVoSearchPage.getResults().get(0).getSearchId(),
                        xxxSearchVoSearchPage.getResults().get(0)
                );
                javSoxScraperService.scraper(movieScraperMeta);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("error is ", e);
            return false;
        }
    }

    public static void main(String[] args) {
        String s = "123.456";

        String title = s.substring(0, s.indexOf("."));
        System.out.println(title);

    }

    private boolean tryTmdbMatch(Movie movie) {
        try {
            String title = movie.getTitle();
            int endIndex = movie.getTitle().indexOf(".");
            if (endIndex >= 0) {
                title = movie.getTitle().substring(0, endIndex);
            }

            SearchPage<? extends BaseMovieSearchVo> tmdbMovieSearchVoSearchPage = tmdbMovieScraperService.search(title, 1);
            if (CollectionUtils.size(tmdbMovieSearchVoSearchPage.getResults()) == 1) {
                MovieScraperMeta movieScraperMeta = new MovieScraperMeta(tmdbMovieScraperService.getScraperType(),
                        movie.getId(),
                        tmdbMovieSearchVoSearchPage.getResults().get(0).getSearchId(),
                        tmdbMovieSearchVoSearchPage.getResults().get(0)
                );
                tmdbMovieScraperService.scraper(movieScraperMeta);
                return true;
            }

            return false;
        } catch (Exception e) {
            log.error("error is ", e);
            return false;
        }
    }
}
