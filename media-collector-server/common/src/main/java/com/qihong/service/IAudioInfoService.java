package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.AudioInfo;

import java.util.List;

public interface IAudioInfoService extends IService<AudioInfo> {


    List<AudioInfo> selectByMovieId(Integer movieId);

    void clear(Integer movieId);

    List<AudioInfo> selectByMovieFileId(Integer movieFileId);
}
