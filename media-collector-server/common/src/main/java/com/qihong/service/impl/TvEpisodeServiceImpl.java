package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.MoviePreviewRoleEnum;
import com.qihong.model.mapper.TvEpisodeMapper;
import com.qihong.model.vo.EpisodeSetSeasonNumberRequestVO;
import com.qihong.model.vo.TvEpisodeUpdateRequestVO;
import com.qihong.model.vo.TvEpisodeVO;
import com.qihong.model.vo.nfoxml.*;
import com.qihong.service.*;
import com.qihong.utils.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.RandomAccessFile;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.qihong.service.impl.MovieServiceImpl.getHead;

/**
 *
 */
@Service
@Slf4j
public class TvEpisodeServiceImpl extends ServiceImpl<TvEpisodeMapper, TvEpisode>
        implements ITvEpisodeService {

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private ITvActorService tvActorService;

    @Autowired
    private ITvProducerService tvProducerService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private IAudioInfoService audioInfoService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IMoviePreviewService moviePreviewService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    /**
     * 首先匹配 s01E02这种
     * 找不到匹配xxxxxx[9]xxx.mp4类似
     *
     * @param fileName
     * @return
     */
    private Integer getEpisodeNumber(String fileName) {

        String name = FileUtils.getPrefixName(fileName);
        Pattern pattern = Pattern.compile("^.*[S|s](\\d+)[E|e](\\d+).*$");
        Matcher matcher = pattern.matcher(name);

        if (matcher.matches()) {
            return Integer.parseInt(matcher.group(2));
        }

        pattern = Pattern.compile("^.*\\[(\\d+)\\].*$");
        matcher = pattern.matcher(name);

        List<Integer> numbers2 = new ArrayList<>();
        while (matcher.find()) {
            numbers2.add(Integer.parseInt(matcher.group(1)));
        }
        numbers2 = numbers2.stream().filter(v -> v < 200).toList();
        if (numbers2.size() > 0) {
            return numbers2.get(numbers2.size() - 1);
        }


        Pattern patternNumber = Pattern.compile("(\\d+)");
        Matcher matcherNumber = patternNumber.matcher(name);

        List<Integer> numbers = new ArrayList<>();
        while (matcherNumber.find()) {
            numbers.add(Integer.parseInt(matcherNumber.group()));
        }
        numbers = numbers.stream().filter(v -> v < 200).toList();

        if (CollectionUtils.isEmpty(numbers)) {
            return null;
        }
        return numbers.get(numbers.size() - 1);
    }

    public static void main(String[] args) {
        TvEpisodeServiceImpl tvEpisodeServiceImpl = new TvEpisodeServiceImpl();
        System.out.println(tvEpisodeServiceImpl.getEpisodeNumber("sdfsdfsdfsdfs - s01e02.mkv"));
        System.out.println(tvEpisodeServiceImpl.getEpisodeNumber("1 2 3 4 5 6 7 8 9"));
        System.out.println(tvEpisodeServiceImpl.getEpisodeNumber("地狱男爵 - 副s01e05"));
        System.out.println(tvEpisodeServiceImpl.getEpisodeNumber("[JYFanSub][Kaze_ga_Tsuyoku_Fuiteiru][19][GB][1080p][BDrip].mp4"));
        System.out.println(tvEpisodeServiceImpl.getEpisodeNumber("[Sakurato] Showtime! Uta no Onee-san Datte Shitai [02][AVC-8bit 1080p AAC][CHS]"));

    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void collectTvEpisodeFile(Integer tvSeasonId, File seasonDirectory) {
        TvSeason tvSeason = tvSeasonService.getById(tvSeasonId);
        List<File> files = FileUtils.getFiles(seasonDirectory, v -> !v.isDirectory());
        if (CollectionUtils.isEmpty(files)) {
            return;
        }

        List<File> videoList = files.stream().filter(FileUtils::isVideo).toList();
        List<File> otherFileLst = files.stream().filter(v -> !FileUtils.isVideo(v)).toList();
        for (File videoFile : videoList) {
            MovieFile movieFile = movieFileService.getByFilePath(videoFile.getAbsolutePath());
            if (movieFile == null) {
                movieFile = tvService.newTvFile(tvSeason.getLibraryId(), videoFile);
            }
            TvEpisode tvEpisode = tvEpisodeService.newEpisode(tvSeasonId, movieFile);


            for (File otherSubFile : otherFileLst) {
                String subFileName = otherSubFile.getName();

                MovieFile otherTvFile = movieFileService.getByFilePath(otherSubFile.getAbsolutePath());

                if (otherTvFile == null) {
                    otherTvFile = tvService.newTvFile(tvSeason.getLibraryId(), otherSubFile);
                }
                if (otherTvFile.getTvSeasonId() == null) {
                    otherTvFile.setTvId(tvEpisode.getTvId());
                    otherTvFile.setTvSeasonId(tvSeasonId);
                    movieFileService.updateById(otherTvFile);
                }
                if (!StringUtils.contains(subFileName, tvEpisode.getTitle())) {
                    continue;
                }
                if (otherTvFile.getTvEpisodeId() != null) {
                    continue;
                }
                otherTvFile.setTvId(tvEpisode.getTvId());
                otherTvFile.setTvSeasonId(tvEpisode.getSeasonId());
                otherTvFile.setTvEpisodeId(tvEpisode.getId());
                movieFileService.updateById(otherTvFile);
            }
            movieFileService.updateById(movieFile);
        }


    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TvEpisode newEpisode(Integer tvSeasonId, MovieFile movieFile) {
        if (movieFile.getTvEpisodeId() != null) {
            return tvEpisodeService.getById(movieFile.getTvEpisodeId());
        }

        TvSeason tvSeason = tvSeasonService.getById(tvSeasonId);
        TvEpisode tvEpisode = BeanUtils.copy(movieFile, TvEpisode.class);
//        tvEpisode.setFilePath(videoFile.getFilePath());
        tvEpisode.setId(null);
        tvEpisode.setNumber(this.getEpisodeNumber(movieFile.getFileName()));
        tvEpisode.setLibraryId(movieFile.getLibraryId());
        tvEpisode.setTitle(FileUtils.getPrefixName(movieFile.getFileName()));
        tvEpisode.setSeasonId(tvSeasonId);
        tvEpisode.setTvId(tvSeason.getTvId());
        try {
            tvEpisodeService.save(tvEpisode);
        } catch (DuplicateKeyException e) {
            log.warn("唯一索引报错：{}", JsonUtils.toJson(tvEpisode));
            tvEpisode.setNumber(null);
            tvEpisodeService.save(tvEpisode);
        } catch (CannotAcquireLockException e) {
            log.warn("锁错误：{}", JsonUtils.toJson(tvEpisode));
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ex) {
                throw new RuntimeException(ex);
            }
            tvEpisodeService.save(tvEpisode);
        }

        movieFile.setTvEpisodeId(tvEpisode.getId());
        movieFile.setTvSeasonId(tvSeasonId);
        movieFile.setTvId(tvEpisode.getTvId());

        return tvEpisode;
    }

    @Override
    public TvEpisode getById(Serializable id) {
        TvEpisodeVO tvEpisodeVO = new TvEpisodeVO();
        tvEpisodeVO.setId((Integer) id);

        List<TvEpisode> tvEpisodeList = tvEpisodeService.selectList(tvEpisodeVO);


        if (!CollectionUtils.isEmpty(tvEpisodeList)) {
            return tvEpisodeList.get(0);
        }
        return null;
    }

    @Override
    public void removeByTvId(Integer tvId) {
        tvEpisodeService.remove(new QueryWrapper<TvEpisode>().eq("tv_id", tvId));
    }

    @Override
    public void removeByTvSeasonId(Integer tvId) {
        tvEpisodeService.remove(new QueryWrapper<TvEpisode>().eq("season_id", tvId));
    }

    @Override
    public List<TvEpisode> selectBySeasonId(Integer seasonId) {
        TvEpisodeVO tvEpisodeVO = new TvEpisodeVO();
        tvEpisodeVO.setSeasonId(seasonId);
        return tvEpisodeService.selectList(tvEpisodeVO);
    }

    @Override
    public List<TvEpisode> selectByTvId(Integer tvId) {
        TvEpisodeVO tvEpisodeVO = new TvEpisodeVO();
        tvEpisodeVO.setTvId(tvId);
        return tvEpisodeService.selectList(tvEpisodeVO);
    }

    @Override
    public TvEpisode getBySeasonIdAndNumber(Integer seasonId, Integer episodeNumber) {
        return tvEpisodeService.getOne(new QueryWrapper<TvEpisode>().eq("season_id", seasonId).eq("number", episodeNumber));
    }

    @Override
    public TvEpisode init(Integer seasonId, Integer episodeNumber) {
        TvEpisode tvEpisode = new TvEpisode();
        tvEpisode.setSeasonId(seasonId);
        tvEpisode.setNumber(episodeNumber);

        tvEpisodeService.save(tvEpisode);
        return tvEpisode;
    }

    private QueryWrapper<TvEpisode> getWrapper(TvEpisodeVO tvEpisodeVO) {
        QueryWrapper<TvEpisode> wrapper = new QueryWrapper<>();
        wrapper.like(StringUtils.isNotEmpty(tvEpisodeVO.getTitle()), "`tv_episode`.title", tvEpisodeVO.getTitle());
        wrapper.eq(tvEpisodeVO.getId() != null, "`tv_episode`.id", tvEpisodeVO.getId());
        wrapper.eq(tvEpisodeVO.getLibraryId() != null, "`tv_episode`.library_id", tvEpisodeVO.getLibraryId());
        wrapper.eq(tvEpisodeVO.getTvId() != null, "`tv_episode`.tv_id", tvEpisodeVO.getTvId());
        wrapper.eq(tvEpisodeVO.getSeasonId() != null, "`tv_episode`.season_id", tvEpisodeVO.getSeasonId());
        if (tvEpisodeVO.getUserId() != null) {
            wrapper.and(v -> v.or(vv -> vv.eq("`user_entity`.user_id", tvEpisodeVO.getUserId()))
                    .or(vv -> vv.isNull("`user_entity`.user_id"))
            );
        }
        wrapper.orderByAsc("number");
        return wrapper;

    }

    @Override
    public List<TvEpisode> selectList(TvEpisodeVO tvEpisodeVO) {
        QueryWrapper<TvEpisode> wrapper = this.getWrapper(tvEpisodeVO);
        return this.getBaseMapper().selectTvEpisodeList(wrapper);
    }

    @Override
    public Page<TvEpisode> selectPage(Page<TvEpisode> page, TvEpisodeVO tvEpisodeVO) {
        QueryWrapper<TvEpisode> wrapper = this.getWrapper(tvEpisodeVO);
        return this.getBaseMapper().selectTvEpisodeList(page, wrapper);
    }

    @Override
    public long countByTvSeasonId(Integer tvSeasonId) {
        return tvEpisodeService.count(new QueryWrapper<TvEpisode>().eq("season_id", tvSeasonId));
    }

    @Override
    public long countByTvId(Integer tvId) {
        return tvEpisodeService.count(new QueryWrapper<TvEpisode>().eq("tv_id", tvId));
    }

    @Override
    @Transactional
    public void setSeasonNumber(EpisodeSetSeasonNumberRequestVO episodeSetSeasonNumberRequestVO) {
        TvEpisode tvEpisode = tvEpisodeService.getById(episodeSetSeasonNumberRequestVO.getId());

        TvSeason tvSeason = tvSeasonService.getByTvIdAndNumber(tvEpisode.getTvId(), episodeSetSeasonNumberRequestVO.getNumber());

        List<MovieFile> movieFileList = movieFileService.selectByTvEpisodeId(tvEpisode.getId());
        for (MovieFile movieFile : movieFileList) {
            movieFile.setTvSeasonId(tvSeason.getId());
            movieFileService.updateById(movieFile);
        }
        tvEpisode.setSeasonId(tvSeason.getId());
        tvEpisodeService.updateById(tvEpisode);

    }

    @Nullable
    @Override
    public ResponseEntity<byte[]> getPosterResponse(Integer tvEpisodeId, Integer width, Double quality) {
        MovieFile movieFile = movieFileService.getByTvEpisodeIdAndType(tvEpisodeId, MovieFileTypeEnum.POSTER);
        if (movieFile == null) {
            movieFile = movieFileService.getByTvEpisodeIdAndType(tvEpisodeId, MovieFileTypeEnum.MOVIE_IMAGE);
        }

        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }

        MovieFile movieFileVideo = movieFileService.getByTvEpisodeIdAndType(tvEpisodeId, MovieFileTypeEnum.VIDEO);
        MoviePreview moviePreview = moviePreviewService.getByMovieFileIdAndRole(movieFileVideo.getId(), MoviePreviewRoleEnum.PART);

        if (moviePreview != null) {
            ResponseEntity<byte[]> response = resourceService.getImageByteData(moviePreview.getUuid(), width, quality);

            if (!response.hasBody()) {
                moviePreview = moviePreviewService.getByMovieFileIdAndRole(movieFileVideo.getId(), MoviePreviewRoleEnum.PREVIEW);
                if (moviePreview != null) {
                    response = resourceService.getImageByteData(moviePreview.getUuid(), width, quality);
                }
            }
            return response;
        }
        return null;
    }

    @Nullable
    @Override
    public ResponseEntity<byte[]> getBackgroundResponse(Integer tvEpisodeId, Integer width, Double quality) {
        MovieFile movieFile = movieFileService.getByTvEpisodeIdAndType(tvEpisodeId, MovieFileTypeEnum.BACKGROUND);
        if (movieFile == null) {
            movieFile = movieFileService.getByTvEpisodeIdAndType(tvEpisodeId, MovieFileTypeEnum.JACKET_IMG);
        }
        if (movieFile == null) {
            movieFile = movieFileService.getByTvEpisodeIdAndType(tvEpisodeId, MovieFileTypeEnum.MOVIE_IMAGE);
        }
        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }
        return null;
    }

    @Override
    public void edit(TvEpisodeUpdateRequestVO tvEpisodeUpdateRequestVO) {
        if (CollectionUtils.size(tvEpisodeUpdateRequestVO.getIdList()) == 1) {
            TvEpisode tvEpisode = BeanUtils.copy(tvEpisodeUpdateRequestVO, TvEpisode.class);
            Integer movieId = tvEpisodeUpdateRequestVO.getIdList().get(0);
            tvEpisode.setId(movieId);
            tvEpisode.setTitle(tvEpisodeUpdateRequestVO.getTitle());
            tvEpisode.setOriginalTitle(tvEpisodeUpdateRequestVO.getOriginalTitle());
            tvEpisode.setPlot(tvEpisodeUpdateRequestVO.getPlot());
            tvEpisodeService.updateOneAndClearCache(tvEpisode);
        }
    }

    @Override
    public void updateOneAndClearCache(TvEpisode tvEpisode) {
        tvEpisodeService.updateById(tvEpisode);
//        tvEpisodeService.clearCache(tvEpisode.getId());
    }

    @Override
    public String generateNfoText(Integer tvEpisodeId) {
        try {

            HttpServletRequest request = SpringContextUtils.getRequest();
            boolean isWebdav;
            if (request != null) {
                if (StringUtils.contains(request.getRequestURI(), "webdav")) {
                    isWebdav = true;
                } else {
                    isWebdav = false;
                }
            } else {
                isWebdav = false;
            }


            TvEpisode tvEpisode = tvEpisodeService.getById(tvEpisodeId);
            Tv tv = tvService.getById(tvEpisode.getTvId());
            TvEpisodeNfoXmlVO tvEpisodeNfoXmlVO = TvEpisodeNfoXmlVO.from(tvEpisode);
            //TODO 获取国家名字
//            String chinese = BaseDataService.getChinese(tvEpisode.getOriginalLanguage());
//            if (StringUtils.isNotEmpty(chinese)) {
//                tvEpisodeNfoXmlVO.setCountry(List.of(chinese));
//            }


//            tvEpisodeNfoXmlVO.setDirector(tvEpisode.getProducer().stream().filter(v -> RoleUtils.isDirector(v.getRole())).map(TvProducer::getName).toList());
//            tvEpisodeNfoXmlVO.setCredits(tvEpisode.getProducer().stream().filter(v -> RoleUtils.isWriter(v.getRole())).map(TvProducer::getName).toList());

            TvSeason tvSeason = tvSeasonService.getById(tvEpisode.getSeasonId());
            tvEpisodeNfoXmlVO.setOriginalTitle(tvEpisode.getOriginalTitle());
            tvEpisodeNfoXmlVO.setShowTitle(tvEpisode.getTitle());
            tvEpisodeNfoXmlVO.setSeason(tvSeason.getNumber());
            tvEpisodeNfoXmlVO.setEpisode(tvEpisode.getNumber());
            List<TvActor> tvEpisodeActors = tvActorService.selectAllActorByTvSeasonId(tvSeason.getId());
            List<TvProducer> tvEpisodeProducers = tvProducerService.selectAllByTvSeasonId(tvSeason.getId());


            List<UniqueidXmlVO> uniqueidXmlVOList = new ArrayList<>();
//            if (tvEpisode.getTmdbId() != null) {
//                UniqueidXmlVO tmdb = new UniqueidXmlVO();
//                tmdb.setType("tmdb");
//                tmdb.setIsDefault(true);
//                tmdb.setValue(tvEpisode.getTmdbId().toString());
//                uniqueidXmlVOList.add(tmdb);
//            }
            if (CollectionUtils.isEmpty(uniqueidXmlVOList)) {
                UniqueidXmlVO uniqueidXmlVO = new UniqueidXmlVO();
                uniqueidXmlVO.setType("unknown");
                uniqueidXmlVO.setValue(tvEpisode.getId().toString());
                uniqueidXmlVOList.add(uniqueidXmlVO);
            }

            tvEpisodeNfoXmlVO.setUniqueidList(uniqueidXmlVOList);


            tvEpisodeNfoXmlVO.setDirectors(tvEpisodeProducers.stream()
                    .filter(v -> RoleUtils.isDirector(v.getRole()))
                    .map(v -> {
                        DirectorXmlVO directorXmlVO = new DirectorXmlVO();
                        directorXmlVO.setTmdbid(v.getTmdbId() != null ? v.getTmdbId().toString() : null);
                        directorXmlVO.setValue(v.getName());
                        return directorXmlVO;
                    }).toList());
            tvEpisodeNfoXmlVO.setCredits(tvEpisodeProducers.stream()
                    .filter(v -> RoleUtils.isWriter(v.getRole()))
                    .map(v -> {
                        CreditsXmlVO creditsXmlVO = new CreditsXmlVO();
                        creditsXmlVO.setTmdbid(v.getTmdbId() != null ? v.getTmdbId().toString() : null);
                        creditsXmlVO.setValue(v.getName());
                        return creditsXmlVO;

                    })
                    .toList());
            tvEpisodeNfoXmlVO.setActor(tvEpisodeActors.stream().map(v -> {
                MovieActorXmlVO copy = BeanUtils.copy(v, MovieActorXmlVO.class);
                copy.setTmdbid(v.getTmdbId() != null ? v.getTmdbId().toString() : null);
                ThumbXmlVO thumb = new ThumbXmlVO();
                if (isWebdav) {
                    String preview = getHead(request) + "/.actors/" + URLUtils.encode(v.getName()) + ".webp";
//                        thumb.setPreview(preview);
                    thumb.setValue(preview);
                    copy.setThumb(thumb);
                }


                return copy;
            }).collect(Collectors.toList()));
            tvEpisodeNfoXmlVO.setPlot(StringUtils.isNotEmpty(tvEpisode.getPlot()) ? tvEpisode.getPlot() : tvEpisode.getOutline());
            tvEpisodeNfoXmlVO.setDateAdded(DateUtils.format(tvEpisode.getCreateTime()));

            MovieFile videoFile = movieFileService.getByTvEpisodeIdAndType(tvEpisodeId, MovieFileTypeEnum.VIDEO);

            FileInfoXmlVO fileInfoXmlVO = new FileInfoXmlVO();
            fileInfoXmlVO.setAudio(audioInfoService.selectByMovieFileId(videoFile.getId()).stream().map(AudioInfoXmlVO::from).toList());
            fileInfoXmlVO.setVideo(VideoInfoXmlVO.from(videoInfoService.getByMovieFileId(videoFile.getId())));
            fileInfoXmlVO.setSubtitle(subtitleInfoService.selectByMovieId(videoFile.getId()).stream().map(SubtitleInfoXmlVO::from).toList());
            tvEpisodeNfoXmlVO.setFileInfoXmlVO(java.util.Collections.singletonList(fileInfoXmlVO));
            List<ThumbXmlVO> thumbXmlVOList = new ArrayList<>();

            int posterIndex = 0;
            List<MovieFile> movieFiles = movieFileService.selectByTvEpisodeId(tvEpisodeId);


            for (MovieFile file : movieFiles) {
                if (file.getTvEpisodeId() == null) {
                    continue;
                }


                file.setTv(tv);
                file.setTvSeason(tvSeason);
                file.setTvEpisode(tvEpisode);
                if (file.getMovieFileTypeEnum() == MovieFileTypeEnum.POSTER) {
                    if (isWebdav) {
                        ThumbXmlVO thumbXmlPoster = new ThumbXmlVO();
                        thumbXmlPoster.setAspect("poster");
                        String thirdFileName = file.getThirdFileName(posterIndex++);
                        String preview = getHead(request) + "/" + thirdFileName;
                        thumbXmlPoster.setValue(preview);
                        thumbXmlVOList.add(thumbXmlPoster);
                    }
                }
            }


            tvEpisodeNfoXmlVO.setThumbXmlVO(thumbXmlVOList);
            XmlMapper xmlMapper = new XmlMapper();
            xmlMapper.configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true);
            return xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(tvEpisodeNfoXmlVO);
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void checkAndRecoveryData(Integer id) {
        List<MovieFile> movieFiles = movieFileService.selectByTvEpisodeId(id);
        for (MovieFile movieFile : movieFiles) {
            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.LOCAL) {
                boolean isExist;
                File target = new File(movieFile.getFilePath());
                isExist = target.exists();
                File tmpFile = new File(movieFile.getFilePath() + ".tmp");
                try {
                    if (!isExist) {
                        //恢复数据
                        Long fileSize = movieFile.getFileSize();
                        long index = 0;
                        tmpFile.getParentFile().mkdirs();
                        if (!tmpFile.exists()) {
                            tmpFile.createNewFile();
                        }
                        try (RandomAccessFile randomAccess = new RandomAccessFile(tmpFile, "rw")) {
                            randomAccess.setLength(fileSize);
                            while (true) {
                                long to = Math.min(index + 32 * 1024 * 1024L, fileSize - 1);
                                byte[] bytes = movieFileService.readByteRange(movieFile, index, to);

                                randomAccess.seek(index);
                                randomAccess.write(bytes);
                                index = to;
                                if (to >= fileSize - 1) {
                                    break;
                                }
                            }

                        }

                        tmpFile.renameTo(target);
                    }
                } catch (Exception e) {
                    if (!isExist) {
                        tmpFile.delete();
                    }
                    log.error("error is ", e);
                }
            }

        }
    }
}




