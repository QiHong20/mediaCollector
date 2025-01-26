package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Music;
import com.qihong.model.entity.MusicFile;
import com.qihong.model.mapper.MusicMapper;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.IMusicFileService;
import com.qihong.service.IMusicService;
import com.qihong.utils.FileUtils;
import com.qihong.websocket.WebsocketService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 */
@Service
@Slf4j
public class MusicServiceImpl extends ServiceImpl<MusicMapper, Music>
        implements IMusicService {

    @Autowired
    private IMusicService musicService;

    @Autowired
    private IMusicFileService musicFileService;

    @Autowired
    private WebsocketService websocketService;


    @Autowired
    private AsyncHandleService asyncHandleService;

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newMusic(Integer libraryId, File file) {
        //检测是否已有该影片
        if (this.checkNewMusic(file)) {
            return;
        }

        log.info("文件系统发现新影片：{}", file.getName());
        //生成音乐对象
        MusicFile musicFile = musicFileService.newLocalMusicFile(null, file, libraryId);
        musicFileService.saveMusic(musicFile.getId());
        log.debug("新影片完成保存");
    }


    private boolean checkNewMusic(File file) {
        String filePath = file.getAbsolutePath();
        if (!file.exists()) {
            return true;
        }
        long count = musicFileService.countByFilePath(filePath);
        //已扫描过则退出
        return count > 0;
    }


    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newMusicFile(Integer libraryId, File file) {
//        videoFile.getDirectory().waitFileAddEnd();
        //是否主文件模式（一个文件夹一部影片，此时该文件夹内的所有照片都是该影片的海报等影片）

        //TODO 是否需要检测单文件夹模式
        //查找该文件所属影片
        MusicFile musicFileBelong = getMusicFileBelonged(file);
        if (musicFileBelong != null) {
            setMusicFileBelonged(file, musicFileBelong.getMusicId());
        }
        MusicFile musicFile = musicFileService.
                newLocalMusicFile(musicFileBelong != null ? musicFileBelong.getMusicId() : null, file, libraryId);
        if (musicFile == null) {
            log.error("异常的音乐文件:{}", file.getAbsolutePath());
            return;
        }
        log.info("保存成功 {}", file.getName());

        if (musicFileBelong != null) {
// TODO           asyncHandleService.waitTimeAsyncHandle(o -> websocketService.notifyRefreshMusicInfo(musicFileBelong.getMusicId()), 2000);
        }

    }

    private MusicFile getMusicFileBelonged(File file) {
        String parentPath = file.getAbsoluteFile().getParentFile().getAbsolutePath();
        String musicName = FileUtils.getMusicName(file);
        return musicFileService.getOne(new QueryWrapper<MusicFile>()
                .isNotNull("music_id")
                .likeRight("file_path", new File(parentPath, musicName).getAbsolutePath().replaceAll("\\\\", "\\\\\\\\"))
                .last("limit 1 "));
    }

    private void setMusicFileBelonged(File file, Integer musicId) {
        String parentPath = file.getAbsoluteFile().getParentFile().getAbsolutePath();
        String musicName = FileUtils.getMusicName(file);
        List<Integer> collect = musicFileService.list(new QueryWrapper<MusicFile>()
                .isNull("music_id")
                .likeRight("file_path", new File(parentPath, musicName).getAbsolutePath().replaceAll("\\\\", "\\\\\\\\"))
        ).stream().map(MusicFile::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        musicFileService.update(new LambdaUpdateWrapper<MusicFile>()
                .in(MusicFile::getId, collect)
                .set(MusicFile::getMusicId, musicId)
        );
    }
}




