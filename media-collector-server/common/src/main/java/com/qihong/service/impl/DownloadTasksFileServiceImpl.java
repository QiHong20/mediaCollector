package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.enums.MagnetDownloadTaskStatusEnum;
import com.qihong.model.mapper.DownloadTasksFileMapper;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.service.DownloadTasksService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    @Lazy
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

    @Override
    public List<DownloadTasksFile> selectByTaskId(Long tasksId) {
        return downloadTasksFileService.list(new QueryWrapper<DownloadTasksFile>().eq("task_id", tasksId));
    }

    @Override
    public List<DownloadTasksFile> selectNeedDownloadByTaskId(Long taskId) {
        return downloadTasksFileService.list(new QueryWrapper<DownloadTasksFile>()
                .eq("task_id", taskId)
                .eq("need_download", 1));
    }

    @Override
    public int countByTaskIdAndStatus(Long taskId, Integer status) {
        return (int) downloadTasksFileService.count(new QueryWrapper<DownloadTasksFile>()
                .eq("task_id", taskId)
                .eq("status", status));
    }

    @Override
    @Transactional
    public void setFileFinish(String infoHash, int fileIndex) {
        DownloadTasksFile downloadTasksFile = downloadTasksFileService.getByInfoHashAndIndex(infoHash, fileIndex);
        if (!Objects.equals(downloadTasksFile.getNeedDownload(), 1)) {
            return;
        }
        DownloadTasksFile downloadTasksFileUpdate = new DownloadTasksFile();
        downloadTasksFileUpdate.setId(downloadTasksFile.getId());
        downloadTasksFileUpdate.setStatus(MagnetDownloadTaskStatusEnum.FINISHED.getType());
        downloadTasksFileService.updateById(downloadTasksFileUpdate);

        DownloadTasks downloadTasksUpdate = new DownloadTasks();

        downloadTasksUpdate.setId(downloadTasksFile.getTaskId());
        downloadTasksUpdate.setCompleteFileCount(downloadTasksFileService.countByTaskIdAndStatus(downloadTasksFile.getTaskId(), 2));
        downloadTasksService.updateById(downloadTasksUpdate);
    }

    @Override
    public long countFinishedFiles(String s) {

        return downloadTasksFileService.count(new QueryWrapper<DownloadTasksFile>()
                .eq("info_hash", s)
                .eq("status", MagnetDownloadTaskStatusEnum.FINISHED.getType()));
    }
}




