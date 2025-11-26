package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.*;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.model.mapper.LibraryMapper;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.NameCloudReportVO;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.JsonUtils;
import com.qihong.utils.ValidateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 *
 */
@Service
@Slf4j
public class LibraryServiceImpl extends ServiceImpl<LibraryMapper, Library> implements ILibraryService {

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IConfigService configService;
    @Autowired
    private ICartoonPageService cartoonPageService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IMusicFileService musicFileService;


    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private MessageService messageService;


    @Override
    public void scan(Integer id) {
        Library library = libraryService.getById(id);
        if (Objects.equals(library.getType(), LibraryTypeEnum.MOVIE.getType())) {
            this.scanMovie(id, library);
        } else if (Objects.equals(library.getType(), LibraryTypeEnum.TV.getType())) {
            this.scanTv(id, library);
        } else if (Objects.equals(library.getType(), LibraryTypeEnum.CARTOON.getType())) {
            this.scanCartoon(id, library);
        } else if (Objects.equals(library.getType(), LibraryTypeEnum.MUSIC.getType())) {
            this.scanMusic(id, library);
        }
    }

    /**
     * 检测是否是电视剧
     */
    private boolean checkIsTv(File file) {
        if (!file.isDirectory()) {
            return false;
        }
        File[] files = file.listFiles(File::isDirectory);
        if (ArrayUtils.isEmpty(files)) {
            return false;
        }
        log.info("正在检测【{}】是否为电视剧，子文件夹为：{}", file.getAbsolutePath(), JsonUtils.toJson(Arrays.stream(files).map(File::getAbsolutePath).toList()));
        for (File subDir : files) {
            if (StringUtils.containsIgnoreCase(subDir.getName(), "season")) {
                return true;
            }
        }
        return false;
    }

    private void scanTv(Integer id, Library library) {
        //库文件夹列表
        String[] libraryFilePathList = StringUtils.split(library.getFilePath(), ",");
        for (String libraryFilePath : libraryFilePathList) {
            //先生成电视剧
            File root = new File(libraryFilePath);
            if (!root.exists()) {
                log.info("未找到该文件夹【{}】", libraryFilePath);
                continue;
            }
            File[] files = root.listFiles(File::isDirectory);
            if (ArrayUtils.isEmpty(files)) {
                continue;
            }
            log.info("正在检测电视剧【{}】，子文件夹为：{}", libraryFilePath, JsonUtils.toJson(Arrays.stream(files).map(File::getAbsolutePath).toList()));
            for (File file : files) {
                if (StringUtils.contains(file.getAbsolutePath(), "#recycle")) {
                    continue;
                }
                if (StringUtils.containsIgnoreCase(file.getAbsolutePath(), "@eaDir")) {
                    continue;
                }
                if (!this.checkIsTv(file)) {
                    continue;
                }
                asyncHandleService.runSqlTask((o) -> {
                    log.info("检测电视剧文件夹{}", file.getName());
                    //添加电视剧
                    Tv tv = tvService.newTv(library.getId(), file);
                    //TODO 收集EXTRA 文件
                    //分析文件
                    List<MovieFile> movieFileList = movieFileService.selectNewFileByTvId(tv.getId());
                    for (MovieFile movieFile : movieFileList) {
                        asyncHandleService.runDataUpdateFfmpegTask(oo -> tvService.analysisMovieFile(movieFile.getId()));
                    }
                    if (tv.getIsNew()) {
                        asyncHandleService.waitTimeAsyncHandle(oo -> messageService.notifyAddEntity("tv", tv.getId()), 1000);
                    }

                });
            }
        }

    }

    private void scanCartoon(Integer id, Library library) {
        //预热所有的漫画图片
        List<String> pageFilePathList = cartoonPageService.list(new QueryWrapper<CartoonPage>()
                        .select("file_path")
                        .eq("library_id", id))
                .stream()
                .filter(Objects::nonNull).map(CartoonPage::getFilePath)
                .filter(Objects::nonNull).toList();
        //预热所有pdf
        List<String> cartoonPdfPathList = cartoonService.list(new QueryWrapper<Cartoon>()
                        .select("file_path")
                        .eq("file_type", 2)
                        .eq("library_id", id))
                .stream()
                .map(Cartoon::getFilePath).toList();

        for (String filePath : StringUtils.split(library.getFilePath(), ",")) {
            //扫描漫画
            asyncHandleService.scan(filePath, (file) -> {
                if (StringUtils.containsIgnoreCase(file.getAbsolutePath(), "@eaDir")) {
                    return;
                }
                //漫画图片
                if (FileUtils.isImage(file.getFile())) {
                    //已收录
                    if (pageFilePathList.contains(file.getFile().getAbsolutePath())) {
                        return;
                    }
                    asyncHandleService.newCartoonPage(library.getId(), file.getFile());
                }
                //pdf漫画
                else if (FileUtils.isPdf(file.getFile())) {
                    //已收录
                    if (cartoonPdfPathList.contains(file.getFile().getAbsolutePath())) {
                        return;
                    }
                    asyncHandleService.newCartoon(library.getId(), file.getFile());
                }
            });
        }
    }

    private void scanMusic(Integer id, Library library) {
        for (String filePath : StringUtils.split(library.getFilePath(), ",")) {
            List<String> musicFileList = musicFileService.list(new QueryWrapper<MusicFile>().select("file_path").eq("library_id", id)).stream().filter(Objects::nonNull).map(MusicFile::getFilePath).toList();
            asyncHandleService.scan(filePath, (file) -> {
                if (musicFileList.contains(file.getFile().getAbsolutePath())) {
                    return;
                }
                if (file.getAbsolutePath().contains("Plex Versions")) {
                    return;
                }
                if (StringUtils.containsIgnoreCase(file.getAbsolutePath(), "@eaDir")) {
                    return;
                }
                if (FileUtils.isSkip(file.getFile())) {
                    return;
                }

                if (!FileUtils.isMusic(file.getFile())) {
                    //收录影片文件
                    asyncHandleService.newMusicFile(library.getId(), file.getFile());
                } else {
                    //收录影片
                    asyncHandleService.newMusic(library.getId(), file.getFile());
                }
            });
        }
    }

    private void scanMovie(Integer id, Library library) {
        for (String filePath : StringUtils.split(library.getFilePath(), ",")) {
            List<String> movieFileList = movieFileService.list(new QueryWrapper<MovieFile>().select("file_path").eq("library_id", id)).stream().filter(Objects::nonNull).map(MovieFile::getFilePath).toList();
            asyncHandleService.scan(filePath, (file) -> {
                if (movieFileList.contains(file.getFile().getAbsolutePath())) {
                    return;
                }
                if (file.getAbsolutePath().contains("Plex Versions")) {
                    return;
                }
                if (StringUtils.containsIgnoreCase(file.getAbsolutePath(), "@eaDir")) {
                    return;
                }
                if (StringUtils.containsIgnoreCase(file.getAbsolutePath(), "#recycle")) {
                    return;
                }
                if (FileUtils.isSkip(file.getFile())) {
                    return;
                }

                if (!FileUtils.isVideo(file.getFile())) {
                    //收录影片文件
                    asyncHandleService.newMovieFile(library.getId(), file.getFile());
                } else {
                    //收录影片
                    asyncHandleService.newMovie(library.getId(), file.getFile());
                }
            });
        }
    }

    @Override
    public List<Library> selectByType(LibraryTypeEnum libraryTypeEnum) {
        return libraryService.list(new QueryWrapper<Library>().eq("type", libraryTypeEnum.getType()));
    }
//
//    @Override
//    public DataEncrypt getDataEncrypt(Integer libraryId) {
//        Library library = libraryService.getById(libraryId);
//        if (Objects.equals(library.getUploadEncrypt(), 1)) {
//            ConfigVo configVo = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "encrypt_pwd");
//            ValidateUtils.assertTrue(configVo != null && StringUtils.isNotEmpty(configVo.getValue()), "请先配置百度云");
//            return data -> EncryptionUtils.encrypt(data, configVo.getValue());
//        }
//        return null;
//    }


    @Override
    public String getDataPwd(Integer libraryId) {
        Library library = libraryService.getById(libraryId);
        if (Objects.equals(library.getUploadEncrypt(), 1)) {
            ConfigVo configVo = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "config", "{}");


            BaiDuYunService.BaiduyunConfigVO parse = JsonUtils.parse(configVo.getValue(), BaiDuYunService.BaiduyunConfigVO.class);

            ValidateUtils.assertTrue(StringUtils.isNotEmpty(parse.getEncodePwd()), "请先配置百度云");
            return parse.getEncodePwd();
        }

        return null;
    }

    @Override
    public Library getByName(String name) {
        return libraryService.getOne(new QueryWrapper<Library>().eq("name", name));
    }
    //    @Override
//    public DataDecrypt getDataDecrypt(Integer libraryId) {
//        Library library = libraryService.getById(libraryId);
//        if (Objects.equals(library.getUploadEncrypt(), 1)) {
//            ConfigVo configVo = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "encrypt_pwd");
//
//
//
//            ValidateUtils.assertTrue(configVo != null && StringUtils.isNotEmpty(configVo.getValue()), "请先配置百度云");
//            return new DataDecrypt() {
//                @Override
//                public byte[] decrypt(byte[] data) {
//                    return EncryptionUtils.decrypt(data, configVo.getValue());
//                }
//
//                @Override
//                public Cipher newDecryptCipher() {
//                    return EncryptionUtils.decryptCipher(configVo.getValue());
//                }
//            };
//        }
//        return data -> data;
//    }

    @Override
    public List<NameCloudReportVO> nameCloud(LibraryTypeEnum libraryTypeEnum, String type, List<Integer> libraryIdList) {
        QueryWrapper<Library> wrapper = new QueryWrapper<>();


        switch (type) {
//            //类别
            case "genre" -> {
                switch (libraryTypeEnum) {
                    case MOVIE -> wrapper.in("movie.library_Id", libraryIdList);
                    case TV -> wrapper.in("tv.library_Id", libraryIdList);
                    case CARTOON -> wrapper.in("cartoon.library_Id", libraryIdList);
                }
                return this.getBaseMapper().genreNameCloud(libraryTypeEnum.getType(), wrapper);
            }
            case "author" -> {
                switch (libraryTypeEnum) {
                    case CARTOON -> wrapper.in("cartoon.library_Id", libraryIdList);
                }
                return this.getBaseMapper().authorNameCloud(libraryTypeEnum.getType(), wrapper);
            }
            case "actor" -> {
                switch (libraryTypeEnum) {
                    case MOVIE -> wrapper.in("movie_actor.library_Id", libraryIdList);
                    case TV -> wrapper.in("tv_actor.library_Id", libraryIdList);
                }
                return this.getBaseMapper().actorNameCloud(libraryTypeEnum.getType(), wrapper);

            }
            case "tag" -> {
                switch (libraryTypeEnum) {
                    case MOVIE -> wrapper.in("movie.library_Id", libraryIdList);
                    case TV -> wrapper.in("tv.library_Id", libraryIdList);
                    case CARTOON -> wrapper.in("cartoon.library_Id", libraryIdList);
                }
                return this.getBaseMapper().tagNameCloud(libraryTypeEnum.getType(), wrapper);
            }
            default -> throw new RuntimeException("未支持");
        }
    }
}




