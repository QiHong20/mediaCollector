package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.model.mapper.DownloadTasksFileMapper;
import com.qihong.service.DownloadTasksService;
import com.qihong.utils.FileUtils;
import org.libtorrent4j.Priority;
import org.libtorrent4j.TorrentHandle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Objects;

/**
 *
 */
@Service
public class DownloadTasksFileServiceImpl extends ServiceImpl<DownloadTasksFileMapper, DownloadTasksFile>
        implements DownloadTasksFileService {

    @Autowired
    private DownloadTasksFileService downloadTasksFileService;

    @Autowired
    private DownloadTasksService downloadTasksService;

    @Override
    public List<DownloadTasksFile> selectByInfoHash(String infoHash) {
        return downloadTasksFileService.list(new QueryWrapper<DownloadTasksFile>()
                .eq("info_hash", infoHash)
                .orderByAsc("`index`")
        );
    }

    @Override
    public DownloadTasksFile getByInfoHashAndIndex(String infoHash, Integer index) {
        return downloadTasksFileService.getOne(new QueryWrapper<DownloadTasksFile>().eq("info_hash", infoHash).eq("`index`", index));
    }

    @Override
    public DownloadTasksFile getByTaskIdAndFileIndex(Long taskId, Integer fileIndex) {
        return downloadTasksFileService.getOne(new QueryWrapper<DownloadTasksFile>().eq("task_id", taskId).eq("`index`", fileIndex));
    }

    @Override
    public void readByteRange(OutputStream os, DownloadTasksFile downloadTasksFile, long start, long end) throws IOException {
        if (downloadTasksFile == null) {
            throw new RuntimeException("未找到该文件");
        }
        downloadTasksService.readByteRange(os, downloadTasksFile.getTaskId(), downloadTasksFile.getIndex(), start, end);
    }

    /**
     * 获取某个文件的某段字节
     */
    public byte[] getFileByte(Long id, long start, long end) {
        DownloadTasks downloadTasks = downloadTasksService.getById(id);

        return null;
    }
}




