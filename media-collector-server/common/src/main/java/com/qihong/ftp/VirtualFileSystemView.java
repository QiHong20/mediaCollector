package com.qihong.ftp;

import com.alibaba.druid.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ftpserver.filesystem.nativefs.impl.NameEqualsFileFilter;
import org.apache.ftpserver.filesystem.nativefs.impl.NativeFtpFile;
import org.apache.ftpserver.ftplet.FileSystemView;
import org.apache.ftpserver.ftplet.FtpException;
import org.apache.ftpserver.ftplet.FtpFile;
import org.apache.ftpserver.ftplet.User;

import java.io.File;
import java.util.List;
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
    public boolean changeWorkingDirectory(String dir) throws FtpException {
        dir = getPhysicalName(rootDir, currDir, dir, true);
        File dirObj = new File(dir);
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
        return true;
    }

    @Override
    public FtpFile getFile(String file) throws FtpException {
        log.info("获取文件：{}", file);


        if (StringUtils.equalsIgnoreCase(file, "./") || StringUtils.equalsIgnoreCase(file, "/")) {
            // get actual file object
            String physicalName = getPhysicalName(rootDir, currDir, file, true);
            File fileObj = new File(physicalName);

            // strip the root directory and return
            String userFileName = physicalName.substring(rootDir.length() - 1);

            return VirtualFtpFile.directory(userFileName);
        }


        List<? extends FtpFile> ftpFiles = this.getWorkingDirectory().listFiles();
        for (FtpFile ftpFile : ftpFiles) {
            if (ftpFile.getName().endsWith(file)) {
                return ftpFile;
            }
        }

        throw new RuntimeException("未找到文件");

        //        //判断是文件还是文件夹
//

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
