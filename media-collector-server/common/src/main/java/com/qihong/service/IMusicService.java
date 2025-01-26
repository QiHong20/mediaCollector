package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Music;

import java.io.File;

/**
 *
 */
public interface IMusicService extends IService<Music> {

    void newMusic(Integer libraryId, File file);

    void newMusicFile(Integer libraryId, File file);
}
