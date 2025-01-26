package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.EntityCollection;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @Entity generator.domain.CollectionMovie
 */
public interface EntityCollectionMapper extends BaseMapper<EntityCollection> {

    List<EntityCollection> selectAllList(@Param("ew") QueryWrapper<EntityCollection> wrapper);

    Integer insertBatchSomeColumn(Collection<EntityCollection> list);
}




