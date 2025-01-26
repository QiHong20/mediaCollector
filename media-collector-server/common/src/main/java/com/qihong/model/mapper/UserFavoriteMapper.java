package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.model.entity.UserFavorite;
import com.qihong.model.vo.UserFavoriteVO;
import org.apache.ibatis.annotations.Param;

/**
 * @Entity generator.domain.UserFavorite
 */
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {

    Page<UserFavorite> selectUserFavoriteList(Page<UserFavorite> page, @Param("ew") QueryWrapper<UserFavorite> wrapper, @Param("param") UserFavoriteVO userFavoriteVO);
}




