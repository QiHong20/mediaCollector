package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.exception.ServiceException;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Tv;
import com.qihong.model.entity.TvSeason;
import com.qihong.model.enums.BackupFileTypeEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.mapper.TvSeasonMapper;
import com.qihong.model.vo.TvSeasonVO;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.Serializable;
import java.util.List;

/**
 *
 */
@Service
@Slf4j
public class TvSeasonServiceImpl extends ServiceImpl<TvSeasonMapper, TvSeason>
        implements ITvSeasonService {

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IBaiduDeleteFileTaskService baiduDeleteFileTaskService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;


    @Override
    public TvSeason getByFilePath(String tvSeasonFilePath) {
        return tvSeasonService.getOne(new QueryWrapper<TvSeason>().eq("file_path", tvSeasonFilePath));
    }

    private static Integer getSeasonNumber(String name) {
        String replace = name.replaceAll("\\D", "");

        if (!NumberUtils.isParsable(replace)) {
            log.error("未识别到季：{}", name);
            throw new ServiceException("错误的季名称");
        }

        return NumberUtils.toInt(replace);
    }

    @Override
    public TvSeason saveSeason(Tv tv, File file) {
        TvSeason tvSeason = new TvSeason();
        // 获取当前season Number
        Integer seasonNumber = getSeasonNumber(file.getName());
        tvSeason.setNumber(seasonNumber);

        tvSeason.setLibraryId(tv.getLibraryId());
        tvSeason.setTvId(tv.getId());


        tvSeason.setTitle(file.getName());

        tvSeasonService.initByFile(tvSeason, file);
        tvSeasonService.save(tvSeason);
        return tvSeason;
    }

    @Override
    public void initByFile(TvSeason tvSeason, File file) {
        tvSeason.setFilePath(file.getAbsolutePath());
        tvSeason.setFileName(file.getName());
        tvSeason.setOriginalFilePath(file.getAbsolutePath());
        tvSeason.setOriginalFileName(file.getName());
    }

    @Override
    public TvSeason newSeason(Tv tv, File file) {
        TvSeason tvSeason = tvSeasonService.getByFilePath(file.getAbsolutePath());
        if (tvSeason == null) {
            //获取number
            Integer seasonNumber = getSeasonNumber(file.getName());
            tvSeason = tvSeasonService.getByTvIdAndNumber(tv.getId(), seasonNumber);
            if (tvSeason != null && StringUtils.isEmpty(tvSeason.getFilePath())) {
                tvSeasonService.initByFile(tvSeason, file);
                tvSeasonService.updateById(tvSeason);
            }
        }
        if (tvSeason == null) {
            tvSeason = tvSeasonService.saveSeason(tv, file);
        }

        return tvSeason;
    }

    @Override
    public TvSeason getById(Serializable id) {

        TvSeasonVO tvSeasonVO = new TvSeasonVO();
        tvSeasonVO.setId((Integer) id);

        List<TvSeason> tvSeasonList = tvSeasonService.selectList(tvSeasonVO);


        if (!CollectionUtils.isEmpty(tvSeasonList)) {
            return tvSeasonList.get(0);
        }
        return null;


    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void collectTvSeasonFile(Integer tvSeasonId, File seasonDirectory) {
        TvSeason tvSeason = tvSeasonService.getById(tvSeasonId);
        List<File> files = FileUtils.getFiles(seasonDirectory, v -> !v.isDirectory());
        if (CollectionUtils.isEmpty(files)) {
            return;
        }

        List<File> seasonFileLst = files.stream().filter(v -> !FileUtils.isVideo(v)).toList();
        for (File seasonFile : seasonFileLst) {
            MovieFile otherTvFile = movieFileService.getByFilePath(seasonFile.getAbsolutePath());
            if (otherTvFile == null) {
                otherTvFile = tvService.newTvFile(tvSeason.getLibraryId(), seasonFile);
            }
            if (otherTvFile.getTvEpisodeId() != null) {
                continue;
            }
            if (otherTvFile.getTvSeasonId() == null || otherTvFile.getTvId() == null) {
                otherTvFile.setTvId(tvSeason.getTvId());
                otherTvFile.setTvSeasonId(tvSeasonId);
                movieFileService.updateById(otherTvFile);
            }
        }
    }

    @Override
    public void removeByTvId(Integer tvId) {
        tvSeasonService.remove(new QueryWrapper<TvSeason>().eq("tv_id", tvId));
    }


    private QueryWrapper<TvSeason> getWrapper(TvSeasonVO tvSeasonVO) {
        QueryWrapper<TvSeason> wrapper = new QueryWrapper<>();
        wrapper.eq(tvSeasonVO.getId() != null, "`tv_season`.id", tvSeasonVO.getId());
        wrapper.eq(tvSeasonVO.getTvId() != null, "`tv_season`.tv_id", tvSeasonVO.getTvId());
        if (tvSeasonVO.getUserId() != null) {
            wrapper.and(v -> v.or(vv -> vv.eq("`user_entity`.user_id", tvSeasonVO.getUserId()))
                    .or(vv -> vv.isNull("`user_entity`.user_id"))
            );
        }
        wrapper.orderByAsc("number");
        return wrapper;

    }

    @Override
    public List<TvSeason> selectByTvId(Integer tvId) {
        TvSeasonVO tvSeasonVO = new TvSeasonVO();
        tvSeasonVO.setTvId(tvId);
        return tvSeasonService.selectList(tvSeasonVO);
    }

    @Override
    public List<TvSeason> selectList(TvSeasonVO tvSeasonVO) {
        QueryWrapper<TvSeason> wrapper = this.getWrapper(tvSeasonVO);
        return this.getBaseMapper().selectTvSeasonList(wrapper);
    }

    @Override
    public TvSeason getByTvIdAndNumber(Integer tvId, Integer seasonNumber) {
        return tvSeasonService.getOne(new QueryWrapper<TvSeason>().eq("tv_id", tvId).eq("number", seasonNumber));
    }


    @Override
    public TvSeason init(Integer tvId, Integer seasonNumber) {

        TvSeason tvSeason = new TvSeason();
        tvSeason.setTvId(tvId);
        tvSeason.setNumber(seasonNumber);
        tvSeasonService.save(tvSeason);
        return tvSeason;
    }

    @Override
    public void removeOne(Integer tvSeasonId, Boolean clearMovieFile) {
        tvSeasonService.removeById(tvSeasonId);
        tvEpisodeService.removeByTvSeasonId(tvSeasonId);

        if (clearMovieFile) {
            List<MovieFile> tvFileList = movieFileService.selectByTvSeasonId(tvSeasonId);
            tvFileList.forEach(v -> resourceBackupService.setNeedDelete(v.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType()));
            movieFileService.remove(new QueryWrapper<MovieFile>().eq("tv_season_id", tvSeasonId)
                    .eq("type", MovieFileTypeEnum.VIDEO.getType()));
            movieFileService.update(new LambdaUpdateWrapper<MovieFile>().eq(MovieFile::getTvSeasonId, tvSeasonId)
                    .set(MovieFile::getTvId, null)
                    .set(MovieFile::getTvSeasonId, null)
                    .set(MovieFile::getTvEpisodeId, null)
            );
//TODO             subtitleInfoService.remove(new QueryWrapper<SubtitleInfo>().eq("movie_id", movieId));
//            audioInfoService.remove(new QueryWrapper<AudioInfo>().eq("movie_id", movieId));
//            videoInfoService.remove(new QueryWrapper<VideoInfo>().eq("movie_id", movieId));
//            moviePreviewService.remove(new QueryWrapper<MoviePreview>().eq("movie_id", movieId));
        }
    }

    @Nullable
    @Override
    public ResponseEntity<byte[]> getPosterResponse(Integer tvSeasonId, Integer width, Double quality) {
        MovieFile movieFile = movieFileService.getByTvSeasonIdAndType(tvSeasonId, MovieFileTypeEnum.POSTER);
        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }
        return null;
    }


    @Nullable
    @Override
    public ResponseEntity<byte[]> getBackgroundResponse(Integer tvSeasonId, Integer width, Double quality) {
        MovieFile movieFile = movieFileService.getByTvSeasonIdAndType(tvSeasonId, MovieFileTypeEnum.BACKGROUND);
        if (movieFile == null) {
            movieFile = movieFileService.getByTvSeasonIdAndType(tvSeasonId, MovieFileTypeEnum.JACKET_IMG);
        }

        if (movieFile == null) {
            movieFile = movieFileService.getByTvSeasonIdAndType(tvSeasonId, MovieFileTypeEnum.MOVIE_IMAGE);
        }

        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }
        return null;
    }

}




