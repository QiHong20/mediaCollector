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

    /**
     * 是否已备份
     */
    boolean isBackuped(String uuid, Integer type);

    List<ResourceBackup> getByInUuidAndFileType(List<String> fileUuid, Integer fileType);

    /**
     * 设置资源需要备份
     * 只有在未备份/备份失败下执行该方法
     */
    void setNeedBackup(String uuid, Integer type);

    /**
     * 设置需要移动位置标识
     * 只能在备份成功状态下执行
     *
     */
    void setNeedMove(String uuid, Integer type);

    /**
     * 设置需要删除标识
     * 可以在任何情况下执行
     */
    void setNeedDelete(String uuid, Integer type);

    void setNeedDeleteBatch(List<String> uuid, Integer type);
}
