package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.ResourceBackup;


public interface IResourceBackupService extends IService<ResourceBackup> {

    ResourceBackup getByUuidAndFileType(String fileUuid, Integer fileType);

    /**
     * 是否已备份
     */
    boolean isBackuped(String uuid, Integer type);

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
}
