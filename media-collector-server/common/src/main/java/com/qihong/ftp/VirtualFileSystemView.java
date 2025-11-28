package com.qihong.ftp;

import com.alibaba.druid.util.StringUtils;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.service.ICartoonService;
import com.qihong.service.ILibraryService;
import com.qihong.service.IMovieFileService;
import com.qihong.service.IMovieService;
import com.qihong.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ftpserver.filesystem.nativefs.impl.NameEqualsFileFilter;
import org.apache.ftpserver.ftplet.FileSystemView;
import org.apache.ftpserver.ftplet.FtpException;
import org.apache.ftpserver.ftplet.FtpFile;
import org.apache.ftpserver.ftplet.User;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

/**
 * 用户文件夹视图
 */
@Slf4j
public class VirtualFileSystemView implements FileSystemView {

    private FtpFile workingDirectory;

    private User user;

    private String rootDir;
    private String currDir;

    public VirtualFileSystemView(User user) {
        this.user = user;

        //设置当前的工作空间

        this.rootDir = "/";
        this.currDir = "/";

    }


    @Override
    public FtpFile getHomeDirectory() throws FtpException {
        return VirtualFtpFile.directory(this.rootDir);
    }

    @Override
    public FtpFile getWorkingDirectory() throws FtpException {
        FtpFile fileObj = null;

        if (currDir.equals("/")) {
            fileObj = VirtualFtpFile.directory("/");
        } else {
            File file = new File(rootDir, currDir.substring(1));
            fileObj = VirtualFtpFile.directory(currDir);
        }

        return fileObj;
    }

    @Override
    public boolean changeWorkingDirectory(String requestDir) throws FtpException {
        String dir = getPhysicalName(rootDir, currDir, requestDir, true);
        dir = this.getTruthDir(dir);




//        File dirObj = new File(dir);
//TODO 如果是文件夹则返回false
//        if (!dirObj.isDirectory()) {
//            return false;
//        }


        // strip user root and add last '/' if necessary
        dir = dir.substring(rootDir.length() - 1);

        if (dir.charAt(dir.length() - 1) != '/') {
            dir = dir + '/';
        }

        currDir = dir;
        log.info("设置工作文件夹:{}", currDir);
        return true;
    }

    /**
     * 返回正确的路径 utf8/gbk
     */
    private String getTruthDir(String dir) {
        if (StringUtils.equalsIgnoreCase(dir, "/")) {
            return dir;
        }
        String targetDir = dir;
        try {
            targetDir = URLDecoder.decode(dir, "gbk");

        } catch (Exception e) {
            log.error("error is ", e);
        }

        String[] split = dir.split("/");
        if (split.length < 2) {
            return dir;
        }

        ILibraryService libraryService = SpringContextUtils.getBean(ILibraryService.class);

        Library byName = libraryService.getByName(split[1]);

        try {
            if (byName == null) {
                targetDir = URLDecoder.decode(dir, StandardCharsets.UTF_8);
                split = targetDir.split("/");

                byName = libraryService.getByName(split[1]);
                if (byName == null) {
                    throw new RuntimeException("未知的路径");
                }
            }
        } catch (Exception e) {
            log.error("error is ", e);
        }
        return targetDir;


    }

    public static void main(String[] args) throws UnsupportedEncodingException {
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h","utf-8"));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h","utf-16"));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h","gb2312"));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h","sjis"));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h","Windows-31J"));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h","ISO-2022-JP"));
        System.out.println(URLDecoder.decode("ftp://127.0.0.1:9098/%B5%E7%D3%B0/%C8%AB%B2%BF/%B4%F3%D3%E3%BA%A3%CC%C4/%B4%F3%F4%7E%BA%A3%CC%C4.%B4%F3%F4%7E%BA%A3%CC%C4.2016.1080p.DTSHD-MA.mkv","gbk"));
        System.out.println(URLDecoder.decode("%BC%74%81%BB%D5%68","gbk"));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h","EUC-JP"));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h","Shift_JIS"));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h", StandardCharsets.ISO_8859_1));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h", StandardCharsets.UTF_16BE));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h", StandardCharsets.US_ASCII));
//        System.out.println(URLDecoder.decode("%A1%BCt%81%BB%D5h", StandardCharsets.UTF_16LE));
//        System.out.println(URLEncoder.encode("紅伝説","Shift_JIS"));
//        System.out.println(URLEncoder.encode("紅伝説","EUC-JP"));
        System.out.println(URLEncoder.encode("紅伝説","gbk"));
//        System.out.println(URLEncoder.encode("紅伝説", StandardCharsets.UTF_8));
//        System.out.println(URLEncoder.encode("紅伝説", StandardCharsets.UTF_16));
//        System.out.println(URLEncoder.encode("紅伝説", StandardCharsets.ISO_8859_1));
//        System.out.println(URLEncoder.encode("紅伝説", StandardCharsets.UTF_16BE));
//        System.out.println(URLEncoder.encode("紅伝説", StandardCharsets.US_ASCII));
//        System.out.println(URLEncoder.encode("紅伝説", StandardCharsets.UTF_16LE));
//        System.out.println(URLEncoder.encode("紅伝説","gb2312"));


    }

    @Override
    public FtpFile getFile(String fileName) throws FtpException {
        String file = this.getTruthDir(fileName);

        log.info("获取文件：{}", file);

        if (StringUtils.equalsIgnoreCase(file, "./") || StringUtils.equalsIgnoreCase(file, "/")) {
            // get actual file object
            String physicalName = getPhysicalName(rootDir, currDir, file, true);
//            File fileObj = new File(physicalName);

            // strip the root directory and return
            String userFileName = physicalName.substring(rootDir.length() - 1);

            return VirtualFtpFile.directory(userFileName);
        }

        file = getPhysicalName(rootDir, currDir, file, true);

        String[] pathArr = file.split("/");

        //库名称
        String libraryName = pathArr[1];
        ILibraryService libraryService = SpringContextUtils.getBean(ILibraryService.class);
        Library library = libraryService.getByName(libraryName);
        if (library == null) {
            log.error("未找到该库:{}", library.getName());
            throw new RuntimeException("未找到该库");
        }

        if (pathArr.length < 5) {
            return VirtualFtpFile.directory(file);
        }
        //类别
        String type = pathArr[2];
        //实体名称：演员、影片名称等
        String entityName = pathArr[3];

        switch (library.getTypeEnum()) {

            case MOVIE -> {

                return this.getMovieFile(type, pathArr, library, entityName);
            }
            case CARTOON -> {

                return this.getCartoonFile(type, pathArr, library, entityName);
            }
            default -> {
                log.error("未找到文件:{}", entityName);
                throw new RuntimeException("未找到文件");
            }
        }


    }

    @NotNull
    private VirtualFtpFile getCartoonFile(String type, String[] pathArr, Library library, String entityName) {
        switch (type) {
            case "全部" -> {
                String cartoonFileName = pathArr[4];
                ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
                IMovieFileService cartoonPageService = SpringContextUtils.getBean(IMovieFileService.class);

                Cartoon cartoon = cartoonService.getByLibraryIdAndTitle(library.getId(), entityName);
                if (cartoon == null) {
                    log.error("未找到文件:{}", entityName);
                    throw new RuntimeException("未找到文件");
                }
                MovieFile cartoonPage = cartoonPageService.getByCartoonIdAndFileName(cartoon.getId(), cartoonFileName);
                return VirtualFtpFile.from(cartoonPage);
            }
            default -> {
                log.error("未找到该类别:{}", type);
                throw new RuntimeException("未找到该类别");
            }
        }
    }

    private VirtualFtpFile getMovieFile(String type, String[] pathArr, Library library, String entityName) {
        switch (type) {
            case "演员"->{
                String movieFileName = pathArr[5];
                 entityName = pathArr[4];
                return this.getMovieFileFtpFile(library, entityName, movieFileName);
            }
            case "全部" -> {
                String movieFileName = pathArr[4];
                return this.getMovieFileFtpFile(library, entityName, movieFileName);
            }
            default -> {
                log.error("未找到该类别:{}", type);
                throw new RuntimeException("未找到该类别");
            }
        }
    }

    @NotNull
    private  VirtualFtpFile getMovieFileFtpFile(Library library, String entityName, String movieFileName) {
        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);

        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), entityName);
        if (movie == null) {
            log.error("未找到文件:{}", entityName);
            throw new RuntimeException("未找到文件");
        }
        MovieFile movieFile = null;
        if (StringUtils.equalsIgnoreCase(movieFileName, "poster.jpg")) {
            movieFile = movieFileService.getByMovieIdAndType(movie.getId(), MovieFileTypeEnum.POSTER);

        } else if (StringUtils.equalsIgnoreCase(movieFileName, "background.jpg")) {
            movieFile = movieFileService.getByMovieIdAndType(movie.getId(), MovieFileTypeEnum.BACKGROUND);

        } else if (StringUtils.equalsIgnoreCase(movieFileName, "jacketImg.jpg")) {
            movieFile = movieFileService.getByMovieIdAndType(movie.getId(), MovieFileTypeEnum.JACKET_IMG);
        } else {
            movieFile = movieFileService.getByMovieIdAndFileName(movie.getId(), movieFileName);
        }

        if (movieFile == null) {
            log.error("未找到文件:{}", entityName);
            throw new RuntimeException("未找到文件");
        }
        return VirtualFtpFile.from(movieFile);
    }

    @Override
    public boolean isRandomAccessible() throws FtpException {
        log.info("查询是否支持随机读取");
        return true;
    }

    @Override
    public void dispose() {
        //关闭
    }


    /**
     * Get the physical canonical file name. It works like
     * File.getCanonicalPath().
     *
     * @param rootDir         The root directory.
     * @param currDir         The current directory. It will always be with respect to the root directory.
     * @param fileName        The input file name.
     * @param caseInsensitive Tells if the file name case sensitivity should be considered or not
     * @return The return string will always begin with the root directory. It will never be null.
     */
    protected String getPhysicalName(final String rootDir,
                                     final String currDir, final String fileName,
                                     final boolean caseInsensitive) {
        // normalize root dir
        String normalizedRootDir = normalizeSeparateChar(rootDir);
        normalizedRootDir = appendSlash(normalizedRootDir);

        // normalize file name
        String normalizedFileName = normalizeSeparateChar(fileName);
        String result;

        // if file name is relative, set resArg to root dir + curr dir
        // if file name is absolute, set resArg to root dir
        if (normalizedFileName.charAt(0) != '/') {
            // file name is relative
            String normalizedCurrDir = normalize(currDir, "/");

            result = normalizedRootDir + normalizedCurrDir.substring(1);
        } else {
            result = normalizedRootDir;
        }

        // strip last '/'
        result = trimTrailingSlash(result);

        // replace ., ~ and ..
        // in this loop resArg will never end with '/'
        StringTokenizer st = new StringTokenizer(normalizedFileName, "/");

        while (st.hasMoreTokens()) {
            String tok = st.nextToken();

            // . => current directory
            if (tok.equals(".")) {
                // ignore and move on
            } else if (tok.equals("..")) {
                // .. => parent directory (if not root)
                if (result.startsWith(normalizedRootDir)) {
                    int slashIndex = result.lastIndexOf('/');

                    if (slashIndex != -1) {
                        result = result.substring(0, slashIndex);
                    }
                }
            } else if (tok.equals("~")) {
                // ~ => home directory (in this case the root directory)
                result = trimTrailingSlash(normalizedRootDir);
                continue;
            } else {
                // token is normal directory name

                if (caseInsensitive) {
                    // we're case insensitive, find a directory with the name, ignoring casing
                    File[] matches = new File(result).listFiles(new NameEqualsFileFilter(tok, true));

                    if (matches != null && matches.length > 0) {
                        // found a file matching tok, replace tok for get the right casing
                        tok = matches[0].getName();
                    }
                }

                result = result + '/' + tok;

            }
        }

        // add last slash if necessary
        if ((result.length()) + 1 == normalizedRootDir.length()) {
            result += '/';
        }

        // make sure we did not end up above root dir
        if (!result.startsWith(normalizedRootDir)) {
            result = normalizedRootDir;
        }

        return result;
    }

    /**
     * Append trailing slash ('/') if missing
     */
    private String appendSlash(String path) {
        if (path.charAt(path.length() - 1) != '/') {
            return path + '/';
        } else {
            return path;
        }
    }

    /**
     * Prepend leading slash ('/') if missing
     */
    private String prependSlash(String path) {
        if (path.charAt(0) != '/') {
            return '/' + path;
        } else {
            return path;
        }
    }

    /**
     * Trim trailing slash ('/') if existing
     */
    private String trimTrailingSlash(String path) {
        if (path.charAt(path.length() - 1) == '/') {
            return path.substring(0, path.length() - 1);
        } else {
            return path;
        }
    }

    /**
     * Normalize separate character. Separate character should be '/' always.
     */
    private String normalizeSeparateChar(final String pathName) {
        String normalizedPathName = pathName.replace(File.separatorChar, '/');
        normalizedPathName = normalizedPathName.replace('\\', '/');

        return normalizedPathName;
    }

    /**
     * Normalize separator char, append and prepend slashes. Default to
     * defaultPath if null or empty
     */
    private String normalize(String path, String defaultPath) {
        if (path == null || path.trim().length() == 0) {
            path = defaultPath;
        }

        path = normalizeSeparateChar(path);
        path = prependSlash(appendSlash(path));

        return path;
    }
}
