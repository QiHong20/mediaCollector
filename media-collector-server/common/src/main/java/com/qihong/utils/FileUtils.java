package com.qihong.utils;

import com.google.common.collect.Lists;
import com.qihong.common.Handler;
import com.qihong.exception.ServiceException;
import com.qihong.model.entity.Tv;
import com.qihong.model.entity.TvEpisode;
import com.qihong.model.entity.TvSeason;
import com.qihong.model.vo.Directory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.mozilla.universalchardet.UniversalDetector;

import java.awt.*;
import java.io.*;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.nio.file.StandardWatchEventKinds.*;

@Slf4j
public final class FileUtils {
    private static final String[] videoFileTypes = new String[]{".mp4", ".flv", ".avi", ".mkv", ".wmv", ".rmvb", ".ts", ".rm", ".mpg", ".wm", ".m4v", ".webm", ".m2ts", ".MOV"};
    private static final String[] musicFileTypes = new String[]{".mp3", ".flac"};


    private static final String[] skipTypes = new String[]{".pszip", ".psvzip"};

    // 不使用递归
//    public static List<File> getFiles(File file, FileFilter filter) {
//        List<File> fileList = new ArrayList<>();
//        if (file.isDirectory()) {
//            File[] files = file.listFiles(filter);
//            if (files == null) {
//                return fileList;
//            }
//            for (File fileItem : files) {
//                if (fileItem.isDirectory()) {
//                    fileList.addAll(getFiles(fileItem, filter));
//                } else {
//                    fileList.add(fileItem);
//                }
//            }
//        }
//        return fileList;
//    }
    public static Directory getDirectoryFiles(File file, FileFilter filter) {
        return getDirectoryFiles(file, filter, null);
    }

    public static File createTempFile(String prefix, String suffix) {
        try {
            return File.createTempFile(prefix, suffix);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static File createTempFile() {
        return createTempFile(UuidUtils.getStringUuid(), "");
    }

    /**
     * //TODO 构建一个内存持久的树形对象
     *
     * @param file   目录
     * @param filter 过滤器
     * @return
     */
    public static Directory getDirectoryFiles(File file, FileFilter filter, Handler<Directory.FileDomain> findFileHandle) {
        Directory directory = new Directory(file);
        if (!file.isDirectory()) {
            return new Directory();
        }
        File[] files = null;
        if (filter != null) {
            files = file.listFiles(filter);
        } else {
            files = file.listFiles();
        }
        if (ArrayUtils.isEmpty(files)) {
            return directory;
        }
        for (File fileItem : files) {
            if (!(filter != null && fileItem.isDirectory())) {
                if (findFileHandle != null) {
                    findFileHandle.handle(new Directory.FileDomain(fileItem, directory));
                }
                directory.addFile(fileItem);
            }
        }
        directory.fileAddEnd();
        for (File fileItem : files) {
            if (filter != null && fileItem.isDirectory()) {
                Directory childDirectory = getDirectoryFiles(fileItem, filter, findFileHandle);
                directory.addDirectory(childDirectory);
            }
        }

//        log.info("找到文件:{}", JsonUtils.toJson(fileList));
        return directory;
    }

    public static List<File> getFiles(File file, FileFilter filter) {
        List<File> fileList = new ArrayList<>();
        List<File> directorFiles = Lists.newArrayList(file);
        if (!file.isDirectory()) {
            return fileList;
        }
        for (int i = 0; i < directorFiles.size(); i++) {
            File[] files = null;
            if (filter != null) {
                files = directorFiles.get(i).listFiles(filter);
            } else {
                files = directorFiles.get(i).listFiles();
            }
            if (files == null) {
                continue;
            }
            for (File fileItem : files) {
                if (Thread.interrupted()) {
                    throw new ServiceException("发生异常");
                }
                if (filter != null && fileItem.isDirectory()) {
                    directorFiles.add(fileItem);
                    fileList.add(fileItem);
                } else {
                    fileList.add(fileItem);
                }
            }
        }
//        log.info("找到文件:{}", JsonUtils.toJson(fileList));
        return fileList;
    }

    public static String getEncoding(File file) {
        try (InputStream is = new FileInputStream(file)) {
            UniversalDetector detector = new UniversalDetector(null);

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) > 0 && !detector.isDone()) {
                detector.handleData(buffer, 0, bytesRead);
            }
            detector.dataEnd();

            String encoding = detector.getDetectedCharset();
            detector.reset();

            return encoding;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getEncoding(String filePath) {
        return getEncoding(new File(filePath));
    }

    public static String getEncoding(byte[] data) {
        try {
            UniversalDetector detector = new UniversalDetector(null);
            detector.handleData(data, 0, data.length);
            detector.dataEnd();
            String encoding = detector.getDetectedCharset();
            detector.reset();
            return encoding;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static InputStream getInputSteam(String filePath) {
        try {
            FileInputStream fileInputStream = new FileInputStream(filePath);
            byte[] bytes = new byte[0];
            bytes = IOUtils.toByteArray(fileInputStream);
            fileInputStream.close();
            return new ByteArrayInputStream(bytes);
        } catch (IOException e) {
            log.error("error is", e);
            throw new ServiceException(e);
        }

    }

    public static boolean isExist(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }

    public static void mkdirParentFile(File file) {
        File parentFile = file.getParentFile();
        parentFile.mkdirs();
    }

    public static void mkdirDirectory(File file) {
        if (!file.exists()) {
            boolean mkdirs = file.mkdirs();
            if (!mkdirs) {
                log.error("创建文件夹失败：{}", file.getAbsolutePath());
                throw new RuntimeException("创建文件夹失败");
            }
        }
    }

    public static void mkdirDirectory(String filePath) {
        mkdirDirectory(new File(filePath));
    }


    /**
     * 替换元父文件夹
     *
     * @param file          文件地址
     * @param newParentPath 新父路径
     */
    public static File replaceParentFilePath(File file, String newParentPath) {
//        String absolutePath = file.getAbsolutePath();
//        String replace = absolutePath.replace(oldParentPath, newParentPath);
//
//        return new File(replace);
        Path path = file.toPath();
        URI uri = path.toUri();

        return new File(new File(newParentPath), uri.getPath());
    }


    public static String md5(byte[] fileData) {
        return DigestUtils.md5Hex(fileData);
    }

    public static String md5FromFile(String filePath) {

        try {
            String uuid = "";
            File file = new File(filePath);
            if (!file.exists()) {
                return "";
            }
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            MessageDigest md5 = MessageDigest.getInstance("MD5");

            try (RandomAccessFile randomAccessFile = new RandomAccessFile(filePath, "r")) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = randomAccessFile.read(buffer)) != -1) {
                    md5.update(buffer, 0, length);
                }
            }
            uuid = new String(Hex.encodeHex(md5.digest()));
            stopWatch.stop();
            log.debug("耗时：{}秒", stopWatch.getTime(TimeUnit.SECONDS));
            return uuid;
        } catch (IOException | NoSuchAlgorithmException e) {
            log.error("error is ", e);
            return "";
        } catch (Exception e) {
            log.error("error is ", e);
            return "";
        }
    }

    /**
     * 快速生成文件唯一码
     * 前1MB+之后每100M取1k+文件大小生成MD5码
     *
     * @param filePath 文件夹路径
     */
    public static String quickGenerateUuid(String filePath) {
        try {
            String uuid = "";
            File file = new File(filePath);
            if (!file.exists()) {
                return "";
            }
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
//            if (file.length() / 1024 / 1024 <= 200) {
//                uuid=DigestUtils.md5Hex(new FileInputStream(file));
//            }else{
            MessageDigest md5 = MessageDigest.getInstance("MD5");

//            log.info("文件当前是否存在:{}", FileUtils.isExist(filePath));
            try (RandomAccessFile randomAccessFile = new RandomAccessFile(filePath, "r")) {
                byte[] buffer = new byte[1024];
                int length;
                int count = 0;
                while ((length = randomAccessFile.read(buffer)) != -1) {
                    md5.update(buffer, 0, length);
                    count += length;
                    if (count / 1024 / 1024 >= 1) {
                        count = 0;
                        break;
                    }
                }
                int index = 1;
                randomAccessFile.seek(100L * (index++) * 1024 * 1024);
                while ((length = randomAccessFile.read(buffer)) != -1) {
                    md5.update(buffer, 0, length);
                    count += length;
                    if (count / 1024 >= 1) {
//                    if (count / 1024  >= 1) {
                        count = 0;
                        randomAccessFile.seek(100L * (index++) * 1024 * 1024);
                    }
                }
                md5.update(((Long) file.length()).toString().getBytes());
            }
            uuid = new String(Hex.encodeHex(md5.digest()));
//            }
            stopWatch.stop();
            log.debug("耗时：{}秒", stopWatch.getTime(TimeUnit.SECONDS));
            return uuid;
        } catch (IOException | NoSuchAlgorithmException e) {
            log.error("error is ", e);
            return "";
        } catch (Exception e) {
            log.error("error is ", e);
            return "";
        }

    }

    public static boolean isSkip(File file) {
        if (file.isDirectory()) {
            return false;
        }
        for (String skipType : skipTypes) {
            if (StringUtils.endsWithIgnoreCase(file.getName(), skipType)) {
                return true;
            }
        }
        return false;

    }

    public static boolean isVideo(File file) {
        return isVideo(file.getName());
    }

    public static boolean isVideo(String filePath) {
        for (String videoFileType : videoFileTypes) {
            if (StringUtils.endsWithIgnoreCase(filePath, videoFileType)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isMusic(File file) {
        for (String musicFileType : musicFileTypes) {
            if (StringUtils.endsWithIgnoreCase(file.getName(), musicFileType)) {
                return true;
            }
        }
        return false;
//        return file.getName().endsWith(".mp4")
//                || file.getName().endsWith(".avi")
//                || file.getName().endsWith(".mkv")
//                || file.getName().endsWith(".wmv")
//                || file.getName().endsWith(".rmvb")
//                || file.getName().endsWith(".ts");
    }

    public static boolean isImage(File file) {
        return FileUtils.isImage(file.getName());
    }

    public static boolean isImage(String filePath) {
        return StringUtils.endsWithIgnoreCase(filePath, ".jpg")
                || StringUtils.endsWithIgnoreCase(filePath, ".png")
                || StringUtils.endsWithIgnoreCase(filePath, ".webp")
                || StringUtils.endsWithIgnoreCase(filePath, ".jpeg");
    }

    public static boolean isZip(File file) {
        return StringUtils.endsWithIgnoreCase(file.getName(), ".zip");
    }

    public static boolean isPreviewSetZip(File file) {
        return StringUtils.endsWithIgnoreCase(file.getName(), ".pszip");
    }

    public static boolean isPreviewVideoSetZip(File file) {
        return StringUtils.endsWithIgnoreCase(file.getName(), ".psvzip");
    }

    public static boolean isPdf(File file) {
        return StringUtils.endsWithIgnoreCase(file.getName(), ".pdf");
    }

    public static byte[] toBytes(File file) {
        if (!file.exists()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            return IOUtils.toByteArray(fis);
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

    public static byte[] toBytes(InputStream inputStream) {
        try (inputStream) {
            return IOUtils.toByteArray(inputStream);
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }


    public static String toBase64(File file) {
        byte[] bytes = toBytes(file);
        if (bytes == null) {
            return null;
        }
        return Base64.encodeBase64String(bytes);
    }

    public static String toBase64ByBytes(byte[] data) {
        return Base64.encodeBase64String(data);
    }

    public static String toBase64(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return null;
        }
        return toBase64(new File(filePath));
    }

    public static byte[] toBytes(String filePath) {
        return toBytes(new File(filePath));
    }


    public static boolean isSubtitle(File file) {
        return isSubtitle(file.getName());
    }

    public static boolean isSubtitle(String filePath) {
        return StringUtils.endsWithIgnoreCase(filePath, ".srt")
                || StringUtils.endsWithIgnoreCase(filePath, ".ass")
                || StringUtils.endsWithIgnoreCase(filePath, ".ssa");
    }

    public static boolean isNfo(File file) {
        return StringUtils.endsWithIgnoreCase(file.getName(), ".nfo");
    }

    public static boolean isNfo(String fileName) {
        return StringUtils.endsWithIgnoreCase(fileName, ".nfo");
    }

    public static boolean isFanart(File file) {
        return isImage(file) && file.getName().contains("fanart");
    }

    public static boolean isLyrics(File file) {
        return file.getName().contains("lyrics") || file.getName().endsWith("lrc") || file.getName().endsWith("LRC");
    }

    public static boolean isPoster(File file) {
        return isImage(file) && file.getName().contains("poster");
    }

    public static boolean isPoster(String fileName) {
        return isImage(fileName) && fileName.contains("poster");
    }

    public static boolean isBackground(String fileName) {
        return isImage(fileName) && fileName.contains("background");
    }

    public static boolean isFanart(String fileName) {
        return isImage(fileName) && fileName.contains("fanart");
    }

    public static boolean isJacketImg(String fileName) {
        return isImage(fileName) && fileName.contains("jacketImg");
    }

    public static boolean isLogo(File file) {
        return isImage(file) && StringUtils.containsIgnoreCase(file.getName(), "logo") && !StringUtils.containsIgnoreCase(file.getName(), "clearlogo");
    }


    public static boolean isClearLogo(File file) {
        return isImage(file) && StringUtils.containsIgnoreCase(file.getName(), "clearlogo");
    }

    public static boolean isBanner(File file) {
        return isImage(file) && StringUtils.containsIgnoreCase(file.getName(), "banner");
    }

    public static boolean isKeyart(File file) {
        return isImage(file) && StringUtils.containsIgnoreCase(file.getName(), "keyart");
    }

    public static boolean isThumb(File file) {
        return isImage(file) && StringUtils.containsIgnoreCase(file.getName(), "thumb");
    }

    public static boolean isDisc(File file) {
        return isImage(file) && StringUtils.containsIgnoreCase(file.getName(), "disc");
    }

    public static boolean isVideoOrDirectory(File file) {
        return isVideo(file) || file.isDirectory();
    }

    public static boolean isFileOrDirectory(File file) {
        return file.isFile() || file.isDirectory();
    }

    public static String getPrefixName(File file) {
        if (!file.getName().contains(".")) {
            return file.getName();
        }
        int index = file.getName().lastIndexOf(".");
        return file.getName().substring(0, index);
    }

    public static String getPrefixName(String filePath) {
        return getPrefixName(new File(filePath));
    }


    /**
     * 获取文件尾类型（包含点
     */
    public static String getSuffixName(String filePath) {
        if (!filePath.contains(".")) {
            return "";
        }
        int index = filePath.lastIndexOf(".");
        return filePath.substring(index);
    }

    /**
     * 获取文件尾类型（包含点
     */
    public static String getSuffixName(File file) {
        return getSuffixName(file.getName());
    }

    public static void openFile(File file) {
        try {
            Desktop.getDesktop().open(file);
        } catch (IOException e) {
            log.error("打开文件夹失败", e);
        }
    }

    public static void openFile(String filePath) {
        openFile(new File(filePath));
    }

    public static void openDirectoryAndSelectFile(File file) {
        try {
            Runtime.getRuntime().exec("explorer.exe /select," + file.getAbsolutePath());
        } catch (IOException e) {
            log.error("打开文件夹并定位文件失败", e);
        }
    }

    public static void openDirectoryAndSelectFile(String filePath) {
        openDirectoryAndSelectFile(new File(filePath));
    }

    public static Long size(String fileName) {

        File file = new File(fileName);
        return size(file);
    }

    private static Long size(File file) {
        if (file.exists()) {
            return file.length();
        }
        return 0L;
    }

    public static String toPrettyFileSize(Long fileSize) {

        String[] tails = new String[]{"B", "KB", "MB", "GB", "TB"};
        double temp = (double) fileSize;
        for (String tail : tails) {
            if (temp < 1024) {
                return String.format("%.2f%s", temp, tail);
            } else {
                temp /= 1024;
            }
        }
        return String.format("%.2f%s", temp, tails[tails.length - 1]);
    }

    /**
     * MB GB KB
     */
    public static Long prettyFileSizeToByteSize(String fileSize) {
        if (fileSize.contains("KB")) {
            String kb = StringUtils.remove(fileSize, "KB");
            return Integer.parseInt(kb) * 1024L;

        } else if (fileSize.contains("MB")) {
            String kb = StringUtils.remove(fileSize, "MB");
            return Integer.parseInt(kb) * 1024L * 1024;

        } else if (fileSize.contains("GB")) {
            String kb = StringUtils.remove(fileSize, "GB");
            return Integer.parseInt(kb) * 1024L * 1024 * 1024;
        } else {
            throw new RuntimeException("未知的文件大小" + fileSize);
        }
    }

    public static String getTvMovieFileHead(Tv tv, TvSeason tvSeason, TvEpisode tvEpisode) {
        return "%s - S%02dE%02d - %s".formatted(tv.getTitle(), tvSeason.getNumber(), tvEpisode.getNumber(), tvEpisode.getTitle());
    }

    /**
     * 返回一个可以被文件系统保存的文件名
     *
     * @param title 原文件名
     * @return 修改后的文件名
     */
    public static String getCanSaveFileName(String title) {

        if (title == null) {
            return null;
        }

        String target = title;
        target = target.replace("\\", "");
        target = target.replace("/", "");
        target = target.replace(":", "");
        target = target.replace("?", "");
        target = target.replace("*", "");
        target = target.replace("<", "");
        target = target.replace(">", "");
        target = target.replace("|", "");
        target = target.replace("...", "");
        return StringUtils.trim(StringUtils.substring(target, 0, 80));

    }

//    public static void main(String[] args) {
//        String canSaveFileName = getCanSaveFileName("\\\\192.168.1.53\\xxx\\漫画\\もつあき\\[转尾巴猫汉化] [ハムスターの煮込み (もつあき)] かっこつけてエロいことに興味ないフリしてたら俺のほうが先に好きだった幼馴染をエロ猿の友達に取られるお話 ");
//        log.info(canSaveFileName);
//
//    }

    private static void batchRegister(List<Path> paths, WatchService watchService) throws IOException {
        for (Path path : paths) {
            path.register(
                    watchService,
                    ENTRY_CREATE,
                    ENTRY_DELETE,
                    ENTRY_MODIFY);

            Files.walkFileTree(path, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs)
                        throws IOException {
                    dir.register(watchService, ENTRY_CREATE, ENTRY_DELETE, ENTRY_MODIFY);
                    return FileVisitResult.CONTINUE;
                }

            });
        }
    }

    public static WatchService watchPaths(Collection<String> pathList,
                                          WatchService watchService,
                                          Handler<File> onCreate,
                                          Handler<File> onDelete,
                                          Handler<File> onModify) throws IOException, InterruptedException {

        List<Path> paths = pathList.stream().map(File::new).filter(File::exists).map(File::toPath).toList();
        batchRegister(paths, watchService);
        log.info("成功监听文件系统");
        WatchKey key;
        while ((key = watchService.take()) != null) {
            for (WatchEvent<?> event : key.pollEvents()) {
                WatchEvent<Path> watchEventPath = (WatchEvent<Path>) event;
                //获取文件目录
                Path filePath = (Path) key.watchable();
                //获取文件名
                Path fileName = watchEventPath.context();
                Path eventPath = filePath.resolve(fileName);
                File eventFile = eventPath.toFile();
//                if (event.count() == 1) {
                if (event.kind() == ENTRY_CREATE) {
//                    log.info("文件：{} 发生新增事件", filePath.toAbsolutePath());
                    if (eventPath.toFile().isDirectory()) {
                        log.info("文件：{} 注册事件", eventPath.toAbsolutePath());
                        eventPath.register(
                                watchService,
                                ENTRY_CREATE,
                                ENTRY_DELETE,
                                ENTRY_MODIFY);
                    }

                    onCreate.handle(eventFile);

                } else if (event.kind() == ENTRY_DELETE) {
//                    log.info("文件：{} 发生删除事件", fileName.toAbsolutePath());
                    onDelete.handle(eventFile);
                } else if (event.kind() == ENTRY_MODIFY) {
//                    log.info("文件：{} 发生修改事件", fileName.toAbsolutePath());
                    log.info("modify file:{},eventCount:{}", eventFile.getAbsolutePath(), event.count());
                    onModify.handle(eventFile);

                } else {
                    log.info("未知的类型" + event.kind());
                }
//                }

            }
            boolean reset = key.reset();
            if (!reset) {
                break;
            }
            //重新注册根目录（防止根目录被删除无法接触注册
            batchRegister(paths, watchService);
        }
        return watchService;
    }

    /**
     * 通过文件预测影片名称
     * 某些情况下返回空，代表匹配任意影片如 poster,fanart，index等
     * 否则返回 先获取.前面的文件名 再按-分隔 取第一个
     *
     * @param file 文件
     * @return 预测的影片名称
     */
    public static String getMovieName(File file) {

        String name = file.getName();
        switch (name.toLowerCase()) {
            case "poster", "fanart", "index":
                return "";
            default:
                name = FileUtils.getPrefixName(name);
                String s = StringUtils.split(name, "-")[0];
                return StringUtils.trim(s);
        }
    }

    public static String getMusicName(File file) {

        String name = file.getName();
        switch (name.toLowerCase()) {
            case "poster", "fanart", "index":
                return "";
            default:
                name = FileUtils.getPrefixName(name);
                String s = StringUtils.split(name, "-")[0];
                return StringUtils.trim(s);
        }
    }


    public static void write(byte[] data, File file) {
        FileUtils.mkdirParentFile(file);
        try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
            IOUtils.write(data, fileOutputStream);
        } catch (Exception e) {
            log.error("write异常:{}", file.getAbsolutePath());
            throw new RuntimeException(e);
        }
    }

    public static void write(InputStream fis, File file) {
        FileUtils.mkdirParentFile(file);
        try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
            IOUtils.copy(fis, fileOutputStream);
        } catch (Exception e) {
            log.error("write异常:{}", file.getAbsolutePath());
            throw new RuntimeException(e);
        }
    }

    public static void write(byte[] data, String filePath) {
        write(data, new File(filePath));
    }

    public static void write(String data, String file) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
            IOUtils.write(data, fileOutputStream, "utf-8");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public static void write(String data, File file) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
            IOUtils.write(data, fileOutputStream, "utf-8");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    /**
     * 漫画描述文件
     */
    public static boolean isCartoonInfoFile(File file) {
        return StringUtils.endsWithIgnoreCase(file.getName(), ".cartoon");
    }

    /**
     * 尝试删除空文件夹
     *
     * @param directory 文件夹
     */
    public static void tryDeleteEmptyDirectory(File directory) {
        if (directory == null) {
            return;
        }
        if (!directory.exists()) {
            return;
        }
        if (!directory.isDirectory()) {
            tryDeleteEmptyDirectory(directory.getParentFile());
            return;
        }
        try {
            File[] files = directory.listFiles();
            log.info("该文件夹剩余文件为{}个", files != null ? files.length : 0);
            if (ArrayUtils.getLength(files) == 0) {
                boolean delete = directory.delete();
                if (!delete) {
                    return;
                }
            }
            tryDeleteEmptyDirectory(directory.getParentFile());
        } catch (Exception e) {
            log.error("file is {},error is ", directory, e);
        }
    }

    public static void tryDeleteEmptyDirectory(String filePath) {

        if (StringUtils.isEmpty(filePath)) {
            return;
        }
        File directory = new File(filePath);
        tryDeleteEmptyDirectory(directory);
    }

    public static String toText(File tempTargetFile) {
        return toText(tempTargetFile, StandardCharsets.UTF_8);
    }

    public static String toText(File tempTargetFile, Charset charset) {
        try (FileInputStream fis = new FileInputStream(tempTargetFile)) {
            return IOUtils.toString(fis, charset);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public static boolean isDirectory(File cartoonDirectory) {

        if (cartoonDirectory == null) {
            return false;
        }
        if (!cartoonDirectory.exists()) {
            return false;
        }
        return cartoonDirectory.isDirectory();
    }

    public static void move(File from, File to) {
        try {
            FileUtils.mkdirDirectory(to.getParentFile());
            com.google.common.io.Files.move(from, to);
        } catch (Exception e) {
            log.error("移动错误：source:{},target:{}", from, to, e);
        }
    }


    public static byte[] toBytesFromBase64(String data) {

        return Base64.decodeBase64(data);
    }

    /**
     * 创建硬链接。
     * - 如果 src 是文件，则 dest 必须是目标文件路径（包括文件名）。
     * - 如果 src 是目录，则递归为目录中的每个文件创建硬链接，保持目录结构。
     *   注意：硬链接不能用于目录，因此只处理文件。
     *
     * @param src  源文件或目录（必须存在）
     * @param dest 目标文件或目录（父目录必须存在，或可被自动创建）
     */
    public static void createHardLink(File src, File dest) {
        if (src == null || dest == null) {
            throw new IllegalArgumentException("Source and destination files cannot be null");
        }
        if (!src.exists()) {
            throw new IllegalArgumentException("Source file/directory must exist: " + src.getAbsolutePath());
        }

        if (src.isFile()) {
            // 确保目标父目录存在
            File destParent = dest.getParentFile();
            if (destParent != null && !destParent.exists()) {
                if (!destParent.mkdirs()) {
                    throw new RuntimeException("Failed to create parent directory: " + destParent.getAbsolutePath());
                }
            }
            _createHardLink(src, dest);
        } else if (src.isDirectory()) {
            // 递归处理目录
            _createHardLinkRecursive(src, dest);
        } else {
            throw new IllegalArgumentException("Unsupported file type: " + src.getAbsolutePath());
        }
    }

    private static void _createHardLinkRecursive(File srcDir, File destDir) {
        if (!destDir.exists()) {
            if (!destDir.mkdirs()) {
                throw new RuntimeException("Failed to create destination directory: " + destDir.getAbsolutePath());
            }
        }

        File[] children = srcDir.listFiles();
        if (children == null) {
            // 可能由于权限问题无法读取
            log.warn("Cannot list files in directory: {}", srcDir.getAbsolutePath());
            return;
        }

        for (File child : children) {
            File destChild = new File(destDir, child.getName());
            if (child.isFile()) {
                _createHardLink(child, destChild);
            } else if (child.isDirectory()) {
                // 递归进入子目录（注意：不创建目录的硬链接，只是创建同名目录）
                _createHardLinkRecursive(child, destChild);
            }
        }
    }

    private static void _createHardLink(File src, File dest) {
        Path srcPath = src.toPath().toAbsolutePath().normalize();
        Path destPath = dest.toPath().toAbsolutePath().normalize();

        // 检查是否在同一文件系统（NTFS 卷）上 —— 虽然 Java 不直接提供跨卷检测，
        // 但 createLink 会在跨卷时抛出异常（如 IOException: Incorrect function on Windows）
        try {
            // 如果目标已存在，先删除（可选，根据需求调整）
            if (Files.exists(destPath)) {
                log.warn("Destination already exists, deleting: {}", destPath);
                Files.delete(destPath);
            }

            Files.createLink(destPath, srcPath);
            log.debug("Hard link created: {} -> {}", destPath, srcPath);
        } catch (IOException e) {
            log.error("Failed to create hard link from {} to {}", srcPath, destPath, e);
            throw new RuntimeException("Failed to create hard link: " + e.getMessage(), e);
        }
    }

    public static void copy(File a, File b) {
        try {
            Files.copy(a.toPath(), b.toPath());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void copy(File file, OutputStream os, long start, long end) throws IOException {
        try (InputStream is = new FileInputStream(file)) {
            copy(is, os, start, end);
        }

    }

    public static void copy(InputStream is, OutputStream os, long start, long end) throws IOException {
//                IOUtils.copy(is, os);
        // 跳过起始字节
        long skippedBytes = is.skip(start);
        if (skippedBytes < start) {
            throw new IOException("无法跳过指定字节数，文件可能太小");
        }

        // 计算需要读取的字节数
        long bytesToRead = end - start + 1;
        if (bytesToRead <= 0) {
            throw new IllegalArgumentException("无效的字节范围: start=" + start + ", end=" + end);
        }

        // 使用缓冲区读取并写入输出流
        byte[] buffer = new byte[8192]; // 8KB缓冲区
        long remainingBytes = bytesToRead;
        while (remainingBytes > 0) {
            int bytesRead = is.read(buffer, 0, (int) Math.min(buffer.length, remainingBytes));
            if (bytesRead == -1) {
                break; // 文件已读完
            }
            os.write(buffer, 0, bytesRead);
            remainingBytes -= bytesRead;
        }

    }

    public static Integer getSeasonNumber(String seasonName) {

        if (seasonName.contains("第") && seasonName.contains("季")) {
            String regex = "第\\s*(\\d+)\\s*季"; // 正则表达式匹配 "第数字季"
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(seasonName);
            if (matcher.find()) {
                String number = matcher.group(1); // 提取括号内的数字

                return Integer.parseInt(number);
            } else {
                return null;
            }
        } else {
            String regex = "Season\\s*(\\d+)\\s*"; // 正则表达式匹配 "第数字季"
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(seasonName);
            if (matcher.find()) {
                String number = matcher.group(1); // 提取括号内的数字

                return Integer.parseInt(number);
            } else {
                return null;
            }
        }


    }


    public static Integer getEpisodeNumberFromEpisodeFileName(String episodeFileName) {
        String regex = "S\\d+E(\\d+)"; // 正则表达式匹配 "第数字季"

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(episodeFileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return null;
        }
    }

    /**
     * 获取海报是第几个
     * 比如 poster1.jpg 返回1
     * poster.jpg 返回0
     */
    public static int getPosterIndex(String fileName) {

        String regex = ".*poster(\\d+)\\.";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return 0;
        }
    }

    /**
     * 获取海报是第几个
     * 比如 poster1.jpg 返回1
     * poster.jpg 返回0
     */
    public static int getOtherIndex(String fileName) {

        String regex = ".*-other\\-?(\\d+)\\.";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return 0;
        }
    }
    /**
     * 获取海报是第几个
     * 比如 poster1.jpg 返回1
     * poster.jpg 返回0
     */
    public static int getInterviewIndex(String fileName) {

        String regex = ".*-interview\\-?(\\d+)\\.";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return 0;
        }
    }   /**
     * 获取海报是第几个
     * 比如 poster1.jpg 返回1
     * poster.jpg 返回0
     */
    public static int getVideIndex(String fileName) {

        String regex = ".*\\-?(\\d+)\\.";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return 0;
        }
    }


    /**
     * 获取海报是第几个季
     * 比如 season01-poster1.jpg 返回1
     */
    public static int getPosterSeasonNumber(String fileName) {

        String regex = "season(\\d+)-.*\\.";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return 0;
        }
    }

    /**
     * 获取海报是第几个
     * 比如 poster1.jpg 返回1
     * poster.jpg 返回0
     */
    public static int getFanartIndex(String fileName) {

        String regex = ".*fanart(\\d)\\.";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return 0;
        }
    }

    /**
     * 获取海报是第几个
     * 比如 poster1.jpg 返回1
     * poster.jpg 返回0
     */
    public static int getBackgroundIndex(String fileName) {

        String regex = ".*background(\\d)\\.";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return 0;
        }
    }

    /**
     * 获取海报是第几个
     * 比如 poster1.jpg 返回1
     * poster.jpg 返回0
     */
    public static int getJacketImgIndex(String fileName) {

        String regex = ".*jacketImg(\\d)\\."; // 正则表达式匹配 "第数字季"

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return 0;
        }
    }

    /**
     * 获取字母是第几个
     * 比如 poster1.jpg 返回1
     * poster.jpg 返回0
     */
    public static int getSubtitleIndex(String fileName) {

        String regex = ".*(\\d)\\."; // 正则表达式匹配 "第数字季"

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            String number = matcher.group(1); // 提取括号内的数字

            return Integer.parseInt(number);
        } else {
            return 0;
        }
    }

    public static boolean isOtherVideo(String movieFileName) {
        return isVideo(movieFileName) && StringUtils.contains(movieFileName, "-other");
    }
    public static boolean isInterviewVideo(String movieFileName) {
        return isVideo(movieFileName) && StringUtils.contains(movieFileName, "-interview");
    }

    public static void main(String[] args) {
        createHardLink(
                new File("C:\\myfile\\testDownload\\testTorrent"),
                new File("C:\\myfile\\testTorrent")
        );
    }
}
