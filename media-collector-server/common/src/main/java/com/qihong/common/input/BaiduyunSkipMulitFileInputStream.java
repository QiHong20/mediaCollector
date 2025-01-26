package com.qihong.common.input;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 百度云多文件文件流
 */
public class BaiduyunSkipMulitFileInputStream extends InputStream {
    private long bytesToSkip; // 要跳过的字节数
    private final long dataLength; // 总共字节长度
    private int totalBytesRead;

    private FileInputStream fis;

    private Integer index = 0;

    boolean isFinish = false;

    private List<File> files = new ArrayList<>();


    public BaiduyunSkipMulitFileInputStream(long bytesToSkip, long dataLength) {
        this.bytesToSkip = bytesToSkip;
        this.dataLength = dataLength;
        if (this.dataLength <= 0) {
            throw new RuntimeException("设置dataLength");
        }
    }

    public void addFile(File file) {
        files.add(file);
    }

    @Override
    public void close() throws IOException {
        fis.close();
    }

    @Override
    public int available() throws IOException {
        return fis.available();
    }

    @Override
    public long skip(long n) throws IOException {
        throw new RuntimeException("暂未实现");
    }


    @Override
    public int read() throws IOException {
        throw new RuntimeException("暂未实现");

//        if (bytesToSkip > 0) {
//            long skipped = fis.skip(bytesToSkip);
//            bytesToSkip -= skipped;
//        }
//        if (totalBytesRead >= dataLength) {
//            return -1; // 已达到固定长度，返回 -1 表示结束
//        }
//        int read = fis.read();
//        if (read != -1) {
//            totalBytesRead++;
//        }
//        return read;
    }

    @Override
    public int read(@NotNull byte[] b) throws IOException {
        return this.read(b, 0, b.length);
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        if (this.isFinish) {
            return -1;
        }
        if (fis == null) {
            fis = new FileInputStream(files.get(index));
        }
        if (totalBytesRead >= dataLength) {
            return -1; // 已达到固定长度，返回 -1 表示结束
        }
        if (bytesToSkip > 0) {
            long skipped = fis.skip(bytesToSkip);
            bytesToSkip -= skipped;
        }
        long remaining = (dataLength - totalBytesRead);
        long bytesToRead = Math.min(remaining, len);
        int bytesRead = fis.read(b, off, (int) bytesToRead);
        if (bytesRead != -1) {
            totalBytesRead += bytesRead;
        }
        if (bytesRead < len || bytesRead == -1) {
            //  使用下一个
            index++;
            fis.close(); // 关闭当前文件的输入流
            if (index >= files.size()) {
                this.isFinish = true;
                return bytesRead;
            }
            File nextFile = files.get(index);
            fis = new FileInputStream(nextFile); // 创建下一个文件的输入流
            int read = read(b, off + Math.max(bytesRead, 0), len - Math.max(bytesRead, 0));
            bytesRead = Math.max(bytesRead, 0) + Math.max(read, 0); // 递归读取剩余的字节
        }


        return bytesRead;
    }

}

//    public static void main(String[] args) throws Exception {
//
////        FileInputStream fileInputStream1 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-0"));
////        FileInputStream fileInputStream2 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-1"));
////        FileInputStream fileInputStream3 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-2"));
////        FileInputStream fileInputStream4 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-3"));
////        FileInputStream fileInputStream5 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-4"));
////        FileInputStream fileInputStream6 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-5"));
////        FileInputStream fileInputStream7 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-6"));
////        FileInputStream fileInputStream8 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-7"));
////        FileInputStream fileInputStream9 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-8"));
////        FileInputStream fileInputStream10 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-9"));
////        FileInputStream fileInputStream11 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-10"));
////        FileInputStream fileInputStream12 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-11"));
////        FileInputStream fileInputStream13 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-12"));
////        FileInputStream fileInputStream14 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-13"));
////        FileInputStream fileInputStream15 = new FileInputStream(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-14"));
////
////
////        FileOutputStream outputStream = new FileOutputStream("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\test2.mp4", true);
////        IOUtils.copy(fileInputStream1, outputStream);
////        IOUtils.copy(fileInputStream2, outputStream);
////        IOUtils.copy(fileInputStream3, outputStream);
////        IOUtils.copy(fileInputStream4, outputStream);
////        IOUtils.copy(fileInputStream5, outputStream);
////        IOUtils.copy(fileInputStream6, outputStream);
////        IOUtils.copy(fileInputStream7, outputStream);
////        IOUtils.copy(fileInputStream8, outputStream);
////        IOUtils.copy(fileInputStream9, outputStream);
////        IOUtils.copy(fileInputStream10, outputStream);
////        IOUtils.copy(fileInputStream11, outputStream);
////        IOUtils.copy(fileInputStream12, outputStream);
////        IOUtils.copy(fileInputStream13, outputStream);
////        IOUtils.copy(fileInputStream14, outputStream);
////        IOUtils.copy(fileInputStream15, outputStream);
//
//
//        BaiduyunSkipMulitFileInputStream baiduyunSkipMulitFileInputStream = new BaiduyunSkipMulitFileInputStream(0, 99999999999999L);
//
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-0"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-1"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-2"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-3"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-4"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-5"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-6"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-7"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-8"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-9"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-10"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-11"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-12"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-13"));
//        baiduyunSkipMulitFileInputStream.addFile(new File("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\bdpart-724271981688792-14"));
//
//
//        IOUtils.copy(baiduyunSkipMulitFileInputStream, new FileOutputStream("C:\\volume1\\homes\\lovecode\\cache\\bigfile\\test.mp4"));
//
//
//    }

