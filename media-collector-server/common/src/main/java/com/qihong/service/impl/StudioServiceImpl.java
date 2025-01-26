package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.Studio;
import com.qihong.model.mapper.StudioMapper;
import com.qihong.model.vo.StudioVO;
import com.qihong.service.ILibraryService;
import com.qihong.service.IStudioService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【studio】的数据库操作Service实现
 * @createDate 2022-07-12 19:54:51
 */
@Service
public class StudioServiceImpl extends ServiceImpl<StudioMapper, Studio>
        implements IStudioService {

    @Autowired
    private IStudioService studioService;

    @Autowired
    private ILibraryService libraryService;

    @Override
    public void checkDb(Studio studio) {
        if (studio == null) {
            return;
        }
        if (studio.getId() != null) {
            return;
        }
        Studio db;
        if (studio.getTmdbId() != null) {
            db = studioService.getByTmdbId(studio.getTmdbId());
        } else {
            db = studioService.getByStudio(studio.getStudio());
        }
        if (db == null) {
            studioService.save(studio);
        } else {
            studio.setId(db.getId());

        }
    }

    @Override
    public Studio getByStudio(String studio) {
        return studioService.getOne(new QueryWrapper<Studio>().eq("studio", studio).isNull("tmdb_id"));

    }

    @Override
    public Studio getByTmdbId(Integer tmdbId) {
        return studioService.getOne(new QueryWrapper<Studio>().eq("tmdb_id", tmdbId));
    }

    @Override
    public List<Studio> list(StudioVO studioVO) {
        QueryWrapper<Studio> queryWrapper = new QueryWrapper<>();

        queryWrapper.like(StringUtils.isNotEmpty(studioVO.getStudio()), "studio", studioVO.getStudio());

        if (studioVO.getLibraryId() != null) {
            Library library = libraryService.getById(studioVO.getLibraryId());
            switch (library.getTypeEnum()) {
                case MOVIE ->
                        queryWrapper.inSql("id", "select distinct movie_studio.studio_id  from movie left join movie_studio on `movie`.id=`movie_studio`.movie_id where `movie`.library_id=" + studioVO.getLibraryId());

                case TV ->
                        queryWrapper.inSql("id", "select distinct tv_studio.studio_id  from tv left join tv_studio on `tv`.id=`tv_studio`.tv_id where `tv`.library_id=" + studioVO.getLibraryId());
                default -> throw new RuntimeException("未知的类型");

            }

        }
        if (studioVO.getLimit() != null) {
            queryWrapper.last("limit " + studioVO.getLimit());
        }
        return studioService.list(queryWrapper);
    }
}




