package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.CartoonTag;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @author lovec
 * @description 针对表【cartoon_tag】的数据库操作Mapper
 * @createDate 2022-08-07 11:28:35
 * @Entity com.qihong.model.entity.CartoonTag
 */
public interface CartoonTagMapper extends BaseMapper<CartoonTag> {

    List<CartoonTag> selectAllList(@Param("ew") QueryWrapper<CartoonTag> wrapper);

    Integer insertBatchSomeColumn(Collection<CartoonTag> list);

}




