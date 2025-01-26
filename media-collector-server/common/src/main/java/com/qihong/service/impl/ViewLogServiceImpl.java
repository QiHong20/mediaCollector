package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.ViewLog;
import com.qihong.model.mapper.ViewLogMapper;
import com.qihong.model.vo.ViewLogVO;
import com.qihong.service.IViewLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author lovec
 * @description 针对表【view_log】的数据库操作Service实现
 * @createDate 2022-08-29 21:29:09
 */
@Service
public class ViewLogServiceImpl extends ServiceImpl<ViewLogMapper, ViewLog>
        implements IViewLogService {

    @Autowired
    private IViewLogService viewLogService;

    @Override
    public Page<ViewLog> selectPage(Page<ViewLog> page, ViewLogVO viewLogVO) {
        QueryWrapper<ViewLog> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.eq(viewLogVO.getUserId() != null, "user_id", viewLogVO.getUserId());
        objectQueryWrapper.eq(viewLogVO.getTvId() != null, "tv_id", viewLogVO.getTvId());
        objectQueryWrapper.eq(viewLogVO.getMovieId() != null, "movie_id", viewLogVO.getMovieId());
        objectQueryWrapper.eq(viewLogVO.getCartoonId() != null, "cartoon_id", viewLogVO.getCartoonId());
        objectQueryWrapper.eq(viewLogVO.getMovieFileId() != null, "movie_file_id", viewLogVO.getMovieFileId());
        objectQueryWrapper.eq(viewLogVO.getTvSeasonId() != null, "tv_season_id", viewLogVO.getTvSeasonId());
        objectQueryWrapper.eq(viewLogVO.getLibraryId() != null, "library_id", viewLogVO.getLibraryId());
        objectQueryWrapper.orderByDesc("id");
        return viewLogService.page(page, objectQueryWrapper);
    }

    @Override
    public ViewLog getLastByMovieFileIdAndUserId(Integer movieFileId, Integer userId) {
        return viewLogService.getOne(new QueryWrapper<ViewLog>()
                .eq("movie_file_id", movieFileId)
                .eq("user_id", userId)
                .orderByDesc("id")
                .last("limit 1")

        );
    }

    @Override
    public ViewLog getLastByCartoonIdAndUserId(Integer cartoonId, Integer userId) {
        return viewLogService.getOne(new QueryWrapper<ViewLog>()
                .eq("cartoon_id", cartoonId)
                .eq("user_id", userId)
                .orderByDesc("id")
                .last("limit 1")

        );
    }
}




