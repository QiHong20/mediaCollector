package com.qihong.service.impl;

import com.qihong.common.task.FfmpegTask;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.MoviePreview;
import com.qihong.model.entity.Resource;
import com.qihong.model.enums.*;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 资源恢复
 */
@Service
@Slf4j
public class ResourceRecoveryService {


    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private BaiDuYunService baiDuYunService;

    @Autowired
    private ICollectionsService collectionService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IMoviePreviewService moviePreviewService;

    @Autowired
    private CommonFileCacheService commonFileCacheService;

    @Autowired
    private BigFileCacheService bigFileCacheService;

    @Autowired
    private ILibraryService libraryService;


    /**
     * 尝试恢复原数据
     *
     * @param resource 资源对象
     */

    public byte[] tryToRecoveryData(Resource resource) {
        String uuid = resource.getUuid();
        //尝试恢复
        switch (resource.getSourceTypeEnum()) {
            case MOVIE_PREVIEW -> {
                return this.recoveryMoviePreview(resource, uuid);
            }
            case COLLECTION -> {
                return collectionService.generateThumb(resource.getUuid());
            }
            case MOVIE_FILE -> {
                return this.recoveryMovieFile(resource, uuid);
            }
            default -> {
                return null;
            }
        }
    }

    private byte[] recoveryMovieFile(Resource resource, String uuid) {
        MovieFile movieFile = movieFileService.getByUuid(uuid);

        if (movieFile != null) {
            File file = new File(movieFile.getFilePath());
            if (file.exists()) {
                resource.setFilePath(movieFile.getFilePath());
                resourceService.updateById(resource);
                return FileUtils.toBytes(movieFile.getFilePath());
            } else {
                //尝试文件读取
                if (!StringUtils.isEmpty(movieFile.getFilePath())) {
                    File fileItem = new File(movieFile.getFilePath());
                    if (fileItem.exists()) {
                        return FileUtils.toBytes(movieFile.getFilePath());
                    }
                }

                //尝试数据库读取
//                            if (Objects.equals(movieFileItem.getDownloaded(), 1)) {
//                                Resource byUuid = resourceService.getOne(new QueryWrapper<Resource>().eq("uuid",movieFileItem.getUuid()));
//
//                                if (byUuid != null && StringUtils.isNotEmpty(byUuid.getData())) {
//                                    return FileUtils.toBytesFromBase64(byUuid.getData());
//                                }
//                            }
                //尝试百度云读取
                try {

                    BackupFileTypeEnum backupFileTypeEnum;
                    if (movieFile.getMovieFileTypeEnum() == MovieFileTypeEnum.CARTOON_PAGE && movieFile.getSourceTypeEnum() == MovieFileSourceEnum.PART) {
                        backupFileTypeEnum = BackupFileTypeEnum.CARTOON;
                    } else if (movieFile.getMovieFileTypeEnum() == MovieFileTypeEnum.CARTOON_PAGE) {
                        backupFileTypeEnum = BackupFileTypeEnum.CARTOON_PAGE;
                    } else if (movieFile.getMovieFileTypeEnum() == MovieFileTypeEnum.NFO) {
                        backupFileTypeEnum = BackupFileTypeEnum.MOVIE_FILE;
                    } else {
                        log.error("未知的恢复类型：{}", movieFile.getMovieFileTypeEnum());
                        return null;
                    }
                    return baiDuYunService.getFileBytes(movieFile.getUuid(), backupFileTypeEnum.getType());
                } catch (Exception e) {
                    return null;
                }

//                List<MovieFile> movieFileList = new ArrayList<>();
//                if (movieFile.getMovieId() != null) {
//                    movieFileList = movieFileService.selectByMovieIdAndType(movieFile.getMovieId(), movieFile.getMovieFileType());
//                } else if (movieFile.getTvEpisodeId() != null) {
//                    movieFileList = movieFileService.selectByTvEpisodeIdAndType(movieFile.getTvEpisodeId(), movieFile.getMovieFileType());
//                } else if (movieFile.getTvSeasonId() != null) {
//                    movieFileList = movieFileService.selectTvSeasonFileByTvSeasonIdAndType(movieFile.getTvSeasonId(), movieFile.getMovieFileType());
//                } else if (movieFile.getTvId() != null) {
//                    movieFileList = movieFileService.selectTvFileByTvIdAndType(movieFile.getTvId(), movieFile.getMovieFileType());
//                }
//
//                for (MovieFile movieFileItem : movieFileList) {
//                    //尝试文件读取
//                    if (!StringUtils.isEmpty(movieFileItem.getFilePath())) {
//                        File fileItem = new File(movieFileItem.getFilePath());
//                        if (fileItem.exists()) {
//                            return FileUtils.toBytes(movieFile.getFilePath());
//                        }
//                    }
//
//                    //尝试数据库读取
////                            if (Objects.equals(movieFileItem.getDownloaded(), 1)) {
////                                Resource byUuid = resourceService.getOne(new QueryWrapper<Resource>().eq("uuid",movieFileItem.getUuid()));
////
////                                if (byUuid != null && StringUtils.isNotEmpty(byUuid.getData())) {
////                                    return FileUtils.toBytesFromBase64(byUuid.getData());
////                                }
////                            }
//                    //尝试百度云读取
//                    try {
//                        return baiDuYunService.getFileBytes(movieFileItem.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType());
//                    } catch (Exception e) {
//                        return null;
//                    }
//                }
            }

        }
        return null;
    }

    private byte[] recoveryMoviePreview(Resource resource, String uuid) {
        MoviePreview moviePreview = moviePreviewService.getByUuidOrGifUuid(uuid);
        if (moviePreview == null) {
            return null;
        }
        MoviePreviewTypeEnum moviePreviewType = moviePreview.getMoviePreviewType();
        MoviePreviewRoleEnum roleType = moviePreview.getRoleType();
        CountDownLatch countDownLatch = new CountDownLatch(1);
        MoviePreviewSourceEnum sourceEnum = moviePreview.getSourceEnum();

        FileCacheService fileCacheService = moviePreviewType == MoviePreviewTypeEnum.VIDEO ? bigFileCacheService : commonFileCacheService;
        return fileCacheService.getBytes(resource.getUuid(), key -> {
            Integer movieFileId = moviePreview.getMovieFileId();
            MovieFile movieFile = movieFileService.getById(movieFileId);
            //默认生成图片且已上传
            if (moviePreviewType == MoviePreviewTypeEnum.IMAGE
                    && resourceBackupService.isBackup(movieFile.getId().toString(), BackupFileTypeEnum.PREVIEW_SET_ZIP.getType())
//                    && movieFile.getBaiduyunPreviewFsId() != null
                    && sourceEnum == MoviePreviewSourceEnum.SYSTEM
            ) {
                //尝试从百度云获取
                File file = baiDuYunService.getFile(movieFile.getId().toString(), BackupFileTypeEnum.PREVIEW_SET_ZIP.getType());

                try (ZipInputStream zipInputStream = new ZipInputStream(new FileInputStream(file))) {
                    while (true) {
                        ZipEntry nextEntry = zipInputStream.getNextEntry();
                        if (nextEntry == null) {
                            return null;
                        }
                        if (StringUtils.equals(nextEntry.getName(), uuid)) {

                            return IOUtils.toByteArray(zipInputStream);
                        }
                        zipInputStream.closeEntry();
                    }

                } catch (Exception e) {
                    log.error("error is ", e);
                }


            }
            //默认生成视频且已上传
            else if (moviePreviewType == MoviePreviewTypeEnum.VIDEO
//                    && movieFile.getBaiduyunPreviewVideoFsId() != null
                    && resourceBackupService.isBackup(movieFile.getId().toString(), BackupFileTypeEnum.PREVIEW_VIDEO_SET_ZIP.getType())
                    && sourceEnum == MoviePreviewSourceEnum.SYSTEM
            ) {
                //尝试从百度云获取
//                File file = baiDuYunService.getFile(movieFile.getBaiduyunPreviewVideoFsId(), data -> data);
                File file = baiDuYunService.getFile(movieFile.getId().toString(), BackupFileTypeEnum.PREVIEW_VIDEO_SET_ZIP.getType());

                try (ZipInputStream zipInputStream = new ZipInputStream(new FileInputStream(file))) {
                    while (true) {
                        ZipEntry nextEntry = zipInputStream.getNextEntry();
                        if (nextEntry == null) {
                            return null;
                        }
                        if (StringUtils.equals(nextEntry.getName(), uuid)) {

                            return IOUtils.toByteArray(zipInputStream);
                        }
                        zipInputStream.closeEntry();
                    }

                } catch (Exception e) {
                    log.error("error is ", e);
                }
            }
            //源文件存在或已备份
            else if (new File(movieFile.getFilePath()).exists() || resourceBackupService.isBackup(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType())) {

                File destFile = resourceService.getTempFile(movieFile.getLibraryId(), moviePreview.getUuid(), roleType == MoviePreviewRoleEnum.PREVIEW ? MoviePreviewTypeEnum.VIDEO.getSuffix() : moviePreviewType.getSuffix());
                try {
                    FfmpegTask generatePreviewTask = moviePreviewService.getGeneratePreviewTask(moviePreview.getId(), roleType, moviePreviewType, destFile)
                            .successHandle((o) -> countDownLatch.countDown())
                            .errorHandle(o -> countDownLatch.countDown());
                    switch (moviePreviewType) {
                        case IMAGE -> {
                            if (new File(movieFile.getFilePath()).exists()) {
                                asyncHandleService.runFastFfmpegTask(generatePreviewTask);
                            } else {
                                asyncHandleService.runSlowFfmpegTask(generatePreviewTask);
                            }
                        }
                        case VIDEO -> asyncHandleService.runSlowFfmpegTask(generatePreviewTask);
                    }
                    resource.setFilePath(destFile.getAbsolutePath());
                    resource.setFileSize(destFile.length());
                    resource.setSuffix(FileUtils.getSuffixName(destFile));

                    resourceService.updateById(resource);

                    countDownLatch.await(120, TimeUnit.SECONDS);
                    byte[] bytes = FileUtils.toBytes(destFile);
                    if (bytes == null) {
                        log.info("生成预览图失败");
                    } else {

                        log.info("生成预览图:结果：{}", bytes.length);
                    }

                    destFile.delete();
                    return bytes;
                } catch (Exception e) {
                    log.error("error is", e);
                    return FileUtils.toBytes(destFile);
                }
            }


            return null;


        });
    }


}




