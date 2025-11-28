package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.MusicFile;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.model.mapper.LibraryMapper;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.NameCloudReportVO;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.JsonUtils;
import com.qihong.utils.ValidateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    private MovieScanService movieScanService;

    @Autowired
    private IConfigService configService;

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
    private CartoonScanService cartoonScanService;

    @Autowired
    private TvScanService tvScanService;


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
            movieScanService.scanMovie(id, library);
        } else if (Objects.equals(library.getType(), LibraryTypeEnum.TV.getType())) {
            tvScanService.scanTv(id, library);
        } else if (Objects.equals(library.getType(), LibraryTypeEnum.CARTOON.getType())) {
            cartoonScanService.scanCartoon(id, library);
        } else if (Objects.equals(library.getType(), LibraryTypeEnum.MUSIC.getType())) {
            this.scanMusic(id, library);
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




