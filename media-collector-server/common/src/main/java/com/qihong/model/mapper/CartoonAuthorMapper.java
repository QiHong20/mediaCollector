package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.CartoonAuthor;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @author lovec
 * @description 针对表【cartoon_author】的数据库操作Mapper
 * @createDate 2022-08-07 11:28:35
 * @Entity com.qihong.model.entity.CartoonAuthor
 */
public interface CartoonAuthorMapper extends BaseMapper<CartoonAuthor> {

    List<CartoonAuthor> selectAllList(@Param("ew") QueryWrapper<CartoonAuthor> wrapper);

    Integer insertBatchSomeColumn(Collection<CartoonAuthor> list);
}




