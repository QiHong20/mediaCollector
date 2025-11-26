package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.exception.ServiceException;
import com.qihong.model.entity.ResourceBackup;
import com.qihong.model.enums.BackupStatusEnum;
import com.qihong.model.mapper.ResourceBackupMapper;
import com.qihong.service.IResourceBackupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author lovecode
 * @description 针对表【resource_backup(资源备份表)】的数据库操作Service实现
 * @createDate 2025-01-21 13:08:49
 */
@Service
public class ResourceBackupServiceImpl extends ServiceImpl<ResourceBackupMapper, ResourceBackup>
        implements IResourceBackupService {
    @Autowired
    private IResourceBackupService resourceBackupService;

    @Override
    public ResourceBackup getByUuidAndFileType(String fileUuid, Integer fileType) {
        return resourceBackupService.getOne(new QueryWrapper<ResourceBackup>()
                .eq("uuid", fileUuid)
                .eq("file_type", fileType));
    }

    @Override
    public boolean isBackuped(String uuid, Integer type) {
        ResourceBackup byUuidAndFileType = resourceBackupService.getByUuidAndFileType(uuid, type);

        if (byUuidAndFileType == null) {
            return false;
        }
        return Objects.equals(byUuidAndFileType.getBackupStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType());
    }

    @Override
    public void setNeedBackup(String uuid, Integer type) {
        ResourceBackup resourceBackup = resourceBackupService.getByUuidAndFileType(uuid, type);
        if (resourceBackup == null) {
            return;
        }
        if (Objects.equals(resourceBackup.getBackupStatus(), 1)) {
            throw new ServiceException("文件正在备份中");

        }
        if (resourceBackup.isBackuped()) {
            throw new ServiceException("文件已备份");
        }

        ResourceBackup resourceBackupUpdate = new ResourceBackup();
        resourceBackupUpdate.setOperate(1);
        resourceBackupUpdate.setOperateStatus(0);
        resourceBackupUpdate.setId(resourceBackup.getId());
        resourceBackupService.updateById(resourceBackupUpdate);
    }

    @Override
    public void setNeedMove(String uuid, Integer type) {
        ResourceBackup byUuidAndFileType = resourceBackupService.getByUuidAndFileType(uuid, type);
        if (byUuidAndFileType == null) {
            return;
        }
        ResourceBackup resourceBackupUpdate = new ResourceBackup();
        resourceBackupUpdate.setOperate(2);
        resourceBackupUpdate.setOperateStatus(0);
        resourceBackupUpdate.setId(byUuidAndFileType.getId());
        resourceBackupService.updateById(resourceBackupUpdate);
    }

    @Override
    public void setNeedDelete(String uuid, Integer type) {
        ResourceBackup byUuidAndFileType = resourceBackupService.getByUuidAndFileType(uuid, type);
        if (byUuidAndFileType == null) {
            return;
        }
        ResourceBackup resourceBackupUpdate = new ResourceBackup();
        resourceBackupUpdate.setOperate(3);
        resourceBackupUpdate.setOperateStatus(0);
        resourceBackupUpdate.setId(byUuidAndFileType.getId());
        resourceBackupService.updateById(resourceBackupUpdate);
    }
}




