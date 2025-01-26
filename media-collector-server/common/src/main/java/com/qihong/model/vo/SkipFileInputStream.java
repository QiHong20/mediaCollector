package com.qihong.model.vo;

import com.qihong.model.vo.baiduyun.TempFileBytes;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class SkipFileInputStream extends FileInputStream {
    private long bytesToSkip; // 要跳过的字节数
    private final long dataLength; // 总共字节长度
    private int totalBytesRead;

    private final TempFileBytes tempFileBytes;


    public SkipFileInputStream(File file, long bytesToSkip, long dataLength, TempFileBytes tempFileBytes) throws IOException {
        super(file);
        this.bytesToSkip = bytesToSkip;
        this.dataLength = dataLength;
        this.tempFileBytes = tempFileBytes;
        if (this.dataLength <= 0) {
            throw new RuntimeException("设置dataLength");
        }
    }

    @Override
    public void close() throws IOException {
        tempFileBytes.finish();
        super.close();
    }

    @Override
    public int read() throws IOException {
        if (bytesToSkip > 0) {
            long skipped = super.skip(bytesToSkip);
            bytesToSkip -= skipped;
        }
        if (totalBytesRead >= dataLength) {
            return -1; // 已达到固定长度，返回 -1 表示结束
        }
        int read = super.read();
        if (read != -1) {
            totalBytesRead++;
        }
        return read;
    }

    @Override
    public int read(@NotNull byte[] b) throws IOException {
        return this.read(b, 0, b.length);
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        if (totalBytesRead >= dataLength) {
            return -1; // 已达到固定长度，返回 -1 表示结束
        }
        if (bytesToSkip > 0) {
            long skipped = super.skip(bytesToSkip);
            bytesToSkip -= skipped;
        }
        int remaining = (int) (dataLength - totalBytesRead);
        int bytesToRead = Math.min(remaining, len);
        int bytesRead = super.read(b, off, bytesToRead);
        if (bytesRead != -1) {
            totalBytesRead += bytesRead;
        }

        return bytesRead;
    }
}
