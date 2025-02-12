package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Genre;
import com.qihong.model.entity.Library;
import com.qihong.model.mapper.GenreMapper;
import com.qihong.model.vo.GenreVO;
import com.qihong.service.IGenreService;
import com.qihong.service.ILibraryService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lovec
 * @description 针对表【genre】的数据库操作Service实现
 * @createDate 2022-07-12 19:22:53
 */
@Service
public class GenreServiceImpl extends ServiceImpl<GenreMapper, Genre>
        implements IGenreService {

    @Autowired
    private IGenreService genreService;

    @Autowired
    private ILibraryService libraryService;

    @Override
    public void checkDb(Genre genre) {
        if (genre == null) {
            return;
        }

        if (genre.getId() != null) {
            return;
        }

        Genre tagDb = genreService.getByGenre(genre.getGenre());
        if (tagDb == null) {
            genreService.save(genre);
        } else {
            genre.setId(tagDb.getId());

        }
    }

    @Override
    public Genre getByTmdbId(Integer tmdbId) {
        return genreService.getOne(new QueryWrapper<Genre>().eq("tmdb_id", tmdbId));
    }

    @Override
    public Genre getByGenre(String genre) {
        return genreService.getOne(new QueryWrapper<Genre>().eq("genre", genre));
    }

    @Override
    public List<Genre> search(String content, Integer libraryId, Integer limit) {
        QueryWrapper<Genre> genreQueryWrapper = new QueryWrapper<>();
        genreQueryWrapper.and(v -> v.or(vv -> vv.isNotNull("movie_genre.id")).or(vv -> vv.isNotNull("tv_genre.id")));
        if (libraryId != null) {
            genreQueryWrapper.and(v -> v.or(vv -> vv.eq("movie.library_id", libraryId)).or(vv -> vv.eq("tv.library_id", libraryId)));
        }
        genreQueryWrapper.like("genre.genre", content);
        genreQueryWrapper.groupBy("genre.id");

        genreQueryWrapper.last("limit " + limit);

        return this.getBaseMapper().search(genreQueryWrapper);
    }

    @Override
    public List<Genre> list(GenreVO genreVO) {

        QueryWrapper<Genre> queryWrapper = new QueryWrapper<>();

        if (genreVO.getLibraryId() != null) {
            Library library = libraryService.getById(genreVO.getLibraryId());
            switch (library.getTypeEnum()) {
                case MOVIE ->
                        queryWrapper.inSql("id", "select distinct movie_genre.genre_id  from movie left join movie_genre on `movie`.id=`movie_genre`.MOVIE_ID where `movie`.library_id=" + genreVO.getLibraryId());
                case TV ->
                        queryWrapper.inSql("id", "select distinct tv_genre.genre_id  from tv left join tv_genre on `tv`.id=`tv_genre`.tv_id where `tv`.library_id=" + genreVO.getLibraryId());
            }

        }
        else if (CollectionUtils.isNotEmpty(genreVO.getLibraryIdList())) {
            String libraryIdList = genreVO.getLibraryIdList().stream().map(Object::toString).collect(Collectors.joining(","));
            queryWrapper.and(v -> v
                    .or(vv -> vv.inSql("id", "select distinct movie_genre.genre_id  from movie left join movie_genre on `movie`.id=`movie_genre`.MOVIE_ID where `movie`.library_id in (%s)".formatted( libraryIdList) ))
                    .or(vv -> vv.inSql("id", "select distinct tv_genre.genre_id  from tv left join tv_genre on `tv`.id=`tv_genre`.tv_id where `tv`.library_id in (%s)".formatted( libraryIdList) ))
            );
        }

        queryWrapper.like(StringUtils.isNotEmpty(genreVO.getKeyword()), "genre", genreVO.getKeyword());
        queryWrapper.eq(StringUtils.isNotEmpty(genreVO.getExactGenre()), "genre", genreVO.getExactGenre());


        return genreService.list(queryWrapper);
    }


}




