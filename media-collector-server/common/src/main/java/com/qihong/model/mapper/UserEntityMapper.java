package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.UserEntity;
import com.qihong.model.vo.UserStatisticsVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【user_entity】的数据库操作Mapper
 * @createDate 2022-08-29 21:36:49
 * @Entity com.qihong.model.entity.UserEntity
 */
public interface UserEntityMapper extends BaseMapper<UserEntity> {


    UserStatisticsVO getUserStatistics(@Param("ew") QueryWrapper<UserEntity> wrapper);


    List<UserEntity> getUserViewHistory(@Param("ew") QueryWrapper<UserEntity> wrapper);
}




