package com.qihong.service;

import com.qihong.common.task.executor.BaseTask;
import com.qihong.model.entity.ResourceBackup;
import com.qihong.model.enums.BackupFileTypeEnum;
import com.qihong.model.enums.BackupStatusEnum;
import com.qihong.model.vo.BaseBackupTaskInfoVO;
import com.qihong.utils.JsonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;


/**
 * 文件备份抽象类
 */
@Service
abstract class FileBackupService<T extends BaseBackupTaskInfoVO> {

    @Autowired
    protected IResourceBackupService resourceBackupService;

    protected abstract T getBackupTaskInfo(ResourceBackup resourceBackup);

    abstract String getBackupFilePath(File file);

    @Retryable(retryFor = BaiDuYunService.BaiduTokenExpiredException.class)
    public abstract void moveFile(String uuid, Integer fileType, File newPathFile);

    @Retryable(retryFor = BaiDuYunService.BaiduTokenExpiredException.class)
    public abstract void moveFile(String uuid, Integer fileType, String newPath);

    public abstract File getFile(String uuid, Integer fileType);

    public abstract byte[] getFileBytes(String uuid, Integer fileType);

    public abstract byte[] getFileBytes(String uuid, Integer fileType, long start, long end);

    public abstract InputStream getFileInputStream(ResourceBackup backupTask);

    public abstract InputStream getFileInputStream(String uuid, Integer fileType);

    public abstract byte[] getFileBytes(ResourceBackup resourceBackup, long start, long end);

    public abstract void getFileInputStreamWriteOutputStream(String uuid, Integer fileType, long start, long end, OutputStream os);

    protected abstract String getSource();


    /**
     * 获取任务，没有则初始化
     *
     * @param fileUuid
     * @param fileType
     * @param file
     * @param dataPwd
     * @return
     * @see BackupFileTypeEnum#getType()
     */
    ResourceBackup initTask(String fileUuid, Integer fileType, File file, String dataPwd) {
        //获取备份任务
        ResourceBackup resourceBackup = resourceBackupService.getByUuidAndFileType(fileUuid, fileType);

        if (resourceBackup == null) {
            resourceBackup = new ResourceBackup();
            resourceBackup.setUuid(fileUuid);
            resourceBackup.setDataPwd(dataPwd);
            resourceBackup.setFileType(fileType);
            resourceBackup.setFilePath(file.getPath());
            resourceBackup.setFileSize(file.length());
            String baiduPath = this.getBackupFilePath(file);
            resourceBackup.setBackupFilePath(baiduPath);
            resourceBackup.setBackupSource(getSource());
//            //移动
//            resourceBackup.setMoveStatus(BackupStatusEnum.NO.getType());
//            //删除
//            resourceBackup.setDeleteStatus(BackupStatusEnum.NO.getType());
//            //备份
//            resourceBackup.setUploadStatus(BackupStatusEnum.BACKUPING.getType());
            resourceBackup.setBackupStatus(BackupStatusEnum.NO.getType());
            resourceBackup.setOperate(0);
            resourceBackup.setOperateStatus(0);
            this.getBackupTaskInfo(resourceBackup);
            resourceBackupService.save(resourceBackup);
        }
        return resourceBackup;
    }

    ResourceBackup getBackupTask(String fileUuid, Integer fileType) {
        ResourceBackup resourceBackup = resourceBackupService.getByUuidAndFileType(fileUuid, fileType);

        if (resourceBackup == null) {
            throw new RuntimeException("未找到该备份");
        }
        return resourceBackup;
    }

    void updateBackupTask(ResourceBackup backup) {
        // 更新备份任务进度（用于断点续传）
        if (backup.getTaskInfo() != null) {

            backup.setBackupData(JsonUtils.toJson(backup.getTaskInfo()));
        }
        resourceBackupService.updateById(backup);
    }

//    abstract getFile();
//
//    abstract getBytes();
//
//    abstract getBytes();

    /**
     * 备份
     *
     * @param file
     * @param fileUuid
     * @param progressHandler
     */
    public abstract ResourceBackup upload(File file, String fileUuid, Integer fileType, String dataPwd, BaseTask.ProgressHandler progressHandler);


    void movieFile(String fileUuid, Integer fileType, String newFilePath) {

    }


    void deleteFile(String fileUuid, Integer fileType) {

    }

}
