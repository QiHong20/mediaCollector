package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.model.entity.Actor;
import com.qihong.model.vo.ActorVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Entity generator.domain.Actor
 */
public interface ActorMapper extends BaseMapper<Actor> {


    List<Actor> search(@Param("ew") QueryWrapper<Actor> genreQueryWrapper);

    Page<Actor> selectActiveList(Page<Actor> page, @Param("ew") QueryWrapper<Actor> queryWrapper, @Param("param") ActorVO param);
    List<Actor> selectActiveList( @Param("ew") QueryWrapper<Actor> queryWrapper, @Param("param") ActorVO param);
}




