package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.model.entity.Collections;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Entity generator.domain.Collection
 */
public interface CollectionsMapper extends BaseMapper<Collections> {

    List<Collections> selectCollectionList(@Param("ew") QueryWrapper<Collections> wrapper);

    Page<Collections> selectCollectionList(Page<Collections> page, @Param("ew") QueryWrapper<Collections> wrapper);

    List<Collections> search(@Param("ew") QueryWrapper<Collections> genreQueryWrapper);
}




