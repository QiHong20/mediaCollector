package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.AudioInfo;
import com.qihong.model.mapper.AudioInfoMapper;
import com.qihong.service.IAudioInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author qihong
 */
@Service
public class AudioInfoServiceImpl extends ServiceImpl<AudioInfoMapper, AudioInfo> implements IAudioInfoService {

    @Autowired
    private IAudioInfoService audioInfoService;

    @Override
    public List<AudioInfo> selectByMovieId(Integer movieId) {
        return audioInfoService.list(new QueryWrapper<AudioInfo>().eq("movie_id", movieId));
    }

    @Override
    public List<AudioInfo> selectByMovieFileId(Integer movieFileId) {
        return audioInfoService.list(new QueryWrapper<AudioInfo>().eq("movie_file_id", movieFileId));
    }

    @Override
    public void clear(Integer movieFileId) {
        audioInfoService.remove(new QueryWrapper<AudioInfo>().eq("movie_file_id", movieFileId));
    }


}
