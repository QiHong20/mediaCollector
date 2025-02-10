package com.qihong.common.is;

import com.qihong.model.entity.ResourceBackup;
import com.qihong.service.BaiDuYunService;
import com.qihong.service.IResourceBackupService;
import com.qihong.utils.SpringContextUtils;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;

public class ResourceBackFileInputStream extends InputStream {

    /**
     * 当前位置 从0开始
     */
    private long currPos = 0;
    /**
     * 总长度
     */
    private long totalDataLength;

    private IResourceBackupService resourceBackupService;
    private BaiDuYunService baiDuYunService;

    private ResourceBackup resourceBackup;
    private InputStream inputStream;


    public ResourceBackFileInputStream(String uuid, Integer fileType) {
        this.resourceBackupService = SpringContextUtils.getBean(IResourceBackupService.class);
        this.baiDuYunService = SpringContextUtils.getBean(BaiDuYunService.class);
        this.resourceBackup = resourceBackupService.getByUuidAndFileType(uuid, fileType);
        this.totalDataLength = resourceBackup.getFileSize();
        this.inputStream = this.baiDuYunService.getFileInputStream(this.resourceBackup);
    }

    @Override
    public int read() throws IOException {
        return this.inputStream.read();
    }

    @Override
    public int read(@NotNull byte[] b, int off, int len) throws IOException {
        return this.inputStream.read(b, off, len);
    }

    @Override
    public long skip(long n) throws IOException {
        return this.inputStream.skip(n);
    }

    @Override
    public void skipNBytes(long n) throws IOException {
         this.inputStream.skipNBytes(n);
    }
}
