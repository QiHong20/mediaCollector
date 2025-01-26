package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.MusicFile;
import com.qihong.model.enums.MusicFileTypeEnum;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.model.mapper.MusicFileMapper;
import com.qihong.service.IMusicFileService;
import com.qihong.service.IMusicService;
import com.qihong.service.IResourceService;
import com.qihong.utils.AudioUtils;
import com.qihong.utils.UuidUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.Objects;

/**
 *
 */
@Service
public class MusicFileServiceImpl extends ServiceImpl<MusicFileMapper, MusicFile>
        implements IMusicFileService {

    @Autowired
    private IMusicFileService musicFileService;

    @Autowired
    private IMusicService musicService;

    @Autowired
    private IResourceService resourceService;

    @Override
    public long countByFilePath(String filePath) {
        return musicFileService.count(new QueryWrapper<MusicFile>().eq("file_path", filePath));
    }

    @Override
    public void saveMusic(Integer musicFileId) {
        MusicFile musicFile = musicFileService.getById(musicFileId);

        if (!Objects.equals(musicFile.getType(), MusicFileTypeEnum.MUSIC.getType())) {
            return;
        }
        AudioUtils.AudioTagVO tag = AudioUtils.getTag(musicFile.getFilePath());
        //TODO cue文件如何处理
//TODO        musicService.countByMusicFileIdAnd


    }


    @Override
    @Transactional
    public MusicFile newLocalMusicFile(Integer musicId, File file, Integer libraryId) {
        try {
            if (musicFileService.countByFilePath(file.getAbsolutePath()) > 0) {
                return null;
            }
            MusicFile movieFile = MusicFile.from(file);
            movieFile.setMusicId(musicId);
            movieFile.setLibraryId(libraryId);
            movieFile.setUuid(UuidUtils.getStringUuid());
            musicFileService.save(movieFile);
            resourceService.newResource(ResourceSourceTypeEnum.MUSIC_FILE, movieFile.getUuid(), file);

            return movieFile;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }
}




