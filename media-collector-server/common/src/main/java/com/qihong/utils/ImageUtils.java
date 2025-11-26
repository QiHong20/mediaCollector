package com.qihong.utils;

import com.qihong.common.task.FfmpegTask;
import com.qihong.exception.ServiceException;
import com.qihong.model.vo.FfprobeResult;
import com.qihong.model.vo.ImageMetaInfo;
import com.qihong.service.FfmpegService;
import com.qihong.service.impl.FfmpegServiceImpl;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;
import org.apache.commons.io.IOUtils;
import org.springframework.util.StopWatch;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.io.*;
import java.net.URL;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class ImageUtils {

    /**
     * 分割保存左边图片
     *
     * @param sourceImagePath
     * @param destImagePath
     */
    public static void saveLeftPart(String sourceImagePath, String destImagePath) {
        try {
            BufferedImage bufferedImage = Thumbnails.of(sourceImagePath).scale(1).asBufferedImage();
            int width = bufferedImage.getWidth();
            int height = bufferedImage.getHeight();
            Thumbnails.of(sourceImagePath)
                    .sourceRegion(Positions.BOTTOM_LEFT, width / 2, height)
                    .size(width / 2, height)
                    .toFile(destImagePath);
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

    /**
     * 分割保存右边图片
     *
     * @param imageInputStream
     */
    public static InputStream getRightPart(InputStream imageInputStream) {
        try {
            BufferedImage bufferedImage = Thumbnails.of(imageInputStream).scale(1).asBufferedImage();
            int width = bufferedImage.getWidth();
            int height = bufferedImage.getHeight();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            Thumbnails.of(bufferedImage)
                    .sourceRegion(Positions.BOTTOM_RIGHT, width / 2, height)
                    .size(width / 2, height)
                    .outputFormat("png")
                    .toOutputStream(bos);
            ByteArrayInputStream byteInputStream = new ByteArrayInputStream(bos.toByteArray());
            return byteInputStream;
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

    public static byte[] getRightPartBytes(byte[] imageData) {
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageData);
            BufferedImage bufferedImage = Thumbnails.of(byteArrayInputStream).scale(1).asBufferedImage();
            int width = bufferedImage.getWidth();
            int height = bufferedImage.getHeight();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            Thumbnails.of(bufferedImage)
                    .sourceRegion(Positions.BOTTOM_RIGHT, width / 2, height)
                    .size(width / 2, height)
                    .outputFormat("png")
                    .toOutputStream(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

    /**
     * 获取光盘图封面
     */
    public static byte[] getJacketImgRightPartBytes(byte[] imageData) {
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageData);
            BufferedImage bufferedImage = Thumbnails.of(byteArrayInputStream).scale(1).asBufferedImage();
            int width = bufferedImage.getWidth();
            int height = bufferedImage.getHeight();
            //判断是否需要取右边来作为封面
            if (width < height) {
                return imageData;
            }
            //书脊
            int centerWidth = (int) (width * 0.0575);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            Thumbnails.of(bufferedImage)
                    .sourceRegion(Positions.BOTTOM_RIGHT, width / 2 - (centerWidth / 2), height)
                    .size(width / 2 - (centerWidth / 2), height)
                    .outputFormat("png")
                    .toOutputStream(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

    /**
     * 获取光盘图封面
     */
    public static byte[] getJacketImgLeftPartBytes(byte[] imageData) {
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageData);
            BufferedImage bufferedImage = Thumbnails.of(byteArrayInputStream).scale(1).asBufferedImage();
            int width = bufferedImage.getWidth();
            int height = bufferedImage.getHeight();
            //判断是否需要取左边来作为封面
            if (width < height) {
                return imageData;
            }
            //书脊
            int centerWidth = (int) (width * 0.0575);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            Thumbnails.of(bufferedImage)
                    .sourceRegion(Positions.BOTTOM_LEFT, width / 2 - (centerWidth / 2), height)
                    .size(width / 2 - (centerWidth / 2), height)
                    .outputFormat("png")
                    .toOutputStream(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }


    public static byte[] resizeImage(byte[] imageData, int width, int height) {
        try {
            BufferedImage buffImage = ImageIO.read(new ByteArrayInputStream(imageData));
            OffsetRectVO offsetRectVO = computeTwiceRectCenterOffset(new Rect(width, height), new Rect(buffImage.getWidth(), buffImage.getHeight()));
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageData);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            Thumbnails.of(byteArrayInputStream)
                    .scale(1.0d)
                    .sourceRegion(offsetRectVO.getX(), offsetRectVO.getY(), offsetRectVO.getWidth(), offsetRectVO.getHeight())
                    .outputFormat("webp")
                    .toOutputStream(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

    /**
     * 修改图片尺寸 使用jdk接口
     *
     * @param imageData 图片数据
     * @param width     图片输出宽度
     */
    public static byte[] resizeImage(byte[] imageData, int width) {
        return resizeImage(imageData, width, 0.8);
    }

    /**
     * 修改图片尺寸 使用FFMPEG
     *
     * @param imageData 图片数据
     * @param width     图片输出宽度
     */
    public static byte[] resizeImageByFfmpeg(byte[] imageData, int width) {
        return resizeImageByFfmpeg(imageData, width, 0.8);
    }

    /**
     * 修改图片尺寸 使用Ffmpeg
     *
     * @param imageData 图片数据
     * @param width     图片输出宽度
     * @param quality   图片输出质量
     */
    public static byte[] resizeImageByFfmpeg(byte[] imageData, int width, double quality) {
//        if (width < 0) {
//            return imageData;
//        }
        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start("获取图片信息");
            ImageMetaInfo imageMetaInfo = getImageMetaInfoByFfmpeg(imageData);
            stopWatch.stop();
            log.info("获取图片信息 任务耗时{}秒", stopWatch.getTotalTimeSeconds());
            width = Math.min(imageMetaInfo.getWidth(), width);
            if (width < 0) {
                width = imageMetaInfo.getWidth();
            }
            File tempFile = File.createTempFile(UuidUtils.getStringUuid(), "");
            File tempDestFile = File.createTempFile(UuidUtils.getStringUuid(), ".webp");
            FileUtils.write(imageData, tempFile);
            FfmpegService ffmpegService = SpringContextUtils.getBean(FfmpegService.class);
            FfmpegTask ffmpegTask = ffmpegService.convertImage(tempFile.getAbsolutePath(), width, (int) (quality * 100), tempDestFile);
            ffmpegTask.run();
            return FileUtils.toBytes(tempDestFile);
        } catch (Exception e) {

            log.error("error is ");
            return resizeImage(imageData, width, quality);
        }
    }

    /**
     * 修改图片尺寸 使用Ffmpeg
     *
     * @param width   图片输出宽度
     * @param quality 图片输出质量
     */
    public static File resizeImageByFfmpeg(File image, int width, double quality) {
        if (width < 0) {
            return image;
        }
        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start("获取图片信息");
            ImageMetaInfo imageMetaInfo = getImageMetaInfoByFfmpeg(image);
            stopWatch.stop();
            log.info("获取图片信息 任务耗时{}秒", stopWatch.getTotalTimeSeconds());
            width = Math.min(imageMetaInfo.getWidth(), width);
            File tempDestFile = File.createTempFile(UuidUtils.getStringUuid(), ".webp");
            FfmpegService ffmpegService = SpringContextUtils.getBean(FfmpegService.class);
            FfmpegTask ffmpegTask = ffmpegService.convertImage(image.getAbsolutePath(), width, (int) quality * 100, tempDestFile);
            ffmpegTask.run();
            return tempDestFile;
        } catch (Exception e) {

            log.error("error is ");
            throw new RuntimeException(e);
//            return resizeImage(image, width, quality);
        }
    }

    /**
     * 修改图片尺寸 使用jdk接口
     *
     * @param imageData 图片数据
     * @param width     图片输出宽度
     * @param quality   图片输出质量
     */
    public static byte[] resizeImage(byte[] imageData, int width, double quality) {
        if (width < 0) {
            return imageData;
        }
        try {
            ImageMetaInfo imageMetaInfo = getImageMetaInfoByFfmpeg(imageData);
            width = Math.min(imageMetaInfo.getWidth(), width);
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageData);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            Thumbnails.of(byteArrayInputStream)
                    .width(width)
                    .outputQuality(quality)
                    .outputFormat("webp")
                    .toOutputStream(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            log.error("error is ", e);
            return imageData;
        }
    }

    public static byte[] convertWebp(byte[] movieImageData) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(movieImageData));
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "webp", byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();

            if (byteArray.length <= 0) {
                ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(movieImageData);
                ByteArrayOutputStream bosPng = new ByteArrayOutputStream();
                Thumbnails.of(byteArrayInputStream)
                        .scale(1.0d)
                        .outputQuality(1.0d)
                        .outputFormat("jpg")
                        .toOutputStream(bosPng);

//                ByteArrayInputStream byteArrayInputStreamPng = new ByteArrayInputStream(bosPng.toByteArray());
//                ByteArrayOutputStream bosWebp = new ByteArrayOutputStream();
//
//                Thumbnails.of(byteArrayInputStreamPng)
//                        .scale(1.0d)
//                        .outputQuality(1.0d)
//                        .outputFormat("webp")
//                        .toOutputStream(bosWebp);
                image = ImageIO.read(new ByteArrayInputStream(bosPng.toByteArray()));
                byteArrayOutputStream = new ByteArrayOutputStream();
                ImageIO.write(image, "webp", byteArrayOutputStream);
                byteArray = byteArrayOutputStream.toByteArray();
                if (byteArray.length <= 0) {
                    throw new RuntimeException("转换失败");
                }
                return byteArray;
            }

            return byteArray;
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 偏移量
     */
    @Data
    @NoArgsConstructor
    public static class OffsetRectVO {
        private int x;

        private int y;

        private int width;

        private int height;

        public OffsetRectVO(Integer x, Integer y, Integer width, Integer height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    @Data
    @NoArgsConstructor
    public static class Rect {
        private int width;
        private int height;

        public Rect(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    public static void main(String[] args) throws IOException {
        convertWebp(FileUtils.toBytes(new File("C:\\myfile\\temp\\test.jpg")));
    }

    /**
     * 将rectB覆盖到rectA上。计算取rectB的偏移量
     *
     * @param rectA
     * @param rectB
     * @return
     */
    private static OffsetRectVO computeTwiceRectCenterOffset(Rect rectA, Rect rectB) {
        //先将B标准化
        float rate = (float) rectA.getWidth() / rectB.getWidth();

        Rect rectC = new Rect((int) (rectB.getWidth() * rate), (int) (rectB.getHeight() * rate));
        //分类讨论
        //小于时 offsetX
        if (rectC.getHeight() < rectA.getHeight()) {
            float rate2 = (float) rectA.getHeight() / rectB.getHeight();
            Rect rectD = new Rect((int) (rectB.getWidth() * rate2), (int) (rectB.getHeight() * rate2));
            return new OffsetRectVO((int) (((rectD.getWidth() - rectA.getWidth()) / 2) / rate2), 0, (int) (rectB.getWidth() - ((rectD.getWidth() - rectA.getWidth()) / 2 / rate2)), rectB.getHeight());

        }
        //大于时 offsety
        else if (rectC.getHeight() > rectA.getHeight()) {
            return new OffsetRectVO(0, (int) (((rectC.getHeight() - rectA.getHeight()) / 2) / rate), rectB.getWidth(), (int) (rectB.getHeight() - ((rectC.getHeight() - rectA.getHeight()) / rate)));

        } else {
            return new OffsetRectVO(0, 0, rectB.getWidth(), rectB.getHeight());
        }
    }


    public static byte[] generateFourImageToOne(byte[] imageData1, byte[] imageData2, byte[] imageData3, byte[] imageData4, int width, int height) {
        try {
            int splitWidth = width / 2;
            int splitHeight = height / 2;
            BufferedImage buffImage1 = ImageIO.read(new ByteArrayInputStream(resizeImageByFfmpeg(imageData1, splitWidth)));
            BufferedImage buffImage2 = ImageIO.read(new ByteArrayInputStream(resizeImageByFfmpeg(imageData2, splitWidth)));
            BufferedImage buffImage3 = ImageIO.read(new ByteArrayInputStream(resizeImageByFfmpeg(imageData3, splitWidth)));
            BufferedImage buffImage4 = ImageIO.read(new ByteArrayInputStream(resizeImageByFfmpeg(imageData4, splitWidth)));

//            BufferedImage buffImage1 = ImageIO.read(new ByteArrayInputStream(imageData1));
//            BufferedImage buffImage2 = ImageIO.read(new ByteArrayInputStream(imageData2));
//            BufferedImage buffImage3 = ImageIO.read(new ByteArrayInputStream(imageData3));
//            BufferedImage buffImage4 = ImageIO.read(new ByteArrayInputStream(imageData4));

            BufferedImage img = new BufferedImage(
                    splitWidth * 2, // Final image will have width and height as
                    splitHeight * 2, // addition of widths and heights of the images we already have
                    BufferedImage.TYPE_INT_RGB);


            OffsetRectVO offsetRectVO = computeTwiceRectCenterOffset(new Rect(splitWidth, splitHeight), new Rect(buffImage1.getWidth(), buffImage1.getHeight()));
            img.createGraphics().drawImage(buffImage1, 0, 0, splitWidth, splitHeight, offsetRectVO.getX(), offsetRectVO.getY(), offsetRectVO.getX() + offsetRectVO.getWidth(), offsetRectVO.getY() + offsetRectVO.getHeight(), null); // 0, 0 are the x and y positions

//            img.createGraphics().drawImage(buffImage2, 0, 0, null); // here width is mentioned as width of
//            img.createGraphics().drawImage(buffImage2, splitWidth, 0, null); // here width is mentioned as width of
//            img.createGraphics().drawImage(buffImage3, 0, splitHeight, null); // here width is mentioned as width of
//            img.createGraphics().drawImage(buffImage4, splitWidth, splitHeight, null); // here width is mentioned as width of


            offsetRectVO = computeTwiceRectCenterOffset(new Rect(splitWidth, splitHeight), new Rect(buffImage2.getWidth(), buffImage2.getHeight()));
            img.createGraphics().drawImage(buffImage2, splitWidth, 0, width, splitHeight, offsetRectVO.getX(), offsetRectVO.getY(), offsetRectVO.getX() + offsetRectVO.getWidth(), offsetRectVO.getY() + offsetRectVO.getHeight(), null); // here width is mentioned as width of

            offsetRectVO = computeTwiceRectCenterOffset(new Rect(splitWidth, splitHeight), new Rect(buffImage3.getWidth(), buffImage3.getHeight()));

            img.createGraphics().drawImage(buffImage3, 0, splitHeight, splitWidth, height, offsetRectVO.getX(), offsetRectVO.getY(), offsetRectVO.getX() + offsetRectVO.getWidth(), offsetRectVO.getY() + offsetRectVO.getHeight(), null); // here width is mentioned as width of
            offsetRectVO = computeTwiceRectCenterOffset(new Rect(splitWidth, splitHeight), new Rect(buffImage4.getWidth(), buffImage4.getHeight()));

            img.createGraphics().drawImage(buffImage4, splitWidth, splitHeight, width, height, offsetRectVO.getX(), offsetRectVO.getY(), offsetRectVO.getX() + offsetRectVO.getWidth(), offsetRectVO.getY() + offsetRectVO.getHeight(), null); // here width is mentioned as width of

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(img, "jpeg", bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

//    /**
//     *
//     * @param imageData1 左上
//     * @param imageData2 右上
//     * @param imageData3 左下
//     * @param imageData4 右下
//     */
//    public static byte[] generateFourImageToOne(byte[] imageData1, byte[] imageData2, byte[] imageData3, byte[] imageData4) {
//        try {
//            int splitWidth = width / 2;
//            int splitHeight = height / 2;
//            BufferedImage buffImage1 = ImageIO.read(new ByteArrayInputStream(imageData1));
//            BufferedImage buffImage2 = ImageIO.read(new ByteArrayInputStream(imageData2));
//            BufferedImage buffImage3 = ImageIO.read(new ByteArrayInputStream(imageData3));
//            BufferedImage buffImage4 = ImageIO.read(new ByteArrayInputStream(imageData4));
//
//            BufferedImage img = new BufferedImage(
//                    splitWidth * 2, // Final image will have width and height as
//                    splitHeight * 2, // addition of widths and heights of the images we already have
//                    BufferedImage.TYPE_INT_RGB);
//
//            img.createGraphics().drawImage(buffImage1, 0, 0, null); // 0, 0 are the x and y positions
//
//            img.createGraphics().drawImage(buffImage2, splitWidth, 0, null); // here width is mentioned as width of
//            img.createGraphics().drawImage(buffImage3, 0, splitHeight, null); // here width is mentioned as width of
//            img.createGraphics().drawImage(buffImage4, splitWidth, splitHeight, null); // here width is mentioned as width of
//
//            ByteArrayOutputStream bos = new ByteArrayOutputStream();
//            ImageIO.write(img, "jpeg", bos);
//            return bos.toByteArray();
//        } catch (Exception e) {
//            throw new ServiceException(e);
//        }
//    }

    /**
     * 垂直拼接
     */
/*    public static byte[] verticalJoin(int width, byte[]... imageData1) {
        try {
            List<BufferedImage> collect = Arrays.stream(imageData1).map(v -> {
                try {
                    return ImageIO.read(new ByteArrayInputStream(resizeImage(v, width)));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).toList();
            int height = collect.stream().mapToInt(BufferedImage::getHeight).sum();


            BufferedImage img = new BufferedImage(
                    width, // Final image will have width and height as
                    height, // addition of widths and heights of the images we already have
                    BufferedImage.TYPE_INT_RGB);
            int yIndex = 0;
            for (BufferedImage bufferedImage : collect) {
                img.createGraphics().drawImage(bufferedImage, 0, yIndex, null); // 0, 0 are the x and y positions
                yIndex += bufferedImage.getHeight();
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(img, "jpeg", bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }*/
    public static byte[] verticalJoin(int width, boolean needResize, byte[]... imageData1) {
        try {
            List<BufferedImage> collect = Arrays.stream(imageData1).map(v -> {

                try {
                    if (!needResize) {
                        return ImageIO.read(new ByteArrayInputStream(v));
                    }
                    return ImageIO.read(new ByteArrayInputStream(resizeImageByFfmpeg(v, width)));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).toList();
            int height = collect.stream().mapToInt(BufferedImage::getHeight).sum();


            BufferedImage img = new BufferedImage(
                    width, // Final image will have width and height as
                    height, // addition of widths and heights of the images we already have
                    BufferedImage.TYPE_INT_RGB);
            int yIndex = 0;
            for (BufferedImage bufferedImage : collect) {
                img.createGraphics().drawImage(bufferedImage, 0, yIndex, null); // 0, 0 are the x and y positions
                yIndex += bufferedImage.getHeight();
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(img, "jpeg", bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

    public static BufferedImage verticalJoin(int width, List<BufferedImage> imageDataList) {
        try {
            int height = imageDataList.stream().mapToInt(BufferedImage::getHeight).sum();


            BufferedImage img = new BufferedImage(
                    width, // Final image will have width and height as
                    height, // addition of widths and heights of the images we already have
                    BufferedImage.TYPE_INT_RGB);
            int yIndex = 0;
            Graphics2D graphics = img.createGraphics();
            graphics.getDeviceConfiguration().createCompatibleImage(width, height, Transparency.TRANSLUCENT);
            for (BufferedImage bufferedImage : imageDataList) {
                graphics.drawImage(bufferedImage, 0, yIndex, null); // 0, 0 are the x and y positions
                yIndex += bufferedImage.getHeight();
            }
            return img;
//            ByteArrayOutputStream bos = new ByteArrayOutputStream();
//            ImageIO.write(img, "jpeg", bos);
//            return bos.toByteArray();
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }


    public static byte[] getImageJpgByte(File file) {
        try {
            BufferedImage read = ImageIO.read(file);

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//            Thumbnails.of(read)
//                    .outputFormat("png")
//                    .scale(1.0)
//                    .outputQuality(1.0f)
//                    .toOutputStream(byteArrayOutputStream);

            BufferedImage _newImg = new BufferedImage(read.getWidth(), read.getHeight(), BufferedImage.TYPE_INT_RGB);

            _newImg.getGraphics().drawImage(read, 0, 0, null);

            ImageIO.write(_newImg, "jpeg", byteArrayOutputStream);


            return byteArrayOutputStream.toByteArray();
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

 /*   public static byte[] getImageJpgByte(File file) {
        try {
            BufferedImage read = ImageIO.read(file);

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//            Thumbnails.of(read)
//                    .outputFormat("png")
//                    .scale(1.0)
//                    .outputQuality(1.0f)
//                    .toOutputStream(byteArrayOutputStream);

            ImageIO.write(read, "jpg", byteArrayOutputStream);


            Image image = Toolkit.getDefaultToolkit().createImage(byteArrayOutputStream.toByteArray());
//            Image image = Toolkit.getDefaultToolkit().getImage(file.toURI().toURL());

            BufferedImage bimage = null;
            GraphicsEnvironment ge = GraphicsEnvironment
                    .getLocalGraphicsEnvironment();
            try {
                int transparency = Transparency.OPAQUE;
                GraphicsDevice gs = ge.getDefaultScreenDevice();
                GraphicsConfiguration gc = gs.getDefaultConfiguration();
                bimage = gc.createCompatibleImage(read.getWidth(null),
                        read.getHeight(null), transparency);
            } catch (HeadlessException e) {
                // The system does not have a screen
            }
            if (bimage == null) {
                // Create a buffered image using the default color model
                int type = BufferedImage.TYPE_INT_RGB;
                bimage = new BufferedImage(image.getWidth(null),
                        image.getHeight(null), type);
            }
            // Copy image to buffered image
            Graphics g = bimage.createGraphics();
            // Paint the image onto the buffered image
            g.drawImage(image, 0, 0, null);
            g.dispose();

            byteArrayOutputStream = new ByteArrayOutputStream();
            ImageIO.write(bimage, "jpeg", byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }*/

    public static void saveLeftPart(File sourceImage, File destImage) {
        saveLeftPart(sourceImage.getAbsoluteFile(), destImage.getAbsoluteFile());
    }

    public static void saveRightPart(File sourceImage, File destImage) {
        saveRightPart(sourceImage.getAbsoluteFile(), destImage.getAbsoluteFile());
    }

    public static void saveRightPart(String sourceImagePath, String destImagePath) {
        try {
            BufferedImage bufferedImage = Thumbnails.of(sourceImagePath).scale(1).asBufferedImage();
            int width = bufferedImage.getWidth();
            int height = bufferedImage.getHeight();
            Thumbnails.of(sourceImagePath)
                    .sourceRegion(Positions.BOTTOM_RIGHT, width / 2, height)
                    .size(width / 2, height)
                    .toFile(destImagePath);
        } catch (Exception e) {
            throw new ServiceException(e);
        }
    }

    public static ImageMetaInfo getImageMetaInfo(String filePath) {
        try {
            File file = new File(filePath);
            ImageMetaInfo imageMetaInfo = new ImageMetaInfo();
            BufferedImage bufferedImage = Thumbnails.of(file).scale(1).asBufferedImage();
            imageMetaInfo.setHeight(bufferedImage.getHeight());
            imageMetaInfo.setWidth(bufferedImage.getWidth());
            imageMetaInfo.setFileSize(file.length());
            return imageMetaInfo;
        } catch (Exception e) {
            log.error("图片获取metaInfo错误 path:{}", filePath, e);
        }
        return null;
    }

    public static ImageMetaInfo getImageMetaInfo(byte[] data) {
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(data);
            BufferedImage bufferedImage = Thumbnails.of(byteArrayInputStream).scale(1).asBufferedImage();
            ImageMetaInfo imageMetaInfo = new ImageMetaInfo();
            imageMetaInfo.setHeight(bufferedImage.getHeight());
            imageMetaInfo.setWidth(bufferedImage.getWidth());
            imageMetaInfo.setFileSize(data.length);
            return imageMetaInfo;
        } catch (Exception e) {
            log.error("图片获取metaInfo错误", e);
            return null;
        }
    }

    public static ImageMetaInfo getImageMetaInfoByFfmpeg(File imageFile) {
        try {

            String ffprobePath;
            try {
                ffprobePath = SpringContextUtils.getBean(FfmpegService.class).getFfprobePath();
            } catch (Exception e) {
                ffprobePath = FfmpegServiceImpl.getLibFfprobePath();
            }

            ImageMetaInfo imageMetaInfo = new ImageMetaInfo();
            try {
                FfprobeResult videoInfoProbeResult = VideoUtils.getVideoInfoProbeResult(imageFile.getAbsolutePath(), ffprobePath);
                FfprobeResult.Stream stream = videoInfoProbeResult.getStreams().get(0);
                imageMetaInfo.setHeight(stream.getHeight());
                imageMetaInfo.setWidth(stream.getWidth());
            } catch (Exception e) {
//                log.error("error is", e);

                ImageMetaInfo imageMetaInfo1 = ImageUtils.getImageMetaInfo(imageFile.getAbsolutePath());
                imageMetaInfo.setHeight(imageMetaInfo1.getHeight());
                imageMetaInfo.setWidth(imageMetaInfo1.getWidth());
            }
            imageMetaInfo.setFileSize(imageFile.length());
            return imageMetaInfo;
        } catch (Exception e) {
            log.error("error is", e);
            return getImageMetaInfo(imageFile.getAbsolutePath());
        }
    }


    public static ImageMetaInfo getImageMetaInfoByFfmpeg(byte[] data) {
        try {

            File tempFile = File.createTempFile(UuidUtils.getStringUuid(), "");
            FileUtils.write(data, tempFile);
            return getImageMetaInfoByFfmpeg(tempFile);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


//
//    /**
//     * 转换为webp格式
//     * @param data 图片数据
//     */
//    public static byte[] toWebp(byte[] data) {
//        try {
//            BufferedImage buffImage = ImageIO.read(new ByteArrayInputStream(data));
//            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//            ImageIO.write(buffImage, "webp", byteArrayOutputStream);
//            return byteArrayOutputStream.toByteArray();
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }


    public static boolean support(String filePath) {

        String prefixName = FileUtils.getPrefixName(filePath);
        if (prefixName.contains("webp")) {
            return false;
        }


        return true;

    }

    /**
     * 计算相似程度
     */
    public static double computeSimilarityByPh(byte[] src, byte[] target) {
        try {
            ImagePHash imagePHash = new ImagePHash();
            int distance = imagePHash.distance(src, target);
            //大于10表示不相同 小于5表示很像
            if (distance > 10) {
                return 0.0d;
            }
            int i = distance - 10;
            return (Math.abs(i)) / (double) 10;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static double computeSimilarityByPh(String srcHash, String targetHash) {
        try {
            ImagePHash imagePHash = new ImagePHash();
            int distance = imagePHash.distance(srcHash, targetHash);
            //大于10表示不相同 小于5表示很像
            if (distance > 10) {
                return 0.0d;
            }
            int i = distance - 10;
            return (Math.abs(i)) / (double) 10;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String computePHash(byte[] src) {
        try {
            ImagePHash imagePHash = new ImagePHash();
            return imagePHash.getHash(src);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 计算相似程度
     */
    public static double computeSimilarityByPh(File src, File target) {
        try (FileInputStream srcInput = new FileInputStream(src); FileInputStream targetInput = new FileInputStream(target)) {
            return computeSimilarityByPh(IOUtils.toByteArray(srcInput), IOUtils.toByteArray(targetInput));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }


    /**
     * 计算相似程度
     */
    public static double computeSimilarityByHistogram(byte[] src, byte[] target) {
        try {
            ImageHistogram imagePHash = new ImageHistogram();
            return imagePHash.match(src, target);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 计算相似程度
     */
    public static double computeSimilarityByHistogram(float[] src, float[] target) {
        try {
            ImageHistogram imagePHash = new ImageHistogram();
            return imagePHash.calcSimilarity(src, target);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static float[] computeHistogramData(byte[] src) {
        try {
            ImageHistogram imagePHash = new ImageHistogram();
            return imagePHash.getHistogramData(src);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 计算相似程度(直方图)
     */
    public static double computeSimilarityByHistogram(File src, File target) {
        try (FileInputStream srcInput = new FileInputStream(src); FileInputStream targetInput = new FileInputStream(target)) {
            return computeSimilarityByHistogram(IOUtils.toByteArray(srcInput), IOUtils.toByteArray(targetInput));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public static byte[] getData(BufferedImage bufferedImage) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(bufferedImage, "jpeg", bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    /*
     * pHash-like image hash.
     * Author: Elliot Shepherd (elliot@jarofworms.com
     * Based On: http://www.hackerfactor.com/blog/index.php?/archives/432-Looks-Like-It.html
     */
    private static class ImagePHash {

        private int size = 32;
        private int smallerSize = 8;
        private double[] c;

        public ImagePHash() {
            initCoefficients();
        }

        public ImagePHash(int size, int smallerSize) {
            this.size = size;
            this.smallerSize = smallerSize;
            initCoefficients();
        }

        private void initCoefficients() {
            c = new double[size];
            for (int i = 1; i < size; i++) {
                c[i] = 1;
            }
            c[0] = 1 / Math.sqrt(2.0);
        }


        public int distance(String s1, String s2) {
            int counter = 0;
            for (int k = 0; k < s1.length(); k++) {
                if (s1.charAt(k) != s2.charAt(k)) {
                    counter++;
                }
            }
            return counter;
        }

        // Returns a 'binary string' (like. 001010111011100010) which is easy to do
        // a hamming distance on.
        private String getHash(InputStream is) throws Exception {
            BufferedImage img = ImageIO.read(is);

            /*
             * 1. Reduce size. Like Average Hash, pHash starts with a small image.
             * However, the image is larger than 8x8; 32x32 is a good size. This is
             * really done to simplify the DCT computation and not because it is
             * needed to reduce the high frequencies.
             */
            img = resize(img, size, size);

            /*
             * 2. Reduce color. The image is reduced to a grayscale just to further
             * simplify the number of computations.
             */
            img = grayscale(img);

            double[][] vals = new double[size][size];

            for (int x = 0; x < img.getWidth(); x++) {
                for (int y = 0; y < img.getHeight(); y++) {
                    vals[x][y] = getBlue(img, x, y);
                }
            }

            /*
             * 3. Compute the DCT. The DCT separates the image into a collection of
             * frequencies and scalars. While JPEG uses an 8x8 DCT, this algorithm
             * uses a 32x32 DCT.
             */
            double[][] dctVals = applyDCT(vals);

            /*
             * 4. Reduce the DCT. This is the magic step. While the DCT is 32x32,
             * just keep the top-left 8x8. Those represent the lowest frequencies in
             * the picture.
             */
            /*
             * 5. Compute the average value. Like the Average Hash, compute the mean
             * DCT value (using only the 8x8 DCT low-frequency values and excluding
             * the first term since the DC coefficient can be significantly
             * different from the other values and will throw off the average).
             */
            double total = 0;

            for (int x = 0; x < smallerSize; x++) {
                for (int y = 0; y < smallerSize; y++) {
                    total += dctVals[x][y];
                }
            }
            total -= dctVals[0][0];

            double avg = total / (double) ((smallerSize * smallerSize) - 1);

            /*
             * 6. Further reduce the DCT. This is the magic step. Set the 64 hash
             * bits to 0 or 1 depending on whether each of the 64 DCT values is
             * above or below the average value. The result doesn't tell us the
             * actual low frequencies; it just tells us the very-rough relative
             * scale of the frequencies to the mean. The result will not vary as
             * long as the overall structure of the image remains the same; this can
             * survive gamma and color histogram adjustments without a problem.
             */
            String hash = "";

            for (int x = 0; x < smallerSize; x++) {
                for (int y = 0; y < smallerSize; y++) {
                    if (x != 0 && y != 0) {
                        hash += (dctVals[x][y] > avg ? "1" : "0");
                    }
                }
            }

            return hash;
        }

        private BufferedImage resize(BufferedImage image, int width, int height) {
            BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = resizedImage.createGraphics();
            g.drawImage(image, 0, 0, width, height, null);
            g.dispose();
            return resizedImage;
        }

        private ColorConvertOp colorConvert = new ColorConvertOp(ColorSpace.getInstance(ColorSpace.CS_GRAY), null);

        private BufferedImage grayscale(BufferedImage img) {
            colorConvert.filter(img, img);
            return img;
        }

        private static int getBlue(BufferedImage img, int x, int y) {
            return (img.getRGB(x, y)) & 0xff;
        }

        // DCT function stolen from
        // http://stackoverflow.com/questions/4240490/problems-with-dct-and-idct-algorithm-in-java
        private double[][] applyDCT(double[][] f) {
            int N = size;

            double[][] F = new double[N][N];
            for (int u = 0; u < N; u++) {
                for (int v = 0; v < N; v++) {
                    double sum = 0.0;
                    for (int i = 0; i < N; i++) {
                        for (int j = 0; j < N; j++) {
                            sum += Math.cos(((2 * i + 1) / (2.0 * N)) * u * Math.PI)
                                    * Math.cos(((2 * j + 1) / (2.0 * N)) * v * Math.PI) * (f[i][j]);
                        }
                    }
                    sum *= ((c[u] * c[v]) / 4.0);
                    F[u][v] = sum;
                }
            }
            return F;
        }

        /**
         * @param srcUrl
         * @param canUrl
         * @return 值越小相识度越高，10之内可以简单判断这两张图片内容一致
         * @throws Exception
         * @throws
         */
        public int distance(URL srcUrl, URL canUrl) throws Exception {
            String imgStr = this.getHash(srcUrl.openStream());
            String canStr = this.getHash(canUrl.openStream());
            return this.distance(imgStr, canStr);
        }

        public String getHash(byte[] srcData) throws Exception {
            return this.getHash(new ByteArrayInputStream(srcData));
        }

        /**
         * @param srcData
         * @param canData
         * @return 值越小相识度越高，10之内可以简单判断这两张图片内容一致
         * @throws Exception
         * @throws
         */
        public int distance(byte[] srcData, byte[] canData) throws Exception {
            String imgStr = this.getHash(new ByteArrayInputStream(srcData));
            String canStr = this.getHash(new ByteArrayInputStream(canData));
            return this.distance(imgStr, canStr);
        }

        /**
         * @param srcInput
         * @param canInput
         * @return 值越小相识度越高，10之内可以简单判断这两张图片内容一致
         * @throws Exception
         * @throws
         */
        public int distance(InputStream srcInput, InputStream canInput) throws Exception {
            String imgStr = this.getHash(srcInput);
            String canStr = this.getHash(canInput);
            return this.distance(imgStr, canStr);
        }

        /**
         * @param srcFile
         * @param canFile
         * @return 值越小相识度越高，10之内可以简单判断这两张图片内容一致
         * @throws Exception
         */
        public int distance(File srcFile, File canFile) throws Exception {
            String imageSrcFile = this.getHash(new FileInputStream(srcFile));
            String imageCanFile = this.getHash(new FileInputStream(canFile));
            return this.distance(imageSrcFile, imageCanFile);
        }

    }


    /**
     * @desc 相似图片识别（直方图）
     */
    private static class ImageHistogram {

        private int redBins;
        private int greenBins;
        private int blueBins;

        public ImageHistogram() {
            redBins = greenBins = blueBins = 4;
        }


        private float[] filter(BufferedImage src) {
            int width = src.getWidth();
            int height = src.getHeight();

            int[] inPixels = new int[width * height];
            float[] histogramData = new float[redBins * greenBins * blueBins];
            getRGB(src, 0, 0, width, height, inPixels);
            int index = 0;
            int redIdx = 0, greenIdx = 0, blueIdx = 0;
            int singleIndex = 0;
            float total = 0;
            for (int row = 0; row < height; row++) {
                int tr = 0, tg = 0, tb = 0;
                for (int col = 0; col < width; col++) {
                    index = row * width + col;
                    tr = (inPixels[index] >> 16) & 0xff;
                    tg = (inPixels[index] >> 8) & 0xff;
                    tb = inPixels[index] & 0xff;
                    redIdx = (int) getBinIndex(redBins, tr, 255);
                    greenIdx = (int) getBinIndex(greenBins, tg, 255);
                    blueIdx = (int) getBinIndex(blueBins, tb, 255);
                    singleIndex = redIdx + greenIdx * redBins + blueIdx * redBins * greenBins;
                    histogramData[singleIndex] += 1;
                    total += 1;
                }
            }

            // start to normalize the histogram data
            for (int i = 0; i < histogramData.length; i++) {
                histogramData[i] = histogramData[i] / total;
            }

            return histogramData;
        }

        private float getBinIndex(int binCount, int color, int colorMaxValue) {
            float binIndex = (((float) color) / ((float) colorMaxValue)) * ((float) binCount);
            if (binIndex >= binCount)
                binIndex = binCount - 1;
            return binIndex;
        }

        private int[] getRGB(BufferedImage image, int x, int y, int width, int height, int[] pixels) {
            int type = image.getType();
            if (type == BufferedImage.TYPE_INT_ARGB || type == BufferedImage.TYPE_INT_RGB)
                return (int[]) image.getRaster().getDataElements(x, y, width, height, pixels);
            return image.getRGB(x, y, width, height, pixels, 0, width);
        }

        /**
         * Bhattacharyya Coefficient
         * http://www.cse.yorku.ca/~kosta/CompVis_Notes/bhattacharyya.pdf
         *
         * @return 返回值大于等于0.8可以简单判断这两张图片内容一致
         * @throws IOException
         */
        public double match(File srcFile, File canFile) throws IOException {
            float[] sourceData = this.filter(ImageIO.read(srcFile));
            float[] candidateData = this.filter(ImageIO.read(canFile));
            return calcSimilarity(sourceData, candidateData);
        }

        /**
         * @return 返回值大于等于0.8可以简单判断这两张图片内容一致
         * @throws IOException
         */
        public double match(URL srcUrl, URL canUrl) throws IOException {
            float[] sourceData = this.filter(ImageIO.read(srcUrl));
            float[] candidateData = this.filter(ImageIO.read(canUrl));
            return calcSimilarity(sourceData, candidateData);
        }

        /**
         * @return 返回值大于等于0.8可以简单判断这两张图片内容一致
         * @throws IOException
         */
        public double match(byte[] srcData, byte[] canData) throws IOException {
            float[] sourceData = this.filter(ImageIO.read(new ByteArrayInputStream(srcData)));
            float[] candidateData = this.filter(ImageIO.read(new ByteArrayInputStream(canData)));
            return calcSimilarity(sourceData, candidateData);
        }

        public float[] getHistogramData(byte[] srcData) throws IOException {
            return this.filter(ImageIO.read(new ByteArrayInputStream(srcData)));
        }

        public double calcSimilarity(float[] sourceData, float[] candidateData) {
            double[] mixedData = new double[sourceData.length];
            for (int i = 0; i < sourceData.length; i++) {
                mixedData[i] = Math.sqrt(sourceData[i] * candidateData[i]);
            }

            // The values of Bhattacharyya Coefficient ranges from 0 to 1,
            double similarity = 0;
            for (int i = 0; i < mixedData.length; i++) {
                similarity += mixedData[i];
            }

            // The degree of similarity
            return similarity;
        }

    }


}
