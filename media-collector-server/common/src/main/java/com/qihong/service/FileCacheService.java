package com.qihong.service;

import com.google.common.cache.*;
import com.qihong.exception.ServiceException;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.FileCompareObj;
import com.qihong.utils.DateUtils;
import com.qihong.utils.FileUtils;
import com.qihong.utils.UuidUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.index.qual.NonNegative;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.attribute.FileTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

@Slf4j
public abstract class FileCacheService {
    @Autowired
    private IConfigService configService;

//    public static void main(String[] args) {
//        File file = new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\1e0f4826055b57251737dce3ba6432ef");
//
//        System.out.println(file.lastModified());
//        System.out.println(DateUtils.parse("2024-01-01 00:00:00").getTime());
//        System.out.println(file.lastModified() - DateUtils.parse("2024-01-01 00:00:00").getTime());
//        System.out.println((file.lastModified() - DateUtils.parse("2024-01-01 00:00:00").getTime()) / 1000 / 60);
//    }

    @Value("${cache.path:}")
    private String cachePath;


    private File cacheFile;
    private LoadingCache<String, File> cache = CacheBuilder.newBuilder()
            //缓存10240MB 10GB
            .maximumWeight(getCache() * 1024 * 1024 * 1024L)
            .weigher(new Weigher<String, File>() {

                @Override
                public @NonNegative int weigh(String key, File value) {
//                    int i = (int) value.length() + ((int) ((value.lastModified() - new Date().getTime()) / 1000 / 60));
//
//                    if (i < 0) {
//                        return (int) value.length();
//                    }
//                    return i;
                    return (int) value.length();
                }
            })
            .removalListener(notification -> {
                File value = notification.getValue();
                RemovalCause cause = notification.getCause();
                if (value != null && value.exists()) {
                    try {
                        log.info("缓存清除：{},last Modify Time :{},cause:{}", value.toPath(), DateUtils.format(new Date(value.lastModified())), cause);
                        Files.delete(value.toPath());
                    } catch (IOException e) {
                        log.error("error  is", e);
                    }
//                    value.delete();
                }
            })
            .build(new CacheLoader<>() {
                @Override
                public File load(String key) {
                    File file = new File(getCacheDirectory(), key);
                    if (file.exists()) {
                        return file;
                    }
                    return null;
                }
            });

    abstract String getDirectory();


    private File getCacheDirectory() {


        if (cacheFile == null) {
            File tempFile = StringUtils.isEmpty(getDirectory()) ? new File("cache") : new File("cache", getDirectory());
            String cacheDir = cachePath;
            if (StringUtils.isEmpty(cacheDir)) {

                ConfigVo cachePath = configService.getValue(SystemKeyEnum.SYSTEM.section, "cachePath");
                if (cachePath == null) {
                    return tempFile;
                }
                cacheDir = cachePath.getValue();
            }

            if (StringUtils.isEmpty(cacheDir)) {
                return tempFile;
            }

            File file = StringUtils.isEmpty(getDirectory()) ? new File(cacheDir) : new File(cacheDir, getDirectory());
            file.mkdirs();
            if (!file.exists()) {
                cacheFile = tempFile;
                return tempFile;
            }
            cacheFile = file;
            return file;
        }
        return cacheFile;
    }


    /**
     * 缓存大小 单位GB
     */
    abstract int getCache();

    @PostConstruct
    public void init() {
        //初始化缓存
        log.info("正在初始化文件缓存:{}", getCacheDirectory());
        //初始化目录中的缓存
        File[] files = getCacheDirectory().listFiles();
        if (ArrayUtils.isEmpty(files)) {
            log.info("初始化文件缓存结束");
            return;

        }
        log.info("共有{}个文件缓存", files.length);
        List<FileCompareObj> filesList = Arrays.stream(files)
                .filter(File::isFile)
                .parallel()
                .map(FileCompareObj::from)
                //按时间排序
                .sorted(Comparator.comparingLong(FileCompareObj::getLastModified)).toList();
        for (FileCompareObj fileObj : filesList) {
            get(fileObj.getFile().getName());
        }
        log.info("初始化文件缓存结束");
    }

//    public boolean contain(String key) {
//        File file = cache.get(key);
//        return file != null;
//    }

    public File get(String key) {
        try {
            return cache.get(key);
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    public byte[] getBytes(String key) {
        File file = get(key);
        if (file != null) {
            refreshLastTime(file);
            return FileUtils.toBytes(file);
        } else {
            return null;
        }

    }

    public void put(String key, byte[] data) {
        getBytes(key, (k) -> data);
    }

    public byte[] getBytes(String key, Function<String, byte[]> generator) {

        try {
            File file = cache.get(key, () -> {
                log.info("尝试获取:{}", key);
                byte[] apply;
                apply = generator.apply(key);
                if (ArrayUtils.isEmpty(apply)) {
                    return null;
                }
                File cacheFile = getCacheFile(key);
                FileUtils.write(apply, cacheFile);
                log.info("添加一个文件缓存：{}", cacheFile.getAbsolutePath());
                return cacheFile;
            });

            if (file != null) {
                return FileUtils.toBytes(file);
            }
            return null;
        } catch (Exception e) {
            log.error("key is {},error is ", key, e);
            return null;
        }

    }

    public File getFileWithBytes(String key, Function<String, byte[]> generator) {
        try {
            File file = cache.get(key, () -> {
                byte[] apply = generator.apply(key);
                if (apply == null) {
                    log.error("获取错误");
                    return null;
                }
                File cacheFile = getCacheFile(key);
                FileUtils.write(apply, cacheFile);
                log.info("添加一个文件缓存：{}", cacheFile.getAbsolutePath());
                return cacheFile;
            });
            refreshLastTime(file);
            return file;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    public File getFileWithOutStream(String key, Function<OutputStream, Void> generator) {
        try {
            log.info("获取缓存：{}", key);
            File file = cache.get(key, () -> {
                log.info("生成缓存：{}", key);
                File tempFile = File.createTempFile(UuidUtils.getStringUuid(), ".temp");
                tempFile.deleteOnExit();

                File cacheFile = getCacheFile(key);
                try (FileOutputStream fileOutputStream = new FileOutputStream(tempFile)) {
                    generator.apply(fileOutputStream);

                    if (tempFile.length() <= 0) {
                        throw new ServiceException("为获取到数据");
                    }
                    log.info("添加一个文件缓存：{}", cacheFile.getAbsolutePath());
                    FileUtils.copy(tempFile, cacheFile);
                    return cacheFile;
                } catch (Exception e) {
                    log.error("获取错误");
                    return null;
                }


            });
            refreshLastTime(file);
            return file;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    public File getFileWithTempFile(String key, Function<String, File> generator) {
        try {
            File file = cache.get(key, () -> {
                File apply = generator.apply(key);
                if (apply == null) {
                    return null;
                }
                File cacheFile = getCacheFile(key);
                try {
                    Files.move(apply.toPath(), cacheFile.toPath());
                } catch (FileAlreadyExistsException e) {
                    return cacheFile;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                log.info("添加一个文件缓存：{}", cacheFile.getAbsolutePath());
                return cacheFile;
            });
            refreshLastTime(file);
            return file;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }

    }


    private static void refreshLastTime(File file) {
        try {
            if (file == null) {
                return;
            }
            Files.setLastModifiedTime(file.toPath(), FileTime.fromMillis(System.currentTimeMillis()));
        } catch (Exception e) {
            log.error("error  is ", e);
        }
    }

    public void changeCacheFile() {
        cacheFile = null;
    }

    private File getCacheFile(String key) {
        return new File(getCacheDirectory(), key);
    }
}
