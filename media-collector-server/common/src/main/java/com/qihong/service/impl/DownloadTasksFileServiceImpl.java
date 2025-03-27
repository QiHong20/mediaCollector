package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.model.mapper.DownloadTasksFileMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 *
 */
@Service
public class DownloadTasksFileServiceImpl extends ServiceImpl<DownloadTasksFileMapper, DownloadTasksFile>
    implements DownloadTasksFileService{

    @Autowired
    private DownloadTasksFileService downloadTasksFileService;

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
}




