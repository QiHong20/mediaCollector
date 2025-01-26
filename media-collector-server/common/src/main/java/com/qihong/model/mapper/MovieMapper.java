package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.model.entity.Movie;
import com.qihong.model.vo.MovieVO;
import com.qihong.model.vo.ResolutionVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface MovieMapper extends BaseMapper<Movie> {
    Page<Movie> selectMovieList(Page page, @Param("ew") QueryWrapper<Movie> wrapper, @Param("param") MovieVO movieVO);

    List<Movie> selectMovieList(@Param("ew") QueryWrapper<Movie> wrapper, @Param("param") MovieVO movieVO);


    @Select("select matched_id from movie where matched=1 and library_id=#{libraryId} group by matched_id HAVING count(1) >1 order by id desc")
    List<String> queryRepeatMovie(@Param("libraryId") Integer libraryId);


    @Select("select title from movie where  library_id=#{libraryId} group by title HAVING count(1) >1 order by id desc")
    List<String> queryRepeatNameMovie(@Param("libraryId") Integer libraryId);

    @Select("select distinct  `year` from movie where  library_id=#{libraryId} and `year` is not null order by `year` desc ")
    List<String> getYearList(@Param("libraryId") Integer libraryId);


    @Select("select distinct  SUBSTR(cast(`year` AS char),1,3) from movie where  library_id=#{libraryId} and `year` is not null order by `year` desc")
    List<String> getYearsList(@Param("libraryId") Integer libraryId);


    @Select("select distinct  mpaa from movie where  library_id=#{libraryId} and `mpaa` is not null")
    List<String> getMpaaList(@Param("libraryId") Integer libraryId);


    @Select("select distinct  original_language from movie where  library_id=#{libraryId} and `original_language` is not null")
    List<String> getCountryList(@Param("libraryId") Integer libraryId);

    @Select("select    video_info.height as height,video_info.width as width  from movie left join movie_file on movie.id=movie_file.movie_id left join video_info on video_info.movie_file_id= movie_file.id where movie_file.type=0 and  movie.library_id=#{libraryId} group by  video_info.height,video_info.width  order by  video_info.height desc ")
    List<ResolutionVO> getResolutionList(@Param("libraryId") Integer libraryId);
}
