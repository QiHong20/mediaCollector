package com.qihong;

import com.qihong.service.*;
import com.qihong.task.BackupTask;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class BaiDuYunServiceTests {

    @Autowired
    private BaiDuYunService baiDuYunService;

    @Autowired
    private ICartoonPageService cartoonPageService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private IMovieFileService movieFileService;


    @Autowired
    private IConfigService configService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private BackupTask backupTask;

//    @Test
//    public void getFilePartData() {
//        log.info("{}", JsonUtils.toJsonPretty(baiDuYunService.getFilePartData(new File("E:\\BaiduNetdiskDownload\\【黑日系谱群制作】《新·奥特曼》 2022  中字试看版 真WEB 1080PShin Ultraman 2022 1080p WEB-DL AAC2.0 H.264-LMain.mkv"), null)));
//    }


//    @Test
//    public void preCreateFile() {
//        log.info("{}", JsonUtils.toJsonPretty(baiDuYunService.preCreateFile(new File("F:\\Temp\\export1.jpg"))));
//    }

//
//    @Test
//    public void upload() {
//
////        baiDuYunService.upload(new File("F:\\Temp\\export1.jpg"));
////        baiDuYunService.upload(new File("F:\\Temp\\阿丽塔：战斗天使.Alita - Battle Angel.2019.1080p.Atmos.mkv"));
////        baiDuYunService.upload(baiDuYunService.preCreateFile(new File("F:\\Temp\\赎罪.mp4"), null, null));
//        PreUploadResponseVO preUploadResponseVO = baiDuYunService.preCreateFile(new File("F:\\Temp\\1.jpg"),
//                null,
//                new DataEncrypt() {
//                    @Override
//                    public byte[] encrypt(byte[] data) {
//                        return EncryptionUtils.encrypt(data, "12345678");
//                    }
//                });
//        baiDuYunService.upload(preUploadResponseVO, null);

    /// /        baiDuYunService.upload(new File("F:\\Temp\\4a1b9d07108f690c2a219e964634bedc.jpg"));
    /// /        baiDuYunService.upload(new File("F:\\Temp\\f6fbc16e0f44491504aba12e2b64c4a6.gif"));
//
//    }

    @Test
    public void getUserInfo() {

        baiDuYunService.refreshUserInfo();
        baiDuYunService.refreshNetdiskInfo();

    }

    @Test
    public void createFileApi() {

//        baiDuYunService.upload(new File("F:\\Temp\\export1.jpg"));
//        baiDuYunService.createFileApi(new File("F:\\Temp\\赎罪.mp4"));

    }


//    @Test
//    public void getFileList() {

    ////        List<BDFileVO> allFileList = baiDuYunService.getAllFileList("/apps/Cloud Sync/xxx/漫画");
//        List<BDFileVO> allFileList = baiDuYunService.getAllFileList("/apps/nas-tools/F/temp_cartoon/一人之下/一人之下");
//        log.info("{}", JsonUtils.toJsonPretty(allFileList));
//    }


    @Test
    public void getFileInfo() {
//        List<BDFileVO> allFileList = baiDuYunService.getAllFileList("/apps/Cloud Sync/xxx/漫画");
        baiDuYunService.getFileInfo(842075605124556L);
    }

//    @Test
//    public void getFileBytes() {
////        List<BDFileVO> allFileList = baiDuYunService.getAllFileList("/apps/Cloud Sync/xxx/漫画");
//        byte[] fileBytes = baiDuYunService.getFileBytes(842075605124556L, 0, 32 * 1024 * 1024, null);
//
//        FileUtils.write(fileBytes, new File("F:\\temp_download\\1.mkv"));
//    }
//
//    @Test
//    public void getFileBytes2() {

    /// /        List<BDFileVO> allFileList = baiDuYunService.getAllFileList("/apps/Cloud Sync/xxx/漫画");
//        byte[] fileBytes = baiDuYunService.getFileBytes(842075605124556L, 0, 32 * 1024 * 1024 - 1024, libraryService.getDataDecrypt(2));
//
//        FileUtils.write(fileBytes, new File("F:\\temp_download\\1.mkv"));
//    }

    @Test
    public void getFileFsId() {
//        List<BDFileVO> allFileList = baiDuYunService.getAllFileList("/apps/Cloud Sync/xxx/漫画");
        Long fileFsId = baiDuYunService.getFileFsId("/apps/nas-tools/F/temp_cartoon/一人之下/一人之下/一人之下（第401话～第500话）【老木制作】.pdf");
        log.info("{}", fileFsId);
    }

//    @Test
//    public void generateFileFsId() {
//        List<MovieFile> list = movieFileService.list(new QueryWrapper<MovieFile>()
//                .isNull("bd_fs_id")
//                .orderByAsc("file_path")
//                .isNotNull("last_upload_path"));
//        int count = 0;
//        for (MovieFile movieFile : list) {
//
//
//            try {
//                Long fileFsId = baiDuYunService.getFileFsId(movieFile.getLastUploadPath());
//                log.info("获取{}个", count++);
//                movieFile.setBdFsId(fileFsId);
//                movieFileService.updateById(movieFile);
//            } catch (Exception e) {
//            }
//
//        }
//
//        List<CartoonPage> list2 = cartoonPageService.list(new QueryWrapper<CartoonPage>()
//                .isNull("bd_fs_id")
//                .orderByAsc("file_path")
//                .isNotNull("last_upload_path"));
//        int count2 = 0;
//        for (CartoonPage cartoonPage : list2) {
//
//
//            try {
//                Long fileFsId = baiDuYunService.getFileFsId(cartoonPage.getLastUploadPath());
//                log.info("获取{}个", count2++);
//                cartoonPage.setBdFsId(fileFsId);
//                cartoonPageService.updateById(cartoonPage);
//            } catch (Exception e) {
//            }
//
//        }
//
//        List<Cartoon> list3 = cartoonService.list(new QueryWrapper<Cartoon>()
//                .isNull("bd_fs_id")
//                .orderByAsc("file_path")
//                .isNotNull("last_upload_path"));
//        int count3 = 0;
//        for (Cartoon cartoon : list3) {
//
//
//            try {
//                Long fileFsId = baiDuYunService.getFileFsId(cartoon.getLastUploadPath());
//                log.info("获取{}个", count3++);
//                cartoon.setBdFsId(fileFsId);
//                cartoonService.updateById(cartoon);
//            } catch (Exception e) {
//            }
//
//        }
//
//    }

    @Test
    public void refreshAccessToken() {
        baiDuYunService.refreshAccessToken();
    }
//    @Test
//    public void moveFile() {
//        baiDuYunService.moveFile("/apps/nas-tools/F/Temp/赎罪.mp4", "/apps/nas-tools/F/Temp/赎罪2.mp4");
//    }

    @Test
    public void getAccessToken() {
        log.info("{}", JsonUtils.toJsonPretty(baiDuYunService.bindAndGetAccessToken("")));
    }

    @Test
    public void delete() {
        backupTask.delete();

    }
}
