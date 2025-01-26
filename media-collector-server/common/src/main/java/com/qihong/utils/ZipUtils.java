package com.qihong.utils;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
public class ZipUtils {


    @Data
    public static class NodeVO {
        private String fileName;

        private byte[] data;
    }

    /**
     * 简易压缩 小文件
     */
    public static byte[] simpleCompress(List<NodeVO> nodeVOList) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream)) {
            for (NodeVO nodeVO : nodeVOList) {
                zipOutputStream.putNextEntry(new ZipEntry(nodeVO.getFileName()));
                zipOutputStream.write(nodeVO.getData());
                zipOutputStream.closeEntry();
            }
            zipOutputStream.close();
            return byteArrayOutputStream.toByteArray();
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }

    }

}

