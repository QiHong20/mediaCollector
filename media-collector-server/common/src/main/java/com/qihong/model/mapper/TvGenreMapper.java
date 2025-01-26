package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.TvGenre;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Entity generator.domain.TvGenre
 */
public interface TvGenreMapper extends BaseMapper<TvGenre> {
    @Select("select distinct `tv_genre`.genre from tv_genre left join tv on `tv_genre`.tv_id=`tv`.id where `tv`.type=#{type} group by `tv_genre`.genre ")
    List<String> selectGenresByTvType(@Param("type") Integer type);

    List<TvGenre> selectAllList(@Param("ew") QueryWrapper<TvGenre> wrapper);
}




