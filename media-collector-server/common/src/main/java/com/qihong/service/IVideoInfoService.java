package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.VideoInfo;

import java.util.List;

public interface IVideoInfoService extends IService<VideoInfo> {
    void save(List<VideoInfo> videoInfos);

    List<VideoInfo> selectByMovieId(Integer movieId);

    void clearByMovieFileId(Integer movieFileId);

    VideoInfo getByMovieFileId(Integer movieFileId);
}
