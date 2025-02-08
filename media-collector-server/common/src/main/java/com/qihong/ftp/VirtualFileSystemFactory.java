package com.qihong.ftp;

import org.apache.ftpserver.ftplet.*;

public class VirtualFileSystemFactory implements FileSystemFactory {

    /**
     * 获取用户文件视图
     */
    @Override
    public FileSystemView createFileSystemView(User user) throws FtpException {
        return new VirtualFileSystemView(user);
    }
}
