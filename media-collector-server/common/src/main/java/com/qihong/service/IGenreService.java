package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Genre;
import com.qihong.model.vo.GenreVO;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【genre】的数据库操作Service
 * @createDate 2022-07-12 19:22:53
 */
public interface IGenreService extends IService<Genre> {

    void checkDb(Genre genre);

    Genre getByTmdbId(Integer tmdbId);

    Genre getByGenre(String genre);

    List<Genre> search(String content, Integer libraryId, Integer limit);

    List<Genre> list(GenreVO genreVO);

}
