package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.Genre;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【genre】的数据库操作Mapper
 * @createDate 2022-07-12 19:22:53
 * @Entity com.qihong.model.entity.Genre
 */
public interface GenreMapper extends BaseMapper<Genre> {
    List<Genre> search(@Param("ew") QueryWrapper<Genre> genreQueryWrapper);
}




