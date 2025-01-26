package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.Author;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【author】的数据库操作Mapper
 * @createDate 2022-08-07 11:28:35
 * @Entity com.qihong.model.entity.Author
 */
public interface AuthorMapper extends BaseMapper<Author> {


    List<Author> search(@Param("ew") QueryWrapper<Author> genreQueryWrapper);
}




