package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Studio;
import com.qihong.model.vo.StudioVO;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【studio】的数据库操作Service
 * @createDate 2022-07-12 19:54:51
 */
public interface IStudioService extends IService<Studio> {

    void checkDb(Studio studio);

    Studio getByStudio(String studio);

    Studio getByTmdbId(Integer tmdbId);

    List<Studio> list(StudioVO studioVO);
}
