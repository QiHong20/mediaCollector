package com.qihong.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.ViewLog;
import com.qihong.model.vo.ViewLogVO;

/**
 * @author lovec
 * @description 针对表【view_log】的数据库操作Service
 * @createDate 2022-08-29 21:29:09
 */
public interface IViewLogService extends IService<ViewLog> {

    ViewLog getLastByMovieFileIdAndUserId(Integer movieFileId, Integer userId);

    ViewLog getLastByCartoonIdAndUserId(Integer cartoonId, Integer userId);

    Page<ViewLog> selectPage(Page<ViewLog> page, ViewLogVO copy);
}
