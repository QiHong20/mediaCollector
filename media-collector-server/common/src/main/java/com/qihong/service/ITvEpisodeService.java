package com.qihong.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.TvEpisode;
import com.qihong.model.vo.EpisodeSetSeasonNumberRequestVO;
import com.qihong.model.vo.TvEpisodeUpdateRequestVO;
import com.qihong.model.vo.TvEpisodeVO;
import org.jetbrains.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;

/**
 *
 */
public interface ITvEpisodeService extends IService<TvEpisode> {


    @Transactional
    void collectTvEpisodeFile(Integer tvSeasonId, File seasonDirectory);

    TvEpisode newEpisode(Integer tvSeasonId, MovieFile videoFile);

    void removeByTvId(Integer tvId);

    void removeByTvSeasonId(Integer tvId);

    List<TvEpisode> selectBySeasonId(Integer seasonId);

    List<TvEpisode> selectByTvId(Integer tvId);

    TvEpisode getBySeasonIdAndNumber(Integer id, Integer episodeNumber);

    TvEpisode init(Integer seasonId, Integer episodeNumber);

    List<TvEpisode> selectList(TvEpisodeVO tvEpisodeVO);

    Page<TvEpisode> selectPage(Page<TvEpisode> page, TvEpisodeVO tvEpisodeVO);

    long countByTvSeasonId(Integer tvSeasonId);

    long countByTvId(Integer tvId);

    void setSeasonNumber(EpisodeSetSeasonNumberRequestVO episodeSetSeasonNumberRequestVO);

    @Nullable
    ResponseEntity<byte[]> getPosterResponse(Integer tvEpisodeId, Integer width, Double quality);

    @Nullable
    ResponseEntity<byte[]> getBackgroundResponse(Integer tvEpisodeId, Integer width, Double quality);


    void checkAndRecoveryData(Integer id);

    void edit(TvEpisodeUpdateRequestVO tvEpisodeUpdateRequestVO);

    void updateOneAndClearCache(TvEpisode tvEpisode);

    List<TvEpisode> getBySeasonId(Integer seasonId);
}
