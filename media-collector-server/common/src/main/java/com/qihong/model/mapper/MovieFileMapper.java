package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.vo.LibraryBaiduUploadCondition;
import com.qihong.model.vo.MovieFileVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface MovieFileMapper extends BaseMapper<MovieFile> {

    @Select("select sum(file_size) from movie_file where library_id = #{libraryId}")
    long getSumFileSizeByLibraryId(@Param("libraryId") Integer libraryId);

    @Select("select library_id,sum(if(need_upload_bd=0,file_size,0)) as uploaded_size,sum(file_size) as total_size,count(if(need_upload_bd=0,1,null)) as uploaded_amount,count(1) as total_amount from movie_file where file_path is not null GROUP BY library_id")
    List<LibraryBaiduUploadCondition> getLibraryBaiduUploadCondition();

    @Select("select md5 from movie_file where (type=0 or type=15 or type=16) and library_id=#{libraryId} group by md5 HAVING count(1) >1 order by file_size desc")
    List<String> queryRepeatMovie(@Param("libraryId") Integer libraryId);

    List<MovieFile> selectMovieFileList(@Param("ew") QueryWrapper<MovieFile> queryWrapper, @Param("param") MovieFileVO movieFileVO);
}
