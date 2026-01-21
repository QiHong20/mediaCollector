package com.qihong.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.ResourceBackup;
import com.qihong.model.enums.CartoonFileTypeEnum;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.vo.BaiduyunConfigVO;
import com.qihong.model.vo.ConfigVo;
import com.qihong.service.*;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class BackupTask {


    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private IMovieFileService cartoonPageService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IBaiduDeleteFileTaskService baiduDeleteFileTaskService;

    @Autowired
    private BaiDuYunService baiDuYunService;

    @Autowired
    private IConfigService configService;

    @Value("${task.run:true}")
    private Boolean taskRun;

    /**
     * 自动刷新用户信息任务
     */
    @Scheduled(cron = "0 0 1 * * *")
    public void refreshUserInfo() {
        if (!taskRun) {
            return;
        }
        baiDuYunService.refreshUserInfo();
        baiDuYunService.refreshNetdiskInfo();
    }

    /**
     * 备份任务检查
     */
    @Scheduled(cron = "*/5 * * * * *")
    public void checkBackupData() {
        if (!taskRun) {
            return;
        }
        ConfigVo config = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "schedule");

        if (config == null || StringUtils.isEmpty(config.getValue())) {
            return;
        }

        BaiduyunConfigVO baiduyunConfigVO = JsonUtils.parse(config.getValue(), BaiduyunConfigVO.class);
        if (!BaiDuYunService.backupData && baiduyunConfigVO.isNeedRunning()) {
            try {
                BaiDuYunService.backupData = true;
                //上传任务
                this.upload();
                //删除任务
                this.delete();
                //上传略缩图任务
                this.uploadPreview();
                //上传预览视频任务
                this.uploadPreviewVideo();
            } catch (Exception e) {
                log.error("error is ", e);
            } finally {
                BaiDuYunService.backupData = false;
            }
        }


    }

    /**
     * 自动删除任务
     */
    public void delete() {
        List<ResourceBackup> resourceBackups = resourceBackupService.list(new QueryWrapper<ResourceBackup>()
                .eq("operate_status", 0)
                .eq("operate", 3));
        for (ResourceBackup baiduDeleteFileTask : resourceBackups) {
            if (!BaiDuYunService.backupData) {
                throw new RuntimeException("终止任务");
            }
            baiDuYunService.deleteFile(baiduDeleteFileTask.getUuid(), baiduDeleteFileTask.getFileType());
        }
    }

    /**
     * 自动上传略缩图任务
     */
    public void uploadPreview() {
        _uploadPreview();


    }

    private void _uploadPreview() {
        if (!BaiDuYunService.backupData) {
            return;
        }

        List<Library> libraryList = libraryService
                .list(new QueryWrapper<Library>()
                        .eq("need_upload_bd", 1));
        for (Library library : libraryList) {
            List<String> filePathList = library.getFilePathList();
            boolean isNotExist = false;
            for (String filePath : filePathList) {
                if (!new File(filePath).exists()) {
                    isNotExist = true;
                    break;
                }
            }
            if (isNotExist) {
                continue;
            }

            switch (library.getTypeEnum()) {
                case MOVIE, TV -> {
                    List<MovieFile> movieFileList = movieFileService.list(new QueryWrapper<MovieFile>()
                            .eq("library_id", library.getId())
                            .in("type", MovieFileTypeEnum.VIDEO.getType(), MovieFileTypeEnum.VIDEO_OTHER.getType(), MovieFileTypeEnum.VIDEO_INTERVIEW.getType())
                            .and(v -> v.or(vv -> vv.exists("select id from resource_backup where resource_backup.uuid=movie_file.uuid and file_type=91 and (backup_status!=2 )"))
                                    .or(vv -> vv.notExists("select id from resource_backup where resource_backup.uuid=movie_file.uuid and file_type=91")))
                            .orderByDesc("update_time")
                    );
                    for (MovieFile movieFile : movieFileList) {
                        if (!BaiDuYunService.backupData) {
                            break;
                        }
                        if (StringUtils.isEmpty(movieFile.getFilePath())) {
                            continue;
                        }
                        File file = new File(movieFile.getFilePath());
                        if (!file.exists()) {
                            continue;
                        }
                        BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
                        log.info("添加上传预览图片任务：{}", movieFile.getFileName());
                        asyncHandleService.runBaiduUploadSmallFileTask(
                                o -> movieFileService.generateAndUploadPreviewSetZip(movieFile.getId(), defaultProgressHandler),
                                movieFile.getFileName() + "(预览图)",
                                defaultProgressHandler);

                    }
                }

            }

        }
    }

    public void uploadPreviewVideo() {
        if (!BaiDuYunService.backupData) {
            return;
        }

        List<Library> libraryList = libraryService
                .list(new QueryWrapper<Library>()
                        .eq("need_upload_bd", 1));
        for (Library library : libraryList) {
            List<String> filePathList = library.getFilePathList();
            boolean isNotExist = false;
            for (String filePath : filePathList) {
                if (!new File(filePath).exists()) {
                    isNotExist = true;
                    break;
                }
            }
            if (isNotExist) {
                continue;
            }

            switch (library.getTypeEnum()) {
                case MOVIE, TV -> {
                    List<MovieFile> movieFileList = movieFileService.list(new QueryWrapper<MovieFile>()
                            .eq("library_id", library.getId())
                            .isNotNull("bd_fs_id")
                            .in("type", MovieFileTypeEnum.VIDEO.getType(), MovieFileTypeEnum.VIDEO_OTHER.getType(), MovieFileTypeEnum.VIDEO_INTERVIEW.getType())
                            .and(v -> v.or(vv -> vv.exists("select id from resource_backup where resource_backup.uuid=movie_file.uuid and file_type=90 and (backup_status!=2 )"))
                                    .or(vv -> vv.notExists("select id from resource_backup where resource_backup.uuid=movie_file.uuid and file_type=90")))
                            .orderByDesc("update_time")
                    );
                    Collections.shuffle(movieFileList);
                    int count = 0;
                    for (MovieFile movieFile : movieFileList) {
                        if (!BaiDuYunService.backupData) {
                            break;
                        }
                        if (StringUtils.isEmpty(movieFile.getFilePath())) {
                            continue;
                        }
                        File file = new File(movieFile.getFilePath());
                        if (!file.exists()) {
                            continue;
                        }
                        BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
                        log.info("添加上传预览视频任务：{}", movieFile.getFileName());
                        asyncHandleService.runBaiduUploadSmallFileTask(
                                o -> movieFileService.generateAndUploadPreviewVideoSetZip(movieFile.getId(), defaultProgressHandler),
                                movieFile.getFileName() + "(预览视频)",
                                defaultProgressHandler);

                        if (count++ > 10) {
                            break;
                        }
                    }
                }

            }

        }


    }

    public void upload() {
        if (!BaiDuYunService.backupData) {
            return;
        }

        List<Library> libraryList = libraryService.list(new QueryWrapper<Library>().eq("need_upload_bd", 1));


        for (Library library : libraryList) {
            List<String> filePathList = library.getFilePathList();
            boolean isNotExist = false;
            for (String filePath : filePathList) {
                if (!new File(filePath).exists()) {
                    isNotExist = true;
                    break;
                }
            }
            if (isNotExist) {
                continue;
            }

            switch (library.getTypeEnum()) {
                case MOVIE, TV -> {
                    List<MovieFile> movieFileList = movieFileService.list(new QueryWrapper<MovieFile>()
                            .eq("library_id", library.getId())
                            .and(v -> v.or(vv -> vv.exists("select id from resource_backup where resource_backup.uuid=movie_file.uuid and file_type=1 and (backup_status!=2 or(operate_status =1 or operate_status =0))"))
                                    .or(vv -> vv.notExists("select id from resource_backup where resource_backup.uuid=movie_file.uuid and file_type=1")))
                            .orderByDesc("update_time")
                    );


                    for (MovieFile movieFile : movieFileList) {
                        if (!BaiDuYunService.backupData) {
                            break;
                        }
                        if (StringUtils.isEmpty(movieFile.getFilePath())) {
                            continue;
                        }
                        File file = new File(movieFile.getFilePath());
                        if (!file.exists()) {
                            continue;
                        }
                        BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
                        log.info("添加上传任务：{}", movieFile.getFileName());
                        asyncHandleService.runBaiduUploadBigTask(
                                o -> movieFileService.uploadBd(movieFile.getId(), defaultProgressHandler),
                                movieFile.getFileName(),
                                defaultProgressHandler);
                    }
                }
                case CARTOON -> {
                    //上传pdf漫画
                    List<Cartoon> pdfCartoonList = cartoonService.list(new QueryWrapper<Cartoon>()
                            .eq("library_id", library.getId())

                            .ne("type", CartoonTypeEnum.MAIN.getType())
                            .eq("file_type", CartoonFileTypeEnum.PDF.type)
                            .and(v -> v.or(vv -> vv.exists("select id from resource_backup where resource_backup.uuid=cartoon.id and file_type=2 and (backup_status!=2 or(operate_status =1 or operate_status =0))"))
                                    .or(vv -> vv.notExists("select id from resource_backup where resource_backup.uuid=cartoon.id and file_type=2")))
                            .orderByAsc("create_time")
                    );
                    for (Cartoon cartoon : pdfCartoonList) {
                        if (!BaiDuYunService.backupData) {
                            break;
                        }
                        if (StringUtils.isEmpty(cartoon.getFilePath())) {
                            continue;
                        }
                        File file = new File(cartoon.getFilePath());
                        if (!file.exists()) {
                            continue;
                        }
                        BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
                        log.info("添加上传任务：{}", cartoon.getFilePath());
                        asyncHandleService.runBaiduUploadBigTask(
                                o -> cartoonService.uploadBd(cartoon.getId(), defaultProgressHandler),
                                cartoon.getTitle(),
                                defaultProgressHandler);
                    }
                    //上传图片漫画
                    List<MovieFile> cartoonPageList = cartoonPageService.list(new QueryWrapper<MovieFile>()
                            .eq("library_id", library.getId())
                            .and(v -> v

                                    .or(vv -> vv.exists("select id from resource_backup where resource_backup.uuid=movie_file.uuid and file_type=2 and (backup_status!=2 or(operate_status =1 or operate_status =0))"))
                                    .or(vv -> vv.notExists("select id from resource_backup where resource_backup.uuid=movie_file.uuid and file_type=3")))
                            .orderByAsc("create_time")
                    );

                    for (MovieFile cartoonPage : cartoonPageList) {
                        if (!BaiDuYunService.backupData) {
                            break;
                        }
                        if (StringUtils.isEmpty(cartoonPage.getFilePath())) {
                            continue;
                        }
                        File file = new File(cartoonPage.getFilePath());
                        if (!file.exists()) {
                            continue;
                        }

                        BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
                        log.info("添加上传任务：{}", cartoonPage.getFilePath());
                        asyncHandleService.runBaiduUploadSmallFileTask(
                                o -> cartoonPageService.uploadBd(cartoonPage.getId(), defaultProgressHandler),
                                cartoonPage.getFileName(),
                                defaultProgressHandler);

                    }


                }

            }

        }


    }


}
