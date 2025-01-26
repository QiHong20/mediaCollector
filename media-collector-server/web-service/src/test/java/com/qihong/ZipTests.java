package com.qihong;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipTests {

    public static void main(String[] args) throws Exception {


        ZipInputStream in = new ZipInputStream(new FileInputStream(
                "F:\\temp_cartoon\\犬夜叉-第01卷.mobi"));


        File directory = new File("F:\\temp_cartoon\\犬夜叉-xxx");
        ZipEntry entry = null;

        while ((entry = in.getNextEntry()) != null) {

            String entryName = entry.getName();

            if (entry.isDirectory()) {
                File file = new File(directory, entryName);
                file.mkdirs();
                System.out.println("创建文件夹: " + entryName);
            } else {

                FileOutputStream os = new FileOutputStream(new File(directory, entryName));

// Transfer bytes from the ZIP file to the output file
                byte[] buf = new byte[1024];

                int len;
                while ((len = in.read(buf)) > 0) {
                    os.write(buf, 0, len);
                }
                os.close();
                in.closeEntry();

            }
        }


        System.out.println("解压文件成功 ");
    }
}
