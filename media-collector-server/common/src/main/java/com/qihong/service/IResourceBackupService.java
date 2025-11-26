package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.ResourceBackup;

import java.util.List;

/**
 * @author lovecode
 * @description 针对表【resource_backup(资源备份表)】的数据库操作Service
 * @createDate 2025-01-21 13:08:49
 */
public interface IResourceBackupService extends IService<ResourceBackup> {

    ResourceBackup getByUuidAndFileType(String fileUuid, Integer fileType);

    List<ResourceBackup> getByInUuidAndFileType(List<String> fileUuid, Integer fileType);

    boolean isBackup(String uuid, Integer type);

    void setNeedMove(String uuid, Integer type);

    void setNeedDelete(String uuid, Integer type);

    void setNeedDeleteBatch(List<String> uuid, Integer type);
}
