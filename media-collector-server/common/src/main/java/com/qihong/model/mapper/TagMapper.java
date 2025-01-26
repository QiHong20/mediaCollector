package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.Tag;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Entity generator.domain.Tag
 */
public interface TagMapper extends BaseMapper<Tag> {

    List<Tag> search(@Param("ew") QueryWrapper<Tag> genreQueryWrapper);
}




