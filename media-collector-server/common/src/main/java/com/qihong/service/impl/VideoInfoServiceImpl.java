package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.VideoInfo;
import com.qihong.model.mapper.VideoInfoMapper;
import com.qihong.service.IVideoInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author qihong
 */
@Service
public class VideoInfoServiceImpl extends ServiceImpl<VideoInfoMapper, VideoInfo> implements IVideoInfoService {

    @Autowired
    private IVideoInfoService videoInfoService;

    @Override
    @Transactional
    public void save(List<VideoInfo> videoInfos) {
        for (VideoInfo videoInfo : videoInfos) {
            videoInfoService.save(videoInfo);
        }
    }

    @Override
    public List<VideoInfo> selectByMovieId(Integer movieId) {
        return videoInfoService.list(new QueryWrapper<VideoInfo>().eq("movie_id", movieId).orderByDesc("default_value"));

    }

    @Override
    public VideoInfo getByMovieFileId(Integer movieFileId) {
        return videoInfoService.getOne(new QueryWrapper<VideoInfo>().eq("movie_file_id", movieFileId));
    }

    @Override
    public void clearByMovieFileId(Integer movieFileId) {
        videoInfoService.remove(new QueryWrapper<VideoInfo>().eq("movie_file_id", movieFileId));
    }
}
