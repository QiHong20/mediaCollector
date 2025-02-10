package com.qihong.service;

import com.qihong.common.task.executor.BaiduBigFileUploadTaskManager;
import com.qihong.common.task.executor.BaiduFileDownloadTaskManager;
import com.qihong.common.task.executor.BaiduSmallFileUploadTaskManager;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.exception.ServiceException;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.ResourceBackup;
import com.qihong.model.enums.BackupStatusEnum;
import com.qihong.model.vo.BaiduNetdiskInfoVO;
import com.qihong.model.vo.BaiduUserInfoVO;
import com.qihong.model.vo.BaseBackupTaskInfoVO;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.baiduyun.*;
import com.qihong.utils.*;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.apache.commons.collections4.CollectionUtils.isEmpty;

@Service
@Slf4j
public class BaiDuYunService extends FileBackupService<BaiDuYunService.BaiDuYunUploadTaskInfo> {

    @Data
    public static class BaiDuYunUploadTaskInfo extends BaseBackupTaskInfoVO {

        //预上传
        private List<FilePreUploadVO> preUpload = new ArrayList<>();
    }


    private String baiduyunAppKey;

    private String baiduyunAppSecret;

    private String baiduyunAppId;

    @Autowired
    private BaiDuYunService baiDuYunService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private IConfigService configService;


    public static Boolean backupData = false;

    @Autowired
    private BaiduBigFileUploadTaskManager baiduBigFileUploadTaskManager;

    @Autowired
    private BaiduSmallFileUploadTaskManager baiduSmallFileUploadTaskManager;

    @Autowired
    private BaiduFileDownloadTaskManager baiduFileDownloadTaskManager;


    @Autowired
    private BaiduyunLogService baiduyunLogService;

    @Autowired
    private BigFileCacheService bigFileCacheService;


    @Data
    public static class BaiduyunConfigVO {
        private String appId;
        private String appSecret;
        private String appKey;
        private String encodePwd;
    }

    @PostConstruct
    public void init() {
        String config = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "config", "{}").getValue();
        BaiduyunConfigVO baiduyunConfigVO = JsonUtils.parse(config, BaiduyunConfigVO.class);
        this.baiduyunAppKey = baiduyunConfigVO.getAppKey();
        this.baiduyunAppSecret = baiduyunConfigVO.getAppSecret();
        this.baiduyunAppId = baiduyunConfigVO.getAppId();
    }


    public void addBigFileUploadTask(BaseTask<Void> baseTask) {
        baiduBigFileUploadTaskManager.addTask(baseTask);
    }

    public void addSmallFileUploadTask(BaseTask<Void> baseTask) {
        baiduSmallFileUploadTaskManager.addTask(baseTask);
    }


    public BaiduyunGetAccessTokenVO bindAndGetAccessToken(String code) {
        HttpClientUtil.notNeedProxy();
        return HttpClientUtil.get("https://openapi.baidu.com/oauth/2.0/token?grant_type=authorization_code&code=%s&client_id=%s&client_secret=%s&redirect_uri=%s".formatted(code, baiduyunAppKey, baiduyunAppSecret, getBaiduOAuthPage()), BaiduyunGetAccessTokenVO.class);
    }

    private String getAccessToken() {
        ConfigVo accessToken = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "access_token");
        ValidateUtils.notNull(accessToken, "请先配置百度云");
        return accessToken.getValue();
    }

    private String getRefreshAccess() {
        ConfigVo refreshAccess = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "refresh_token");
        ValidateUtils.notNull(refreshAccess, "请先配置百度云");
        return refreshAccess.getValue();
    }


    public String getOAuthUrl() {
        if (StringUtils.isEmpty(baiduyunAppId)) {
            throw new ServiceException("请先设置百度云API应用id");
        }
        if (StringUtils.isEmpty(baiduyunAppKey)) {
            throw new ServiceException("请先设置百度云API应用key");
        }


        return "http://openapi.baidu.com/oauth/2.0/authorize?response_type=code&client_id=%s&redirect_uri=%s&scope=basic,netdisk&device_id=%s".formatted(baiduyunAppKey, getBaiduOAuthPage(), baiduyunAppId);
    }

    private String getBaiduOAuthPage() {
        return URLEncoder.encode("http://127.0.0.1:8081/#/config/baidu", StandardCharsets.UTF_8);


    }


//
//    public String moveFile(String srcPath, File newPathFile, Cartoon cartoon) {
//        String newPathS = baiDuYunService.moveFile(srcPath, newPathFile);
//
//        try {
//            if (!StringUtils.equals(srcPath, newPathS)) {
//                BaiduyunLog baiduyunLog = new BaiduyunLog();
//                baiduyunLog.setLibraryId(cartoon.getLibraryId());
//                baiduyunLog.setEntityId(cartoon.getId());
//                baiduyunLog.setType(2);
//                baiduyunLog.setOldRemotePath(srcPath);
//                baiduyunLog.setFileSize(cartoon.getFileSize());
//                baiduyunLog.setRemotePath(newPathFile.getAbsolutePath());
//                baiduyunLog.setLocalPath(cartoon.getFilePath());
//                baiduyunLogService.save(baiduyunLog);
//            }
//
//        } catch (Exception e) {
//            log.error("error  is", e);
//        }
//        return newPathS;
//    }

//    public String moveFile(String srcPath, File newPathFile, CartoonPage cartoonPage) {
//        String newPathS = baiDuYunService.moveFile(srcPath, newPathFile);
//
//        try {
//            if (!StringUtils.equals(srcPath, newPathS)) {
//                BaiduyunLog baiduyunLog = new BaiduyunLog();
//                baiduyunLog.setLibraryId(cartoonPage.getLibraryId());
//                baiduyunLog.setEntityId(cartoonPage.getId());
//                baiduyunLog.setType(2);
//                baiduyunLog.setOldRemotePath(srcPath);
//                baiduyunLog.setFileSize(cartoonPage.getFileSize());
//                baiduyunLog.setRemotePath(newPathFile.getAbsolutePath());
//                baiduyunLog.setLocalPath(cartoonPage.getFilePath());
//                baiduyunLogService.save(baiduyunLog);
//            }
//
//        } catch (Exception e) {
//            log.error("error  is", e);
//        }
//        return newPathS;
//    }

//    public String moveFile(String srcPath, File newPathFile, MovieFile movieFile) {
//        //TODO
//        String newPathS = baiDuYunService.moveFile(srcPath, newPathFile);
//
//        try {
//            if (!StringUtils.equals(srcPath, newPathS)) {
//                BaiduyunLog baiduyunLog = new BaiduyunLog();
//                baiduyunLog.setLibraryId(movieFile.getLibraryId());
//                baiduyunLog.setEntityId(movieFile.getId());
//                baiduyunLog.setType(2);
//                baiduyunLog.setOldRemotePath(srcPath);
//                baiduyunLog.setFileSize(movieFile.getFileSize());
//                b aiduyunLog.setRemotePath(newPathFile.getAbsolutePath());
//                baiduyunLog.setLocalPath(movieFile.getFilePath());
//                baiduyunLogService.save(baiduyunLog);
//            }
//
//        } catch (Exception e) {
//            log.error("error  is", e);
//        }
//        return newPathS;
//    }

    @Retryable(retryFor = BaiduTokenExpiredException.class)
    @Override
    public void moveFile(String uuid, Integer fileType, File newPathFile) {
        moveFile(uuid, fileType, getBackupFilePath(newPathFile));
    }

    @Retryable(retryFor = BaiduTokenExpiredException.class)
    @Override
    public void moveFile(String uuid, Integer fileType, String newPath) {
        ResourceBackup backupTask = this.getBackupTask(uuid, fileType);
        if (!Objects.equals(backupTask.getUploadStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType())) {
            throw new RuntimeException("待备份成功");
        }

        if (Objects.equals(backupTask.getMoveStatus(), BackupStatusEnum.BACKUP_FAILED.getType())
                || Objects.equals(backupTask.getMoveStatus(), BackupStatusEnum.NO.getType())
                || Objects.equals(backupTask.getMoveStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType())) {
            return;
        }

        if (!Objects.equals(backupTask.getMoveStatus(), BackupStatusEnum.BACKUPING.getType())) {
            throw new RuntimeException("未知的情况");
        }

        MoveFileOperateRequestVO moveFileRequestVO = new MoveFileOperateRequestVO();
        if (StringUtils.equalsIgnoreCase(backupTask.getBackupFilePath(), newPath)) {
            log.error("无需移动:{}", newPath);
        }
        BaiDuYunUploadTaskInfo backupTaskInfo = this.getBackupTaskInfo(backupTask);
        List<FilePreUploadVO> preUpload = backupTaskInfo.getPreUpload();

        //没有分块上传
        if (CollectionUtils.size(preUpload) == 1 || CollectionUtils.size(preUpload) == 0) {
            moveFileRequestVO.setFilelist(JsonUtils.toJson(Stream.of(new MoveFileOperateRequestVO.MoveFileVO(backupTask.getBackupFilePath(), newPath)).toList()));
            HttpClientUtil.notNeedProxy();
            String formatted = "http://pan.baidu.com/rest/2.0/xpan/file?method=filemanager&access_token=%s&opera=move".formatted(getAccessToken());
            FileOperateResponseVO fileOperateResponseVO = HttpClientUtil.postForm(formatted, moveFileRequestVO, null, FileOperateResponseVO.class);

            log.info("{}", JsonUtils.toJson(fileOperateResponseVO));
            log.info("移动文件成功，源地址：{}，新地址：{}", backupTask.getBackupFilePath(), newPath);
            fileOperateResponseVO.setNewPath(newPath);


//            try {
//                if (Objects.equals(fileOperateResponseVO.getInfo().get(0).getErrno(), -9)) {
//                    //文件不存在
//                    backupTask.setMoveStatus(BackupStatusEnum.BACKUP_FAILED.getType());
//                    updateBackupTask(backupTask);
//                    return;
//                }
//
//            } catch (Exception e) {
//                log.error("error is ", e);
//            }
            if (fileOperateResponseVO.isSuccess()) {
                backupTask.setMoveStatus(BackupStatusEnum.BACKUP_SUCCESS.getType());
                backupTask.setBackupFilePath(newPath);
                updateBackupTask(backupTask);
            } else {
                backupTask.setMoveStatus(BackupStatusEnum.BACKUP_FAILED.getType());
                updateBackupTask(backupTask);
                log.error("移动失败:{}", JsonUtils.toJson(fileOperateResponseVO));
                return;
            }
        } else {

            for (FilePreUploadVO filePreUploadVO : preUpload) {
                String tempNewPath = newPath + ("__part__" + filePreUploadVO.getIndex());
                moveFileRequestVO.setFilelist(JsonUtils.toJson(Stream.of(new MoveFileOperateRequestVO.MoveFileVO(filePreUploadVO.getPath(), tempNewPath)).toList()));
                HttpClientUtil.notNeedProxy();
                String formatted = "http://pan.baidu.com/rest/2.0/xpan/file?method=filemanager&access_token=%s&opera=move".formatted(getAccessToken());
                FileOperateResponseVO fileOperateResponseVO = HttpClientUtil.postForm(formatted, moveFileRequestVO, null, FileOperateResponseVO.class);

                log.info("{}", JsonUtils.toJson(fileOperateResponseVO));
                log.info("移动文件成功，源地址：{}，新地址：{}", backupTask.getBackupFilePath(), tempNewPath);
                fileOperateResponseVO.setNewPath(tempNewPath);
                filePreUploadVO.setPath(tempNewPath);
//                try {
//                    if (Objects.equals(fileOperateResponseVO.getInfo().get(0).getErrno(), -9)) {
//                        backupTask.setMoveStatus(BackupStatusEnum.BACKUP_FAILED.getType());
//                        updateBackupTask(backupTask);
//                        return;
//                    }
//                } catch (Exception e) {
//                    log.error("error is ", e);
//                }
                if (fileOperateResponseVO.isSuccess()) {
                    backupTask.setMoveStatus(BackupStatusEnum.BACKUP_SUCCESS.getType());
                    backupTask.setBackupFilePath(newPath);
                    updateBackupTask(backupTask);
                } else {
                    backupTask.setMoveStatus(BackupStatusEnum.BACKUP_FAILED.getType());
                    updateBackupTask(backupTask);
                    log.error("移动失败:{}", JsonUtils.toJson(fileOperateResponseVO));
                    return;
                }
            }

        }
    }


    /**
     * 查询文件信息
     * https://pan.baidu.com/union/doc/Fksg0sbcm
     *
     * @param fsId 百度云文件唯一id
     */
    public FileInfoResponseVO getFileInfo(Long fsId) {
        String url = "http://pan.baidu.com/rest/2.0/xpan/multimedia?method=filemetas&access_token=%s&fsids=%s&thumb=0&dlink=1&extra=1".formatted(getAccessToken(), "[" + fsId + "]");
        HttpClientUtil.notNeedProxy();
        try {
            FileInfoResponseVO fileInfoResponseVO = HttpClientUtil.get(url, FileInfoResponseVO.class);
            log.info("fsId:{}:{}", fsId, JsonUtils.toJson(fileInfoResponseVO));
            return fileInfoResponseVO;
        } catch (Exception e) {
            log.error("获取文件info失败 ,url is {}", url, e);
            throw e;
        }
    }

    /**
     * 获取数据解码器
     */
    private DataDecrypt getDataDecrypt(ResourceBackup backupTask) {
        if (StringUtils.isNotEmpty(backupTask.getDataPwd())) {
            return new DataDecrypt() {
                @Override
                public byte[] decrypt(byte[] data) {
                    return EncryptionUtils.decrypt(data, backupTask.getDataPwd());
                }

                @Override
                public Cipher newDecryptCipher() {
                    return EncryptionUtils.decryptCipher(backupTask.getDataPwd());
                }
            };
        }
        return data -> data;


    }

    /**
     * 获取文件
     */
    @Override
    public File getFile(String uuid, Integer fileType) {
        ResourceBackup backupTask = this.getBackupTask(uuid, fileType);
        DataDecrypt dataDecrypt = getDataDecrypt(backupTask);
        if (!Objects.equals(backupTask.getUploadStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType())) {
            throw new RuntimeException("未备份");
        }
        BaiDuYunUploadTaskInfo backupTaskInfo = this.getBackupTaskInfo(backupTask);
        List<FilePreUploadVO> preUpload = backupTaskInfo.getPreUpload();
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "pan.baidu.com");
        BaiduUserInfoVO userInfo = getUserInfo();
        Map<Long, FileInfoResponseVO> map = new HashMap<>();


        try {
            //老版
            if (CollectionUtils.isEmpty(preUpload)) {
                return getFile(Long.parseLong(backupTask.getBackupFileId()), dataDecrypt, map, header, userInfo);
            } else {
                List<File> files = new ArrayList<>();
                for (FilePreUploadVO filePreUploadVO : preUpload) {
                    File file = getFile(filePreUploadVO.getFsId(), dataDecrypt, map, header, userInfo);
                    files.add(file);
                }

                File tempFile = File.createTempFile(UuidUtils.getStringUuid(), ".temp");

                try (FileOutputStream fileOutputStream = new FileOutputStream(tempFile)) {
                    for (File file : files) {
                        try (FileInputStream fileInputStream = new FileInputStream(file)) {

                            IOUtils.copy(fileInputStream, fileOutputStream);
//                            byte[] buffer = new byte[8192]; // 8KB缓冲区
//
//
//                            int bytesRead = fileInputStream.read(buffer, 0, (int) Math.min(buffer.length, ));
//                            if (bytesRead == -1) {
//                                break; // 文件已读完
//                            }
//                            fileOutputStream.write(buffer, 0, bytesRead);
                        }

                    }
                }


                return tempFile;


            }


        } catch (Exception e) {
            log.error("error is", e);
            throw new RuntimeException(e);
        }


    }

    private File getFile(Long fsId, DataDecrypt dataDecrypt, Map<Long, FileInfoResponseVO> map, Map<String, String> header, BaiduUserInfoVO userInfo) {
        String fileName = "bdpart-%s".formatted(fsId);
        return bigFileCacheService.getFileWithTempFile(fileName, key -> {
            BaseTask<File> task = new BaseTask<>() {

                @Override
                public File task() throws InterruptedException {
                    FileInfoResponseVO fileInfo = map.computeIfAbsent(fsId, v -> baiDuYunService.getFileInfo(fsId));
                    BDFileVO bdFileVO = fileInfo.getList().get(0);
                    String url = bdFileVO.getDlink() + "&access_token=" + getAccessToken();
                    HttpClientUtil.notNeedProxy();
                    File tempFile = FileUtils.createTempFile(UuidUtils.getStringUuid(), "");
                    Response response = HttpClientUtil.getResponse(url, header);

                    String contentLength = response.header("Content-Length");
                    Long total = null;
                    if (StringUtils.isNotEmpty(contentLength)) {
                        total = Long.parseLong(contentLength);
                    }
                    try (InputStream is = response.body().byteStream(); OutputStream os = new FileOutputStream(tempFile)) {
                        getBytes(userInfo.getPartSize(), dataDecrypt, total, this, is, os);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    return tempFile;
                }

                @Override
                public String getTaskName() {
                    return "下载文件:" + fileName;
                }
            };
            task.addProgressListener(taskService.getDefaultProgressListener(task));

            this.baiduFileDownloadTaskManager.addTask(task);
            return task.waitForResult();
        });
    }

    /**
     * 将输入流按照partSize并解密写入os中，不足时等待下一次read直到满足partSize，最后一个为满足partSize的直接解密
     *
     * @param partSize    块大小
     * @param dataDecrypt 数据加解密器
     * @param is          输入流
     * @param os          输出流
     * @param total       总大小
     * @param task        任务
     */
    private void getBytes(int partSize, DataDecrypt dataDecrypt, Long total, BaseTask<?> task, InputStream is, OutputStream os) throws IOException, IllegalBlockSizeException, BadPaddingException {
        getBytes(partSize, dataDecrypt, total, task, is, os, null);
    }

    /**
     * 将输入流按照partSize并解密写入os中，不足时等待下一次read直到满足partSize，最后一个为满足partSize的直接解密
     *
     * @param partSize    块大小
     * @param dataDecrypt 数据加解密器
     * @param is          输入流
     * @param os          输出流
     * @param total       总大小
     * @param task        任务
     * @param handler     每次写入数据时会调用
     */
    private void getBytes(int partSize, DataDecrypt dataDecrypt, Long total, BaseTask<?> task, InputStream is, OutputStream os, DataHandler handler) throws IOException, IllegalBlockSizeException, BadPaddingException {
        byte[] data = new byte[8192];
        if (handler == null) {
            handler = new DataHandler();
        }
        int bytesRead;
        long sum = 0;
        Cipher cipher = dataDecrypt.newDecryptCipher();
        ByteArrayOutputStream tempOs = new ByteArrayOutputStream();
        long localIndex = 0;
        while ((bytesRead = is.read(data)) != -1) {
            sum += bytesRead;
            byte[] currData = Arrays.copyOf(data, bytesRead);
            tempOs.write(currData);

            if (tempOs.size() >= partSize) {
                byte[] byteArray = tempOs.toByteArray();

                int newLength = (int) (partSize - localIndex);
                byte[] partRestData = Arrays.copyOf(currData, newLength);
                byte[] dataFinal = cipher != null ? cipher.doFinal(partRestData) : partRestData;
                os.write(dataFinal);
                handler.handle(dataFinal);

                int remainingLength = byteArray.length - partSize;
                if (remainingLength > 0) {
                    tempOs.reset();
                    tempOs.write(byteArray, partSize, remainingLength);
                } else {
                    tempOs.reset();
                }
                localIndex = 0;
            } else {
                byte[] byteArray = cipher != null ? cipher.update(currData) : currData;
                localIndex = localIndex + bytesRead;
                os.write(byteArray);
                handler.handle(byteArray);
            }


            if (total != null) {
                task.setProgress(((double) sum / total), null);
            }
        }
        if (cipher != null) {
            cipher.doFinal();
        }

    }

    /**
     * 获取文件所有字节
     */
    @Override
    public byte[] getFileBytes(String uuid, Integer fileType) {
        ResourceBackup backupTask = this.getBackupTask(uuid, fileType);
        DataDecrypt dataDecrypt = this.getDataDecrypt(backupTask);
        if (!Objects.equals(backupTask.getUploadStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType())) {
            throw new RuntimeException("未备份");
        }
        BaiDuYunUploadTaskInfo backupTaskInfo = this.getBackupTaskInfo(backupTask);
        List<FilePreUploadVO> preUpload = backupTaskInfo.getPreUpload();
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "pan.baidu.com");
//        BaiduUserInfoVO userInfo = getUserInfo();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Map<Long, FileInfoResponseVO> map = new HashMap<>();
        BaiduUserInfoVO userInfo = getUserInfo();

        try {
            //老版
            if (CollectionUtils.isEmpty(preUpload)) {
                this.getBytesByFsId(dataDecrypt, Long.parseLong(backupTask.getBackupFileId()), map, header, userInfo, byteArrayOutputStream);
            }

            for (FilePreUploadVO filePreUploadVO : preUpload) {
                Long fsId = filePreUploadVO.getFsId();
                this.getBytesByFsId(dataDecrypt, fsId, map, header, userInfo, byteArrayOutputStream);
            }


        } catch (Exception e) {
            log.error("error is", e);
        }

        byte[] bytes = byteArrayOutputStream.toByteArray();
//        long endSkip = partSize - (end % partSize);
//        int total = (int) (bytes.length - startSkip - endSkip);
        int total = bytes.length;
        log.info("获取数据长度:{},总共：{}，共{}", bytes.length, bytes.length, total);

        byte[] destByte = new byte[total];

        System.arraycopy(bytes, 0, destByte, 0, total);


        return destByte;

    }

    private void getBytesByFsId(DataDecrypt dataDecrypt, Long fsId, Map<Long, FileInfoResponseVO> map, Map<String, String> header, BaiduUserInfoVO userInfo, ByteArrayOutputStream byteArrayOutputStream) throws IOException {
        String cacheId = "bdpart-%s".formatted(fsId);
        byte[] bytes = bigFileCacheService.getBytes(cacheId, key -> {


            BaseTask<byte[]> task = new BaseTask<>() {

                @Override
                public byte[] task() {
                    FileInfoResponseVO fileInfo = map.computeIfAbsent(fsId, v -> baiDuYunService.getFileInfo(fsId));
                    BDFileVO bdFileVO = fileInfo.getList().get(0);
                    String url = bdFileVO.getDlink() + "&access_token=" + getAccessToken();
                    HttpClientUtil.notNeedProxy();

                    Response response = HttpClientUtil.getResponse(url, header);

                    String contentLength = response.header("Content-Length");
                    Long total = null;
                    if (StringUtils.isNotEmpty(contentLength)) {
                        total = Long.parseLong(contentLength);
                    }

                    if (response.body() == null) {
                        throw new RuntimeException("响应为空");
                    }
                    try (InputStream is = response.body().byteStream();
                         ByteArrayOutputStream os = new ByteArrayOutputStream();

                    ) {
                        getBytes(userInfo.getPartSize(), dataDecrypt, total, this, is, os);
                        return os.toByteArray();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

                }


                @Override
                public String getTaskName() {
                    return "下载文件:" + cacheId;
                }
            };
            task.addProgressListener(taskService.getDefaultProgressListener(task));

            this.baiduFileDownloadTaskManager.addTask(task);
            return task.waitForResult();


        });
        byteArrayOutputStream.write(bytes);
    }


    @Override
    public InputStream getFileInputStream(ResourceBackup backupTask) {
        DataDecrypt dataDecrypt = this.getDataDecrypt(backupTask);
        return new BaiduyunFileInputStream(backupTask, dataDecrypt);
    }

    @Override
    public InputStream getFileInputStream(String uuid, Integer fileType) {
        ResourceBackup backupTask = this.getBackupTask(uuid, fileType);

        return getFileInputStream(backupTask);
    }

    @Override
    public byte[] getFileBytes(ResourceBackup backupTask, long start, long end) {
        DataDecrypt dataDecrypt = this.getDataDecrypt(backupTask);
        if (!Objects.equals(backupTask.getUploadStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType())) {
            throw new RuntimeException("未备份");
        }
        BaiDuYunUploadTaskInfo backupTaskInfo = this.getBackupTaskInfo(backupTask);
        List<FilePreUploadVO> preUpload = backupTaskInfo.getPreUpload();

        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "pan.baidu.com");
        BaiduUserInfoVO userInfo = getUserInfo();
        //每块大小
        int partSize = userInfo.getPartSize();
        int startPartIndex = this.getPartIndex(start, partSize);
        int endPartIndex = this.getPartIndex(end, partSize);
        int index = startPartIndex;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Map<Long, FileInfoResponseVO> map = new HashMap<>();

        while (true) {
            if (index > endPartIndex) {
                break;
            }
            PartAndFsId result;
            if (CollectionUtils.isEmpty(preUpload)) {
                result = new PartAndFsId(0, Long.parseLong(backupTask.getBackupFileId()));
            } else {
                result = this.getPartAndFsId(index, userInfo, preUpload);
            }

            long fsId = result.fsId;
            long startByteIndex = (long) index * partSize;
            try {
                String fileName = "bdpart-%s-%s".formatted(fsId, index);
                byte[] bytes = bigFileCacheService.getBytes(fileName, key -> {

                    BaseTask<byte[]> task = new BaseTask<>() {

                        @Override
                        public byte[] task() {
                            FileInfoResponseVO fileInfo = map.computeIfAbsent(fsId, v -> baiDuYunService.getFileInfo(fsId));
                            BDFileVO bdFileVO = fileInfo.getList().get(0);
                            String url = bdFileVO.getDlink() + "&access_token=" + getAccessToken();
                            HttpClientUtil.notNeedProxy();
                            long endByteIndex = (Math.min(fileInfo.getList().get(0).getSize(), startByteIndex + partSize - 1));
                            header.put("Range", "bytes=" + startByteIndex + "-" + endByteIndex);
                            long total = endByteIndex - startByteIndex + 1;
                            try (InputStream is = HttpClientUtil.getInputStream(url, header); ByteArrayOutputStream os = new ByteArrayOutputStream()) {
                                getBytes(userInfo.getPartSize(), dataDecrypt, total, this, is, os);
                                return os.toByteArray();
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }

//                    return dataDecrypt.decrypt(HttpClientUtil.getBytes(url, header));
                        }

                        @Override
                        public String getTaskName() {
                            return "下载文件:" + fileName;
                        }
                    };
                    task.addProgressListener(taskService.getDefaultProgressListener(task));

                    this.baiduFileDownloadTaskManager.addTask(task);
                    return task.waitForResult();

                });

                byteArrayOutputStream.write(bytes);

            } catch (Exception e) {
                FileInfoResponseVO fileInfo = map.computeIfAbsent(fsId, v -> baiDuYunService.getFileInfo(fsId));
                long endByteIndex = (Math.min(fileInfo.getList().get(0).getSize(), startByteIndex + partSize - 1));

                log.error("start byte index is {},end byte index is {},error is", startByteIndex, endByteIndex, e);
            }
            index++;
        }

        byte[] bytes = byteArrayOutputStream.toByteArray();
        int startSkip = (int) (start % partSize);
//        long endSkip = partSize - (end % partSize);
//        int total = (int) (bytes.length - startSkip - endSkip);
        int total = end <= 0 ? bytes.length : (int) (end - start + 1);
        log.info("获取数据长度:{},起始块：{},结束块:{},总共：{}，起始忽略{}，共{}", bytes.length, startPartIndex, endPartIndex, bytes.length, startSkip, total);

        byte[] destByte = new byte[total];

        System.arraycopy(bytes, startSkip, destByte, 0, total);

        return destByte;
    }

    /**
     * 获取文件部分字节
     *
     * @param start 开始位
     * @param end   结束位
     */
    @Override
    public byte[] getFileBytes(String uuid, Integer fileType, long start, long end) {
        ResourceBackup backupTask = this.getBackupTask(uuid, fileType);

        return getFileBytes(backupTask, start, end);
    }


    /**
     * 获取文件并写入，获取多少写入多少
     */
    @Override
    public void getFileInputStreamWriteOutputStream(String uuid, Integer fileType, long start, long end, OutputStream os) {
        try {
            ResourceBackup backupTask = this.getBackupTask(uuid, fileType);
            DataDecrypt dataDecrypt = this.getDataDecrypt(backupTask);
            if (!Objects.equals(backupTask.getUploadStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType())) {
                os.close();
                return;
            }
            BaiDuYunUploadTaskInfo backupTaskInfo = this.getBackupTaskInfo(backupTask);
            List<FilePreUploadVO> preUpload = backupTaskInfo.getPreUpload();

            Map<String, String> header = new HashMap<>();
            header.put("User-Agent", "pan.baidu.com");
            BaiduUserInfoVO userInfo = getUserInfo();
            //每块大小
            int partSize = userInfo.getPartSize();
            //起始分片
            int startPartIndex = this.getPartIndex(start, partSize);

            //结束分片
            int endPartIndex = this.getPartIndex(end, partSize);
            //当前的分片
            int index = startPartIndex;
            Map<Long, FileInfoResponseVO> map = new HashMap<>();
            //跳过多少字节
            int startSkip = (int) (start % partSize);
            long totalBytes = end - start + 1;
            log.info("获取数据,start:{}, end :{},起始块：{},结束块:{},起始忽略{},共{}个字节", start, end, startPartIndex, endPartIndex, startSkip, totalBytes);
            boolean isFirst = true;
            while (true) {
                if (index > endPartIndex) {
                    break;
                }
                //当前分块的index（20GB分割
                PartAndFsId result;
                if (CollectionUtils.isEmpty(preUpload)) {
                    result = new PartAndFsId(0, Long.parseLong(backupTask.getBackupFileId()));
                } else {
                    result = this.getPartAndFsId(index, userInfo, preUpload);
                }


                //TODO 判断os是否可用。不可用则直接退出
                long startByteIndex = (index - (result.currPartIndex() * userInfo.getMaxPartAmount())) * partSize;
                String fileName = "bdpart-%s-%s".formatted(result.fsId(), index);
                //只有第一次需要跳过
                int skipDataLength = isFirst ? startSkip : 0;
                int dataLength = this.getDataLength(index, endPartIndex, partSize, totalBytes, skipDataLength);
//                DataHandler dataHandle = new DataHandler(os, skipDataLength, dataLength);
//                DataHandler dataHandle = new DataHandler(skipDataLength, dataLength);
                log.info("传输数据，第{}个块，跳过{}个字节，该块共传输{}个字节", index, skipDataLength, dataLength);
                File file = bigFileCacheService.getFileWithOutStream(fileName, fileOutput -> {


                    BaseTask<Void> task = new BaseTask<>() {

                        @Override
                        public Void task() {
                            try {
                                FileInfoResponseVO fileInfo = map.computeIfAbsent(result.fsId(), v -> baiDuYunService.getFileInfo(result.fsId()));
                                BDFileVO bdFileVO = fileInfo.getList().get(0);
                                String url = bdFileVO.getDlink() + "&access_token=" + getAccessToken();
                                HttpClientUtil.notNeedProxy();
                                long endByteIndex = Math.min(fileInfo.getList().get(0).getSize(), startByteIndex + partSize - 1);
                                header.put("Range", "bytes=" + startByteIndex + "-" + endByteIndex);

                                try (InputStream is = HttpClientUtil.getInputStream(url, header)) {
                                    long total = endByteIndex - startByteIndex + 1;
                                    getBytes(userInfo.getPartSize(), dataDecrypt, total, this, is, fileOutput, null);
                                } catch (Exception e) {
                                    throw new RuntimeException(e);
                                }


                            } catch (Exception e) {
                                log.error("error is ", e);
                                throw new RuntimeException(e);
                            }
                            return null;
                        }

                        @Override
                        public String getTaskName() {
                            return "下载文件" + fileName;
                        }
                    };
                    task.addProgressListener(taskService.getDefaultProgressListener(task));

                    this.baiduFileDownloadTaskManager.addTask(task);
                    Void unused = task.waitForResult();
                    log.info("数据传输完成");
                    return unused;

                });
                if (file == null) {
                    log.error("file not found:{}", fileName);
                    throw new FileNotFoundException(fileName);
                }

//                if (dataHandle.getBytes()!=null) {
//                    os.write(dataHandle.getBytes());
//                }
//
//                ServletInputStream inputStream = SpringContextUtils.getRequest().getInputStream();
//                log.info("read is {}", inputStream.read());
                try (FileInputStream fileInputStream = new FileInputStream(file)) {


                    log.info("write os:{} ,index:{},endPartIndex:{}", file.length(), index, endPartIndex);
                    StopWatch stopWatch = new StopWatch();
                    stopWatch.start();
                    FileUtils.copy(fileInputStream, os, skipDataLength, dataLength + startSkip - 1);
                    os.flush();
                    stopWatch.stop();
                    log.info("write os end ,index:{},endPartIndex:{},耗时：{}秒 ", index, endPartIndex, stopWatch.getTotalTimeSeconds());

                }


                index++;
                isFirst = false;
            }
        } catch (Exception e) {

            log.error("error is ", e);
            throw new RuntimeException(e);
        }

    }

    private PartAndFsId getPartAndFsId(int index, BaiduUserInfoVO userInfo, List<FilePreUploadVO> preUpload) {
        int currPartIndex = (int) (index / userInfo.getMaxPartAmount());
        FilePreUploadVO filePreUploadVO = preUpload.stream().filter(v -> Objects.equals(v.getIndex(), currPartIndex)).findFirst().get();

        Long fsId = filePreUploadVO.getFsId();
        return new PartAndFsId(currPartIndex, fsId);
    }

    private record PartAndFsId(int currPartIndex, Long fsId) {
    }

    @Override
    protected String getSource() {
        return "baiduyun";
    }


    private DataEncrypt getDataEncrypt(String dataPwd) {
        if (StringUtils.isNotEmpty(dataPwd)) {
            return data -> EncryptionUtils.encrypt(data, dataPwd);
        }
        return data -> data;
    }

    @Retryable(retryFor = BaiduTokenExpiredException.class)
    @Override
    public ResourceBackup upload(File file, String fileUuid, Integer fileType, String dataPwd, BaseTask.ProgressHandler progressHandler) {


        ResourceBackup resourceBackup = this.getBackupTask(fileUuid, fileType, file, dataPwd);
        DataEncrypt dataEncrypt = this.getDataEncrypt(dataPwd);

//        if (Objects.equals(resourceBackup.getUploadStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType())
//                || Objects.equals(resourceBackup.getUploadStatus(), BackupStatusEnum.BACKUP_FAILED.getType())
//                || Objects.equals(resourceBackup.getUploadStatus(), BackupStatusEnum.NO.getType())
//        ) {
//            return resourceBackup;
//        }


        if (!Objects.equals(resourceBackup.getUploadStatus(), BackupStatusEnum.BACKUPING.getType())) {
            return resourceBackup;
        }

        if (file.length() <= 0) {
            resourceBackup.setUploadStatus(BackupStatusEnum.BACKUP_FAILED.getType());
            resourceBackup.setUploadMsg("文件不能为空");
            this.updateBackupTask(resourceBackup);
        }
        try {

            //任务状态
            BaiDuYunUploadTaskInfo backupTaskInfo = this.getBackupTaskInfo(resourceBackup);

            if (CollectionUtils.isEmpty(backupTaskInfo.getPreUpload())) {
                //添加预上传
                List<FilePreUploadVO> preUploadResponseVOS = this.preCreateFile(file, backupTaskInfo, dataEncrypt);
                backupTaskInfo.setPreUpload(preUploadResponseVOS);
                backupTaskInfo.setTaskId(preUploadResponseVOS.stream().map(FilePreUploadVO::getUploadId).collect(Collectors.joining(",")));
                this.updateBackupTask(resourceBackup);
            }


// TODO       if (Objects.equals(preUploadResponseVOS.getReturnType(), 2)) {
//            cartoonPage.setLastUploadPath(preUploadResponseVO.getPath());
//            cartoonPage.setBdFsId(preUploadResponseVO.getInfo().getFsId());
//        } else if (!Objects.equals(preUploadResponseVO.getErrno(), 0)) {
//            log.error("{}上传失败", preUploadResponseVO.getSrcFile().getAbsolutePath());
//            return;
//        }
            //逐个上传
            List<FilePreUploadVO> preUpload = backupTaskInfo.getPreUpload();
            int sum = preUpload.stream().mapToInt(v -> v.getBlockList().size()).sum();

            for (FilePreUploadVO filePreUploadVO : preUpload) {
                this.upload(file, filePreUploadVO, sum, resourceBackup, progressHandler);
                this.updateBackupTask(resourceBackup);
            }
            resourceBackup.setUploadStatus(BackupStatusEnum.BACKUP_SUCCESS.getType());
            backupTaskInfo.setBackupFileId(preUpload.stream().map(FilePreUploadVO::getFsId).map(Object::toString).collect(Collectors.joining(",")));
            this.updateBackupTask(resourceBackup);

        } catch (ServiceException e) {
            log.error("error is ", e);
            resourceBackup.setUploadStatus(BackupStatusEnum.BACKUP_FAILED.getType());
            resourceBackup.setUploadMsg(e.getMessage());
            this.updateBackupTask(resourceBackup);

        }
        return getBackupTask(fileUuid, fileType);
    }

    /**
     * @param filePreUploadVO 预上传响应
     * @param totalPartAmount 总的分片数量
     */
    private void upload(File file, FilePreUploadVO filePreUploadVO, Integer totalPartAmount, ResourceBackup resourceBackup, BaseTask.ProgressHandler progressHandler) {
        if (isEmpty(filePreUploadVO.getBlockList())) {
            throw new RuntimeException("未知情况");
        }
        if (filePreUploadVO.getUploaded()) {
            return;
        }

        BaiduUserInfoVO userInfo = getUserInfo();
        try (RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r")) {
            int partByteSize = userInfo.getPartSize();
            byte[] data = new byte[partByteSize];
            List<Integer> blockList = filePreUploadVO.getBlockList();
            for (Integer index : blockList) {
                if (filePreUploadVO.getUploadedBlockList().contains(index)) {
                    log.info("已上传该分片：{}，跳过", index);
                    if (progressHandler != null) {
                        long nowIndex = index + (userInfo.getMaxPartAmount() * filePreUploadVO.getIndex());
                        progressHandler.progress(nowIndex / (double) totalPartAmount, "上传第%s/%s个块".formatted(nowIndex, totalPartAmount));
                    }
                    continue;
                }
//                    if (!backupData) {
//                        throw new RuntimeException("停止上传");
//                    }
                if (Thread.interrupted()) {
                    if (progressHandler != null) {
                        progressHandler.error("停止上传");
                    }
                    throw new RuntimeException("停止上传");
                }
                if (progressHandler != null) {
                    long nowIndex = index + (userInfo.getMaxPartAmount() * filePreUploadVO.getIndex());
                    progressHandler.progress(nowIndex / (double) totalPartAmount, "上传第%s/%s个块".formatted(nowIndex, totalPartAmount));
                }
                log.info("正在上传第{}个块,共{}块", index, filePreUploadVO.getBlockList().size());


                randomAccessFile.seek((long) partByteSize * (index + (userInfo.getMaxPartAmount() * filePreUploadVO.getIndex())));
                int read = randomAccessFile.read(data);

                if (read <= 0) {
                    continue;
                }
                byte[] readData;
                if (read < partByteSize) {
                    readData = new byte[read];
                    log.info("copy 数据块");
                    System.arraycopy(data, 0, readData, 0, read);
                } else {
                    readData = data;
                }
                log.info("upload {} start:{}", index, JsonUtils.toJson(filePreUploadVO));
                UploadFilePartResponseVO uploadFilePartResponseVO = this.uploadFilePart(filePreUploadVO, readData, index, filePreUploadVO.getDataEncrypt());
                log.info("{}", JsonUtils.toJson(uploadFilePartResponseVO));
                filePreUploadVO.getUploadedBlockList().add(index);
                this.updateBackupTask(resourceBackup);
            }

        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
        filePreUploadVO.setUploaded(true);
        this.updateBackupTask(resourceBackup);
        CreateFileResponseVO createFileResponseVO = this.createFileApi(filePreUploadVO);
        log.info("上传成功:{}", JsonUtils.toJson(createFileResponseVO));
        addUploadLog(filePreUploadVO, createFileResponseVO);

        filePreUploadVO.setFsId(createFileResponseVO.getFsId());

//TODO 更新任务进度        updateBackupTask(fileUuid,);
//        return createFileResponseVO;
    }

    private Integer getPartIndex(long start, Integer partSize) {
        long index = 0;
        int indexPart = 0;
        while (true) {
            if (start >= index && start < (index + partSize)) {
                return indexPart;
            }
            index += partSize;
            indexPart++;
        }
    }

    /**
     * 计算数据长度
     *
     * @param currIndex    当前块
     * @param endPartIndex 结束块
     * @param partSize     块大小
     * @param totalBytes   总字节数量
     * @param skipLength   跳过字节长度
     */
    private int getDataLength(int currIndex, int endPartIndex, int partSize, long totalBytes, int skipLength) {
        int dataLength;
        if (currIndex < endPartIndex) {
            dataLength = partSize;
        } else {
            //最后一块
            dataLength = (int) ((totalBytes + skipLength) % partSize);
        }
        return dataLength - skipLength;

    }

    private List<BDFileVO> getAllFileList(String path) {

        List<BDFileVO> list = new ArrayList<>();
        long index = 0;
        while (true) {

            String url = "http://pan.baidu.com/rest/2.0/xpan/multimedia?method=listall&path=%s&access_token=%s&web=0&recursion=1&start=%s&limit=10000".formatted(URLEncoder.encode(path, StandardCharsets.UTF_8), getAccessToken(), index);
            HttpClientUtil.notNeedProxy();
            GetFileListResponseVO getFileListResponseVO = HttpClientUtil.get(url, GetFileListResponseVO.class);
            index = getFileListResponseVO.getCursor();
            list.addAll(getFileListResponseVO.getList());
            log.info("获取了{}个", getFileListResponseVO.getList().size());
            if (!Objects.equals(getFileListResponseVO.getHas_more(), 1)) {
                break;
            }
        }

        return list;
    }


    private void addUploadLog(PreUploadResponseVO preUploadResponseVO, CreateFileResponseVO fileApi) {
//        try {
//            BaiduyunLog baiduyunLog = new BaiduyunLog();
//            if (preUploadResponseVO.getCartoon() != null) {
//                baiduyunLog.setLocalPath(preUploadResponseVO.getCartoon().getFilePath());
//                baiduyunLog.setLibraryId(preUploadResponseVO.getCartoon().getLibraryId());
//                baiduyunLog.setEntityId(preUploadResponseVO.getCartoon().getId());
//            } else if (preUploadResponseVO.getCartoonPage() != null) {
//                baiduyunLog.setFileSize(preUploadResponseVO.getCartoonPage().getFileSize());
//                baiduyunLog.setLocalPath(preUploadResponseVO.getCartoonPage().getFilePath());
//                baiduyunLog.setLibraryId(preUploadResponseVO.getCartoonPage().getLibraryId());
//                baiduyunLog.setEntityId(preUploadResponseVO.getCartoonPage().getId());
//            } else if (preUploadResponseVO.getMovieFile() != null) {
//                baiduyunLog.setFileSize(preUploadResponseVO.getMovieFile().getFileSize());
//                baiduyunLog.setLocalPath(preUploadResponseVO.getMovieFile().getFilePath());
//                baiduyunLog.setLibraryId(preUploadResponseVO.getMovieFile().getLibraryId());
//                baiduyunLog.setEntityId(preUploadResponseVO.getMovieFile().getId());
//            } else {
//                return;
//            }
//
//            baiduyunLog.setType(1);
//            baiduyunLog.setRemotePath(preUploadResponseVO.getPath());
//            if (StringUtils.isEmpty(baiduyunLog.getRemotePath())) {
//                baiduyunLog.setRemotePath(fileApi.getPath());
//            }
//
//            baiduyunLogService.save(baiduyunLog);
//        } catch (Exception e) {
//            log.error("error is ", e);
//        }
    }


    private CreateFileResponseVO createFileApi(FilePreUploadVO preUploadResponseVO) {
        HttpClientUtil.notNeedProxy();
        String formatted = "https://pan.baidu.com/rest/2.0/xpan/file?method=create&access_token=%s".formatted(getAccessToken());
        CreateFileResponseVO createFileResponseVO = HttpClientUtil.postForm(formatted, preUploadResponseVO.toCreateFileApi(), null, CreateFileResponseVO.class);
        log.info("{}", JsonUtils.toJson(createFileResponseVO));
        ValidateUtils.assertTrue(Objects.equals(createFileResponseVO.getErrno(), 0), "创建失败");
        return createFileResponseVO;

    }

    /**
     * 上传一个文件块
     */
    private UploadFilePartResponseVO uploadFilePart(PreUploadResponseVO preUploadResponseVO, byte[] data, int part, DataEncrypt dataEncrypt) {
        HttpClientUtil.notNeedProxy();
        if (dataEncrypt != null) {
            data = dataEncrypt.encrypt(data);
        }
        RequestBody body = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("file", part + "", RequestBody.create(data, MediaType.parse("application/octet-stream")))
                .build();
        String formatted = "https://d.pcs.baidu.com/rest/2.0/pcs/superfile2?method=upload&access_token=%s&path=%s&type=tmpfile&uploadid=%s&partseq=%s".formatted(getAccessToken(), URLEncoder.encode(preUploadResponseVO.getPath(), StandardCharsets.UTF_8), preUploadResponseVO.getUploadId(), part);
        HttpClientUtil.notNeedProxy();
        return HttpClientUtil.post(formatted, body, null, UploadFilePartResponseVO.class);


    }

    private static String getLinuxStylePath(String path) {
        String dest = path.replaceAll(":\\\\", "/");
        dest = dest.replaceAll("\\\\", "/");
        dest = dest.replaceAll("(\\！|\\～|\\?)", "");
        //去除emoji
        dest = dest.replaceAll("[\\ud800\\udc00-\\udbff\\udfff\\ud800-\\udfff]", "");

        if (!dest.startsWith("/")) {
            return "/" + dest;
        }
        return dest;
    }

    public static void main(String[] args) {
        log.info("胡克需要一个假期后这个鸡巴！\uD83D\uDE31\uD83C\uDF4C\uD83C\uDF51");
        log.info(getLinuxStylePath("胡克需要一个假期后这个鸡巴！\uD83D\uDE31\uD83C\uDF4C\uD83C\uDF51"));

    }


    public BaiduUserInfoVO getUserInfo() {
        ConfigVo userInfo = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "userInfo");
        if (userInfo != null) {
            return JsonUtils.parse(userInfo.getValue(), BaiduUserInfoVO.class);
        } else {
            return refreshUserInfo().toInfo();
        }
    }

    public BaiduNetdiskInfoVO getNetdiskInfo() {
        ConfigVo netdiskInfo = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "netdiskInfo");
        if (netdiskInfo != null) {
            return JsonUtils.parse(netdiskInfo.getValue(), BaiduNetdiskInfoVO.class);
        } else {
            return refreshNetdiskInfo().toInfo();
        }
    }

    @Retryable(retryFor = BaiduTokenExpiredException.class)
    public BdUserInfoResponseVO refreshUserInfo() {
        String url = "https://pan.baidu.com/rest/2.0/xpan/nas?method=uinfo&access_token=%s".formatted(getAccessToken());
        HttpClientUtil.notNeedProxy();
        BdUserInfoResponseVO bdUserInfoResponseVO = HttpClientUtil.get(url, BdUserInfoResponseVO.class);
        ValidateUtils.assertTrue(bdUserInfoResponseVO.isSuccess(), "获取失败");
        configService.setValue(SystemKeyEnum.BAIDUYUN.section, "userInfo", JsonUtils.toJson(bdUserInfoResponseVO.toInfo()));
        return bdUserInfoResponseVO;
    }

    @Retryable(retryFor = BaiduTokenExpiredException.class)
    public BaiduNetdiskInfoResponseVO refreshNetdiskInfo() {
        String url = "https://pan.baidu.com/api/quota?access_token=%s&checkfree=1&checkexpire=1".formatted(getAccessToken());

        HttpClientUtil.notNeedProxy();

        BaiduNetdiskInfoResponseVO baiduNetdiskInfoResponseVO = HttpClientUtil.get(url, BaiduNetdiskInfoResponseVO.class);


        ValidateUtils.assertTrue(baiduNetdiskInfoResponseVO.isSuccess(), "获取失败");

        configService.setValue(SystemKeyEnum.BAIDUYUN.section, "netdiskInfo", JsonUtils.toJson(baiduNetdiskInfoResponseVO));

        return baiduNetdiskInfoResponseVO;

    }


    @Retryable(retryFor = BaiduTokenExpiredException.class)
    private List<FilePreUploadVO> preCreateFile(File file, BaiDuYunUploadTaskInfo uploadTaskInfo, DataEncrypt dataEncrypt) {
        log.info("预上传文件：{}", file.getAbsolutePath());
        String baiduPath = uploadTaskInfo.getBackupFilePath();


        BaiduUserInfoVO userInfo = getUserInfo();
        long fileSize = file.length();
        log.info("用户信息：{},fileSize:{},单块大小:{},最大文件大小:{}", JsonUtils.toJson(userInfo), fileSize, FileUtils.toPrettyFileSize((long) userInfo.getPartSize()), FileUtils.toPrettyFileSize(userInfo.getMaxSize()));

        ValidateUtils.assertTrue(file.length() > 0, "空文件无法上传：" + file.getAbsolutePath());
        //是否分part上传（20GB每part
        boolean isPartUploaded = false;
        if (file.length() > userInfo.getMaxSize()) {
            isPartUploaded = true;
        }


        List<FilePartVO> filePartData = this.getFilePartData(file, dataEncrypt, userInfo.getPartSize());
        long packagePartAmount = (userInfo.getMaxSize() / userInfo.getPartSize());
        List<FilePreUploadVO> resultList = new ArrayList<>();
        for (int i = 0; i <= filePartData.size() / packagePartAmount; i++) {
            PreUploadRequestVO preUploadRequestVO = new PreUploadRequestVO();

            if (isPartUploaded) {
                preUploadRequestVO.setSize(i == filePartData.size() / packagePartAmount ? file.length() % userInfo.getMaxSize() : userInfo.getMaxSize());
                preUploadRequestVO.setPath(baiduPath + ("__part__" + i));
            } else {
                preUploadRequestVO.setSize(file.length());
                preUploadRequestVO.setPath(baiduPath);
            }

            int start = (int) (i * packagePartAmount);
            int end = (int) Math.min(filePartData.size(), (i + 1) * packagePartAmount);
            if (Objects.equals(start, end)) {
                break;
            }
            List<FilePartVO> filePartVOS = filePartData.subList(start, end);

            preUploadRequestVO.setBlockList(JsonUtils.toJson(filePartVOS.stream().map(FilePartVO::getMd5).toList()));
            HttpClientUtil.notNeedProxy();
            PreUploadResponseVO preUploadResponseVO = HttpClientUtil.postForm("http://pan.baidu.com/rest/2.0/xpan/file?method=precreate&access_token=%s".formatted(getAccessToken()),
                    preUploadRequestVO,
                    null,
                    PreUploadResponseVO.class);

            log.info("预上传结果:{}", JsonUtils.toJson(preUploadResponseVO));
            ValidateUtils.assertTrue(preUploadResponseVO.isSuccess(), "预上传失败");
            FilePreUploadVO filePreUploadVO = BeanUtils.copy(preUploadResponseVO, FilePreUploadVO.class);

            log.info("{}", JsonUtils.toJson(filePreUploadVO));
            if (StringUtils.isEmpty(filePreUploadVO.getPath())) {
                filePreUploadVO.setPath(preUploadRequestVO.getPath());
                log.info("修复path {}", JsonUtils.toJson(filePreUploadVO));
            }

            log.info("预上传请求成功，共需上传{}个块", filePreUploadVO.getBlockList().size());
            filePreUploadVO.setPreUploadRequestVO(preUploadRequestVO);
            filePreUploadVO.setDataEncrypt(dataEncrypt);
            filePreUploadVO.setIndex(i);
            filePreUploadVO.setUploaded(false);
            resultList.add(filePreUploadVO);
        }
        return resultList;


//        if (Objects.equals(preUploadResponseVO.getReturnType(), 2)) {
//            this.addUploadLog(preUploadResponseVO);
//        }

    }


    @Override
    protected BaiDuYunUploadTaskInfo getBackupTaskInfo(ResourceBackup resourceBackup) {
        String backupData = resourceBackup.getBackupData();
        if (StringUtils.isEmpty(backupData)) {
            BaiDuYunUploadTaskInfo baiDuYunUploadTaskInfo = new BaiDuYunUploadTaskInfo();
            baiDuYunUploadTaskInfo.setCreateTime(new Date());
            baiDuYunUploadTaskInfo.setUpdateTime(new Date());
            baiDuYunUploadTaskInfo.setBackupFilePath(resourceBackup.getBackupFilePath());
            baiDuYunUploadTaskInfo.setFilePath(resourceBackup.getFilePath());
            baiDuYunUploadTaskInfo.setProgress(0.0D);
            resourceBackup.setBackupData(JsonUtils.toJson(baiDuYunUploadTaskInfo));
            return baiDuYunUploadTaskInfo;

        }
        BaiDuYunUploadTaskInfo parse = JsonUtils.parse(backupData, BaiDuYunUploadTaskInfo.class);
        resourceBackup.setTaskInfo(parse);

        return parse;
    }

    @Override
    public String getBackupFilePath(File file) {
//        return URLEncoder.encode("/apps/nas-tools" + getLinuxStylePath(file.getAbsolutePath()), StandardCharsets.UTF_8);
        return "/apps/nas-tools" + getLinuxStylePath(file.getAbsolutePath());
    }


    @Override
    public void deleteFile(String fileUuid, Integer fileType) {
        ResourceBackup backupTask = this.getBackupTask(fileUuid, fileType);
        if (!Objects.equals(backupTask.getUploadStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType())) {
            return;
        }

        if (!Objects.equals(backupTask.getDeleteStatus(), BackupStatusEnum.BACKUPING.getType())) {
            return;
        }

        baiDuYunService.moveFile(fileUuid, fileType, backupTask.getBackupFilePath().replace("/apps/nas-tools", "/apps/nas-tools/fileRecycle"));
        backupTask.setDeleteStatus(BackupStatusEnum.BACKUP_SUCCESS.getType());
        updateBackupTask(backupTask);
    }


//    public void deleteFile(Long baiduFsId) {
//
//        FileInfoResponseVO fileInfo = baiDuYunService.getFileInfo(baiduFsId);
//
//

    /// /        baiDuYunService.moveFile(baiduSrcPath, baiduSrcPath.replace("/apps/nas-tools", "/apps/nas-tools/recycle"));
//    }
    public List<FilePartVO> getFilePartData(File file, DataEncrypt dataEncrypt, int partByteSize) {
        List<FilePartVO> list = new ArrayList<>();
        TempTaskPool tempTaskPool = null;
        try (RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r")) {
            byte[] data = new byte[(int) partByteSize];
            int index = 0;
            long total = randomAccessFile.length();
            long totalPart = total / partByteSize + 1;
            log.info("正在获取{}文件分块数据，文件大小：{}", file.getName(), FileUtils.toPrettyFileSize(total));
            tempTaskPool = this.getTempTaskPool(partByteSize);
            while (true) {

                int read = randomAccessFile.read(data);

                if (read <= 0) {
                    break;
                }

                byte[] readData;
                if (read < partByteSize) {
                    readData = new byte[read];
                    System.arraycopy(data, 0, readData, 0, read);
                } else {
                    readData = new byte[data.length];
//                    readData = data;
                    System.arraycopy(data, 0, readData, 0, data.length);
                }
                FilePartVO filePartVO = new FilePartVO();
                int finalIndex = index;
                filePartVO.setIndex(index++);
                list.add(filePartVO);

                tempTaskPool.addTask(() -> {
                    byte[] dest = readData;
                    if (dataEncrypt != null) {
                        dest = dataEncrypt.encrypt(readData);
                    }
                    filePartVO.setMd5(FileUtils.md5(dest));

                    log.info("正在获取第{}块md5,每块{}MB,共{}块", finalIndex, FileUtils.toPrettyFileSize((long) partByteSize), totalPart);
                });
//                log.info(stopWatch.prettyPrint());

            }
            checkAllFinish(list);
            return list;

        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if (tempTaskPool != null) {
                    tempTaskPool.shutdown();
                }
            } catch (Exception e) {
                log.error("error is ", e);
            }
        }
    }

    private void checkAllFinish(List<FilePartVO> list) throws InterruptedException {
        boolean isUnfinished;
        int count = 0;
        while (true) {
            count++;
            isUnfinished = false;
            if (count > 60) {
                throw new RuntimeException("超时");
            }
            for (int i = list.size() - 1; i >= 0; i--) {
                if (StringUtils.isEmpty(list.get(i).getMd5())) {
                    Thread.sleep(1000);
                    isUnfinished = true;
                    break;
                }
            }
            if (!isUnfinished) {
                return;
            }
        }

    }

    private TempTaskPool getTempTaskPool(Integer partSize) {
        return new TempTaskPool(partSize);
    }

    public static class TempTaskPool {
        BlockingQueue workingQueue;

        RejectedExecutionHandler rejectedExecutionHandler = new ThreadPoolExecutor.CallerRunsPolicy();
        ExecutorService threadPool;

        public TempTaskPool(Integer partSize) {
            int poolSize = 64 * 1024 * 1024 / partSize;
            workingQueue = new ArrayBlockingQueue(poolSize);
            threadPool = new ThreadPoolExecutor(poolSize, poolSize, 0L, TimeUnit.MILLISECONDS, workingQueue, rejectedExecutionHandler);
        }

        public void addTask(Runnable runnable) {
            threadPool.submit(runnable);

        }


        public void shutdown() {
            threadPool.shutdownNow();
        }


    }


    /**
     * 刷新accessToken
     */
    public void refreshAccessToken() {
        HttpClientUtil.notNeedProxy();
        String url = "https://openapi.baidu.com/oauth/2.0/token?grant_type=refresh_token&refresh_token=%s&client_id=%s&client_secret=%s".formatted(getRefreshAccess(), baiduyunAppKey, baiduyunAppSecret);


        RefreshAccessTokenResponseVO refreshAccessTokenResponseVO = HttpClientUtil.get(url, RefreshAccessTokenResponseVO.class);
        log.info("refreshAccessToken{}", JsonUtils.toJson(refreshAccessTokenResponseVO));
        configService.setValue(SystemKeyEnum.BAIDUYUN.section, "access_token", refreshAccessTokenResponseVO.getAccess_token());
    }


    public static Map<String, List<BDFileVO>> fileMap = new HashMap<>();

    public Long getFileFsId(String bdPath) {
        String parentPath = StringUtils.substring(bdPath, 0, StringUtils.lastIndexOf(bdPath, "/"));
        List<BDFileVO> allFileList =
                fileMap.computeIfAbsent(parentPath, v -> {
                    try {
                        Thread.sleep(10000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    return baiDuYunService.getAllFileList(parentPath);
                });

        for (BDFileVO bdFileVO : allFileList) {
            if (StringUtils.equals(bdFileVO.getPath(), bdPath)) {
                return bdFileVO.getFsId();
            }
        }
        throw new RuntimeException("未找到");
    }


    public static class BaiduTokenExpiredException extends RuntimeException {

    }


    class BaiduyunFileInputStream extends InputStream {
        /**
         * 当前位置 从0开始
         */
        private long currPos = 0;
        /**
         * 总长度
         */
        private long totalDataLength;

        private IResourceBackupService resourceBackupService;
        private BaiDuYunService baiDuYunService;

        private ResourceBackup resourceBackup;
        private DataDecrypt dataDecrypt;


        private FileInputStream currInputStream;

        public BaiduyunFileInputStream(ResourceBackup backupTask, DataDecrypt dataDecrypt) {
            this.resourceBackupService = SpringContextUtils.getBean(IResourceBackupService.class);
            this.baiDuYunService = SpringContextUtils.getBean(BaiDuYunService.class);
            this.resourceBackup = backupTask;
            this.totalDataLength = resourceBackup.getFileSize();
            this.dataDecrypt = dataDecrypt;
        }

        @Override
        public long skip(long n) throws IOException {
            this.currPos += n;
            return n;
        }

        @Override
        public void skipNBytes(long n) throws IOException {
            this.currPos += n;
            super.skipNBytes(n);
        }

        @Override
        public int read() throws IOException {
            throw new RuntimeException("未实现");
//            if (this.currInputstream == null) {
//                //初始化第一个块
//                File bytesFromPart = getBytesFromPart(currPos);
//                this.currInputstream = new FileInputStream(bytesFromPart);
//            this.currInputstream.skip(this.currPos % getUserInfo().getPartSize());
//            }
//
//            int read = this.currInputstream.read();
//            if (read < 0) {
//                //到底了。尝试换到另一个块
//                this.currInputstream.close();
//                if (currPos >= totalDataLength) {
//                    return -1;
//                } else {
//                    File bytesFromPart = getBytesFromPart(currPos);
//                    this.currInputstream = new FileInputStream(bytesFromPart);
//                    read = this.currInputstream.read();
//                }
//            }
//            return read;
        }

        @Override
        public int read(@NotNull byte[] b, int off, int len) throws IOException {
            if (this.currInputStream == null) {
                //初始化第一个块
                File bytesFromPart = getBytesFromPart(this.currPos);
                this.currInputStream = new FileInputStream(bytesFromPart);
                this.currInputStream.skip(this.currPos % getUserInfo().getPartSize());
            }


            int read = this.currInputStream.read(b, off, len);
            if (read < len) {
                //到底了。尝试换到另一个块
                this.currInputStream.close();
                if (this.currPos >= totalDataLength) {
                    return read;
                } else {
                    int readBytes = Math.max(read, 0);
                    File bytesFromPart = getBytesFromPart(this.currPos + readBytes);
                    if (bytesFromPart == null) {
                        return -1;
                    }
                    this.currInputStream = new FileInputStream(bytesFromPart);
                    // 读取剩余的
                    int rest = b.length - readBytes;
                    byte[] restBytes = new byte[rest];
                    int restRead = this.currInputStream.read(restBytes, off, rest);
                    System.arraycopy(restBytes, 0, b, len - rest, restRead);
                    if (restRead < 0) {
                        this.currInputStream.close();
                        return -1;
                    }

                    read = readBytes + restRead;
                }
            }
            this.currPos += read;
            return read;
        }

        @Override
        public void close() throws IOException {
            this.currInputStream.close();
            super.close();
        }
//        @Override
//        public int read(@NotNull byte[] b, int off, int len) throws IOException {
//            long end = Math.min(currPos + len - 1, totalDataLength - 1);
//
//            byte[] fileBytes = this.baiDuYunService.getFileBytes(this.resourceBackup, currPos, end);
//
//
//            int length = (int) (end - this.currPos + 1);
//            System.arraycopy(fileBytes, 0, b, 0, length);
//            this.currPos = end;
//
//            return length;
//        }

        /**
         * 获取块
         *
         * @param start
         */
        public File getBytesFromPart(long start) {
            BaiDuYunUploadTaskInfo backupTaskInfo = this.baiDuYunService.getBackupTaskInfo(this.resourceBackup);
            List<FilePreUploadVO> preUpload = backupTaskInfo.getPreUpload();

            Map<String, String> header = new HashMap<>();
            header.put("User-Agent", "pan.baidu.com");
            BaiduUserInfoVO userInfo = this.baiDuYunService.getUserInfo();
            //每块大小
            int partSize = userInfo.getPartSize();
            int index = this.baiDuYunService.getPartIndex(start, partSize);
            Map<Long, FileInfoResponseVO> map = new HashMap<>();

            PartAndFsId result;
            if (CollectionUtils.isEmpty(preUpload)) {
                result = new PartAndFsId(0, Long.parseLong(this.resourceBackup.getBackupFileId()));
            } else {
                result = this.baiDuYunService.getPartAndFsId(index, userInfo, preUpload);
            }

            long fsId = result.fsId;
            long startByteIndex = (long) index * partSize;
            String fileName = "bdpart-%s-%s".formatted(fsId, index);
            File file = this.baiDuYunService.bigFileCacheService.getFileWithOutStream(fileName, os -> {

                BaseTask<Void> task = new BaseTask<Void>() {

                    @Override
                    public Void task() {
                        FileInfoResponseVO fileInfo = map.computeIfAbsent(fsId, v -> baiDuYunService.getFileInfo(fsId));
                        BDFileVO bdFileVO = fileInfo.getList().get(0);
                        String url = bdFileVO.getDlink() + "&access_token=" + baiDuYunService.getAccessToken();
                        HttpClientUtil.notNeedProxy();
                        long endByteIndex = (Math.min(fileInfo.getList().get(0).getSize(), startByteIndex + partSize - 1));
                        header.put("Range", "bytes=" + startByteIndex + "-" + endByteIndex);
                        long total = endByteIndex - startByteIndex + 1;
                        try (InputStream is = HttpClientUtil.getInputStream(url, header);) {
                            baiDuYunService.getBytes(userInfo.getPartSize(), dataDecrypt, total, this, is, os);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                        return null;

                    }

                    @Override
                    public String getTaskName() {
                        return "下载文件:" + fileName;
                    }
                };
                task.addProgressListener(this.baiDuYunService.taskService.getDefaultProgressListener(task));

                this.baiDuYunService.baiduFileDownloadTaskManager.addTask(task);
                return task.waitForResult();

            });
            return file;


        }


    }


}
