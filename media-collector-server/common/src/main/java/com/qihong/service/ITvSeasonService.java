package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Tv;
import com.qihong.model.entity.TvSeason;
import com.qihong.model.vo.TvSeasonVO;
import org.jetbrains.annotations.Nullable;
import org.springframework.http.ResponseEntity;

import java.io.File;
import java.util.List;

/**
 *
 */
public interface ITvSeasonService extends IService<TvSeason> {

    TvSeason getByFilePath(String tvSeasonFilePath);


    TvSeason saveSeason(Tv tv, File file);

    void initByFile(TvSeason tvSeason, File file);

    TvSeason newSeason(Tv tv, File file);

    void collectTvSeasonFile(Integer tvSeasonId, File tvSeasonDirectory);

    void removeByTvId(Integer id);

    List<TvSeason> selectByTvId(Integer tvId);

    List<TvSeason> selectList(TvSeasonVO tvSeasonVO);

    TvSeason getByTvIdAndNumber(Integer tvId, Integer seasonNumber);

    TvSeason init(Integer tvId, Integer seasonNumber);

    void removeOne(Integer id, Boolean clearMovieFile);

    @Nullable
    ResponseEntity<byte[]> getPosterResponse(Integer tvSeasonId, Integer width, Double quality);

    @Nullable
    ResponseEntity<byte[]> getBackgroundResponse(Integer tvSeasonId, Integer width, Double quality);
}
