package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.Weigher;
import com.qihong.common.task.FfmpegTask;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.interceptor.LogInterceptor;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Resource;
import com.qihong.model.entity.ResourceBackup;
import com.qihong.model.enums.BackupFileTypeEnum;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.model.enums.ResourceTypeEnum;
import com.qihong.model.mapper.ResourceMapper;
import com.qihong.model.vo.TaskHandleRef;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.ImageUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 *
 */
@Service
@Slf4j
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, Resource>
        implements IResourceService {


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
    private ResourceRecoveryService resourceRecoveryService;


    @Autowired
    private FfmpegService ffmpegService;
    /**
     * 缓存大小 单位（mb
     */
    @Value("${resource.cache.size.mb:50}")
    private Integer cacheMemoryMb;

    private LoadingCache<String, Resource> cache;

    @Autowired
    private ILibraryService libraryService;

    @Override
    public ResponseEntity<byte[]> getVideoPreviewByteData(String uuid) {
        //添加本地缓存
        byte[] data = bigFileCacheService.getBytes(uuid);
        if (data == null) {
            Resource resource = resourceService.getByUuid(uuid);
            if (resource == null || StringUtils.isEmpty(resource.getData())) {
                return null;
            }
            data = Base64.decodeBase64(resource.getData());
        }
        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("video/webm"))
                .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
                .body(data);
    }


    /**
     * 不通过缓存获取
     */
    @Override
    public Resource getByUuidNotCache(String uuid) {
        return resourceService.getOne(new QueryWrapper<Resource>().select("id", "uuid", "type", "source_type", "file_size").eq("uuid", uuid));
    }

    @Override
    public long getFileSize(String uuid) {
        Resource one = resourceService.getOne(new QueryWrapper<Resource>().select("file_size").eq("uuid", uuid));
        if (one == null) {
            return 0L;
        }
        return one.getFileSize() != null ? one.getFileSize() : 0L;
    }

    @Override
    public InputStream getResourceInputStream(String uuid) {
        Resource resource = resourceService.getByUuidNotCache(uuid);

        if (Objects.equals(resource.getType(), 1)) {
//        if (true) {
            resource = resourceService.getByUuid(uuid);
            byte[] bytes = Base64.decodeBase64(resource.getData());
            return new ByteArrayInputStream(bytes);
        }
        try {
            //文件存储获取或者备份动态获取
            switch (resource.getSourceTypeEnum()) {
                case MOVIE_FILE -> {
                    MovieFile movieFile = movieFileService.getByUuid(uuid);

                    if (FileUtils.isExist(movieFile.getFilePath())) {
                        return new FileInputStream(movieFile.getFilePath());
                    } else {
                        //通过备份动态获取
                        ResourceBackup resourceBackup = resourceBackupService.getByUuidAndFileType(uuid, BackupFileTypeEnum.MOVIE_FILE.getType());
                        if (!Objects.equals(resourceBackup.getUploadStatus(), 2)) {
                            throw new RuntimeException("未备份的文件");
                        }
                        return this.baiDuYunService.getFileInputStream(uuid, BackupFileTypeEnum.MOVIE_FILE.getType());
                    }

                }
                default -> throw new RuntimeException("未知的类型");

            }
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }


    }

    @Override
    public ResponseEntity<byte[]> getVideoPreviewMp4ByteData(String gifUuid, Double duration) {
        //添加本地缓存
        byte[] data = bigFileCacheService.getBytes(gifUuid + "type-mp4", (key) -> {

            Resource resource = resourceService.getByUuid(gifUuid);
            if (resource == null) {
                return null;
            }
            byte[] resByte = Base64.decodeBase64(resource.getData());
            //webm转mp4
            File mp4File = FileUtils.createTempFile(UUID.randomUUID().toString(), ".mp4");
            CountDownLatch cdl = new CountDownLatch(1);
            FfmpegTask ffmpegTask = ffmpegService.convertWebmToMp4(resByte, duration, mp4File)
                    .successHandle(v -> cdl.countDown());

            asyncHandleService.runSlowFfmpegTask(ffmpegTask);
            try {
                cdl.await();
                return FileUtils.toBytes(mp4File);

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("video/mp4"))
                .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
                .contentLength(data.length)
                .header("Accept-Ranges", "bytes")
                .body(data);
    }


    @Override
    public ResponseEntity<byte[]> getVideoPreviewGifByteData(String gifUuid, Integer width, Double duration) {
        //添加本地缓存
        byte[] data = bigFileCacheService.getBytes(gifUuid + "-type-gif-" + width, (key) -> {

            Resource resource = resourceService.getByUuid(gifUuid);
            if (resource == null) {
                return null;
            }
            byte[] resByte = Base64.decodeBase64(resource.getData());
            //webm转gif
            File gifFile = FileUtils.createTempFile(UUID.randomUUID().toString(), ".gif");
            CountDownLatch cdl = new CountDownLatch(1);
            FfmpegTask ffmpegTask = ffmpegService.convertWebmToGif(resByte, width, duration, gifFile)
                    .successHandle(v -> cdl.countDown());

            asyncHandleService.runSlowFfmpegTask(ffmpegTask);
            try {
                cdl.await();
                return FileUtils.toBytes(gifFile);

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("image/gif"))
                .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
                .contentLength(data.length)
                .header("Accept-Ranges", "bytes")
                .body(data);
    }

    @Override
    public ResponseEntity<byte[]> getImageByteData(String uuid, Integer width, Double quality) {
        if (StringUtils.isEmpty(uuid)) {

            return ResponseEntity.notFound().build();
        }
        //添加本地缓存
        String cacheId = DigestUtils.md5Hex(uuid + "?" + LogInterceptor.getQuery());
        byte[] data = commonFileCacheService.getBytes(cacheId, key -> {
            TaskHandleRef<byte[]> taskHandleRef = new TaskHandleRef<>(1, null);
            Resource resource = resourceService.getByUuid(uuid);
            if (resource == null || StringUtils.isEmpty(resource.getData())) {
                return null;
            }
            byte[] bytes = Base64.decodeBase64(resource.getData());
            taskHandleRef.setData(bytes);
            asyncHandleService.runFastFfmpegTask(new BaseTask<byte[]>() {
                @Override
                public byte[] task() throws InterruptedException {
                    //图片处理
                    return ImageUtils.resizeImageByFfmpeg(taskHandleRef.getData(), width, quality);
                }

                @Override
                public String getTaskName() {
                    return "图片转换任务";
                }
            }.successHandle(o -> {
                taskHandleRef.setData(o);
                taskHandleRef.countDown();
            }).errorHandle(o -> taskHandleRef.countDown()));

            taskHandleRef.await(60, TimeUnit.SECONDS);
            return taskHandleRef.getData();
        });

        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
                .body(data);
    }

    @Override
    public boolean saveBatch(Collection<Resource> entityList, int batchSize) {
        getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @PostConstruct
    public void init() {
        cache = CacheBuilder.newBuilder()
                //最大权重 此处权重用字节数量代替
                .maximumWeight(1024L * 1024 * cacheMemoryMb)
                //计算权重 - 获取resource字节
                .weigher((Weigher<String, Resource>) (s, resource) -> {
                    if (resource.getData() == null) {
                        return 0;
                    }
                    return resource.getData().getBytes(StandardCharsets.UTF_8).length;
                })
//                .softValues()
//            .expireAfterWrite(5L, TimeUnit.MINUTES)
                .build(new CacheLoader<>() {

                    @Override
                    public Resource load(@NotNull String key) {

                        Resource resource = resourceService.getOne(new QueryWrapper<Resource>().eq("uuid", key));
                        if (resource == null) {
                            return null;
                        }
                        //数据库存储
                        if (Objects.equals(resource.getType(), 1) && StringUtils.isNotEmpty(resource.getData())) {
                            return resource;
                        }
                        //只有影片文件无法生成
                        switch (resource.getSourceTypeEnum()) {
                            case MOVIE_FILE -> {
                                String base64 = FileUtils.toBase64(resource.getFilePath());
                                if (!StringUtils.isEmpty(base64)) {
                                    resource.setData(base64);
                                    return resource;
                                }
                            }
                        }

                        log.info("尝试生成：{}", resource);
                        resource.setData(FileUtils.toBase64ByBytes(resourceRecoveryService.tryToRecoveryData(resource)));
                        if (StringUtils.isEmpty(resource.getData())) {
                            log.info("生成失败：{}", resource);
                            return null;
                        }
                        return resource;


                    }
                });
    }


    @Override
    @Transactional
    public Resource newResource(ResourceSourceTypeEnum resourceSourceTypeEnum, String uuid, byte[] movieImageData, String suffixName) {
        if (StringUtils.isEmpty(uuid)) {
            throw new RuntimeException("uuid 不能为空");
        }
        resourceService.removeByUuid(uuid);
        Resource resource = new Resource();
        resource.setUuid(uuid);
        resource.setFileSize((long) movieImageData.length);
        resource.setData(Base64.encodeBase64String(movieImageData));
        resource.setSuffix(suffixName);
        resource.setType(ResourceTypeEnum.DB.getType());
        resource.setSourceType(resourceSourceTypeEnum.getType());
        resourceService.save(resource);
        return resource;
    }


    @Override
    @Transactional
    public Resource newResource(ResourceSourceTypeEnum resourceSourceTypeEnum, String uuid, File file) {
        if (StringUtils.isEmpty(uuid)) {
            throw new RuntimeException("未知的uuid");
        }
        resourceService.removeByUuid(uuid);
        Resource resource = Resource.newResource(resourceSourceTypeEnum, uuid, file);
        resourceService.save(resource);
        return resource;
    }

    @Override
    public void newResource(ResourceSourceTypeEnum resourceSourceTypeEnum, String uuid) {
        resourceService.newResource(resourceSourceTypeEnum, uuid, null);
    }

    @Override
    public long countByUuid(String uuid) {
        return resourceService.count(new QueryWrapper<Resource>().eq("uuid", uuid));
    }

    @Override
    public Resource getByUuid(String uuid) {
        try {
            Resource resource = cache.get(uuid);
            if (StringUtils.isEmpty(resource.getData())) {
                throw new RuntimeException("未找到数据");
            }
            switch (resource.getSourceTypeEnum()) {
                case COLLECTION -> cache.invalidate(uuid);
            }

            return resource;
        } catch (IllegalStateException e) {
            log.error("{}", e.getMessage());
            return null;
        } catch (CacheLoader.InvalidCacheLoadException e) {
            log.error("未找到key:{}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    @Override
    public boolean updateById(Resource entity) {
        boolean b = super.updateById(entity);
        cache.invalidate(entity.getUuid());
        return b;
    }

    @Override
    public void removeByUuid(String uuid) {
        if (StringUtils.isEmpty(uuid)) {
            return;
        }
        resourceService.remove(new QueryWrapper<Resource>().eq("uuid", uuid));
        cache.invalidate(uuid);

    }

    @Override
    public File getTempFile(Integer libraryId, String uuid, String suffix) {
        File tempFile = new File("/tmp");

        Library library = libraryService.getById(libraryId);

        if (!StringUtils.isEmpty(library.getCacheFilePath())) {
            File file = new File(library.getCacheFilePath());
            if (file.getParentFile().exists()) {
                FileUtils.mkdirDirectory(file);
                tempFile = file;
            }
        }

        return new File(tempFile, uuid + suffix);
    }
}




