package com.qihong.imghandler;


import com.madgag.gif.fmsware.AnimatedGifEncoder;
import com.madgag.gif.fmsware.GifDecoder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

@Slf4j
public class ImageHandleUtils {


    /**
     * 将图片转成字符串
     *
     * @param sourceImagePath 图像路径
     * @return String
     */
    public static String imageToChar(String sourceImagePath) throws IOException {
        //图片转灰度图
        BufferedImage bufferedImage = ImageIO.read(new FileInputStream(sourceImagePath));
        ImageToStringFilter imageToStringFilter = new ImageToStringFilter();
        return imageToStringFilter.filter(bufferedImage);
    }

    /**
     * 将图片转成字符串
     *
     * @param sourceImagePath 图像路径
     */
    public static void imageToChar(String sourceImagePath, String destImagePath) throws IOException {
        //图片转灰度图
        BufferedImage bufferedImage = ImageIO.read(new FileInputStream(sourceImagePath));
        ImageToCharFilter charFilter = new ImageToCharFilter();
        BufferedImage charImage = charFilter.filter(bufferedImage);
        ImageIO.write(charImage, "jpg", new File(destImagePath));
    }

    /**
     * 图片转灰度图
     *
     * @param sourceImagePath 原图片地址
     * @param destImagePath   图片地址
     */
    public static void ImageToGray(String sourceImagePath, String destImagePath) throws IOException {
        //图片转灰度图
        BufferedImage bufferedImage = ImageIO.read(new FileInputStream(sourceImagePath));
        ImageGrayFilter grayFilter = new ImageGrayFilter();
        BufferedImage grayImage = grayFilter.filter(bufferedImage);
        ImageIO.write(grayImage, "jpg", new File(destImagePath));
    }

    /**
     * gif转字符串
     *
     * @param sourceImagePath 图像路径
     * @param destImagePath   存储路径
     */
    public static void gifToChar(String sourceImagePath, String destImagePath) throws IOException {
        File imageFile = new File(sourceImagePath);
        GifDecoder gifDecoder = new GifDecoder();
        FileInputStream fis = new FileInputStream(imageFile);
        int code = gifDecoder.read(fis);

        if (code == GifDecoder.STATUS_OK) {
            int num = gifDecoder.getFrameCount();
            int delay = gifDecoder.getDelay(1);
            ImageToCharFilter charFilter = new ImageToCharFilter();
            BufferedImage[] bufferedImages = new BufferedImage[num];
            for (int i = 0; i < num; i++) {
                BufferedImage bi = gifDecoder.getFrame(i);
                BufferedImage charImage = charFilter.filter(bi);
                bufferedImages[i] = charImage;
            }
            jpgToGif(bufferedImages, destImagePath, delay);
        }
    }

    public static <T> void customerImageConvert(String sourceImagePath, String destImagePath, ImageFilter<T> imageFilter) {
        try {
            BufferedImage bufferedImage = ImageIO.read(new FileInputStream(sourceImagePath));
            BufferedImage charImage = (BufferedImage) imageFilter.filter(bufferedImage);
            ImageIO.write(charImage, "jpg", new File(destImagePath));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> void customerGifConvert(String sourceImagePath, String destImagePath, ImageFilter<T> imageFilter) {

        try {
            File imageFile = new File(sourceImagePath);
            GifDecoder gifDecoder = new GifDecoder();
            FileInputStream fis = new FileInputStream(imageFile);
            int code = gifDecoder.read(fis);

            if (code == GifDecoder.STATUS_OK) {
                int num = gifDecoder.getFrameCount();
                int delay = gifDecoder.getDelay(1);
                BufferedImage[] bufferedImages = new BufferedImage[num];
                for (int i = 0; i < num; i++) {
                    log.info("共{}帧，正在处理第{}帧", num, i);
                    BufferedImage bi = gifDecoder.getFrame(i);
                    BufferedImage charImage = (BufferedImage) imageFilter.filter(bi);
                    bufferedImages[i] = charImage;
                }
                jpgToGif(bufferedImages, destImagePath, delay);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> byte[] customerConvert(File sourceImageFile, ImageFilter<T> imageFilter) {
        try {
            File tempFile = File.createTempFile(UUID.randomUUID().toString(), ".tmp");
            tempFile.deleteOnExit();
            customerConvert(sourceImageFile, tempFile, imageFilter);
            try (FileInputStream fileInputStream = new FileInputStream(tempFile)) {
                return IOUtils.toByteArray(fileInputStream);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> void customerConvert(File sourceImageFile, File destImageFile, ImageFilter<T> imageFilter) {
        if (sourceImageFile.getName().toUpperCase(Locale.ROOT).endsWith("GIF")) {
            ImageHandleUtils.customerGifConvert(sourceImageFile.getAbsolutePath(), destImageFile.getAbsolutePath(), imageFilter);
        } else {
            ImageHandleUtils.customerImageConvert(sourceImageFile.getAbsolutePath(), destImageFile.getAbsolutePath(), imageFilter);
        }
    }

    public static <T> void customerConvert(String sourceImagePath, String destImagePath, ImageFilter<T> imageFilter) {
        customerConvert(new File(sourceImagePath), new File(destImagePath), imageFilter);
    }


    /**
     * n张jpg转gif方法
     *
     * @param bufferedImages  图像数据
     * @param newPic  名称
     * @param playTime 时间
     */
    private static void jpgToGif(BufferedImage[] bufferedImages, String newPic,
                                 int playTime) {
        try {
            AnimatedGifEncoder e = new AnimatedGifEncoder();
            e.setRepeat(0);
            e.start(newPic);
            for (BufferedImage bufferedImage : bufferedImages) {
                e.setDelay(playTime); // 设置播放的延迟时间
                e.addFrame(bufferedImage); // 添加到帧中
            }
            e.finish();
        } catch (Exception e) {
            System.out.println("jpgToGif Failed:");
        }
    }
}
