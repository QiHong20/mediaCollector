package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.TvActor;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @Entity generator.domain.TvActor
 */
public interface TvActorMapper extends BaseMapper<TvActor> {

    List<TvActor> selectAllList(@Param("ew") QueryWrapper<TvActor> wrapper);

    Integer insertBatchSomeColumn(Collection<TvActor> list);

}




