package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.MusicFile;

import java.io.File;

/**
 *
 */
public interface IMusicFileService extends IService<MusicFile> {

    long countByFilePath(String filePath);

    /**
     * 获取音乐
     *
     * @param id
     */
    void saveMusic(Integer id);

    MusicFile newLocalMusicFile(Integer musicId, File file, Integer libraryId);

}
