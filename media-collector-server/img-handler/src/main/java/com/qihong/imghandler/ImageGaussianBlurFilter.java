package com.qihong.imghandler;


import lombok.extern.slf4j.Slf4j;

import java.awt.image.BufferedImage;

/**
 * 高斯模糊滤镜
 * 参考地址 http://www.ruanyifeng.com/blog/2012/11/gaussian_blur.html
 */
@Slf4j
public class ImageGaussianBlurFilter implements ImageFilter<BufferedImage> {

    /**
     * 模糊半径
     */
    private Integer blurSize;

    private Integer imageWidth;
    private Integer imageHeight;

    private double[][] weights;
    private double a = 0.5;

    public ImageGaussianBlurFilter() {
        this(2);
    }

    public ImageGaussianBlurFilter(Integer blurSize) {
        this.blurSize = blurSize;
        //以当前点位原点，计算周围的权重
        //构造

        int size = blurSize * 2 + 1;
        weights = new double[size][size];
        double sum = 0;
        for (int x = -blurSize; x <= blurSize; x++) {
            for (int y = -blurSize; y <= blurSize; y++) {
                double weight = 1 / (2 * Math.PI * Math.pow(a, 2)) * Math.pow(Math.E, -1 * (Math.pow(x, 2) + Math.pow(y, 2)) / (2 * Math.pow(a, 2)));
                weights[x + blurSize][y + blurSize] = weight;
                sum += weight;
            }
        }
//        log.info("{}", weights);
        for (int x = -blurSize; x <= blurSize; x++) {
            for (int y = -blurSize; y <= blurSize; y++) {
                weights[x + blurSize][y + blurSize] = weights[x + blurSize][y + blurSize] / sum;
            }
        }
    }

    @Override
    public BufferedImage filter(BufferedImage image) {
        BufferedImage destPicture;
        this.imageWidth = image.getWidth();
        this.imageHeight = image.getHeight();
        destPicture = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_3BYTE_BGR);
        // 获取图像上下文
//        Graphics g = createGraphics(destPicture, imageWidth, imageHeight);
        int count = 0;
        for (int i = image.getMinX(); i < imageWidth; i++) {
            for (int j = image.getMinY(); j < imageHeight; j++) {
                //高斯模糊
                int rgb = this.getGaussianBlurPixel(i, j, image);
                destPicture.setRGB(i, j, rgb);
                if (count % 10000 == 0) {
                    log.info("处理第{}个像素点，共{}个", count, imageHeight * imageWidth);
                }
                count++;
            }
        }
        return destPicture;
    }

    /**
     * 获取周围点的信息，计算权重，通过周围点的权重计算最后的均值
     *
     * @param i
     * @param j
     * @param image
     * @return
     */
    private int getGaussianBlurPixel(int i, int j, BufferedImage image) {
        double avgRed = 0;
        double avgGreen = 0;
        double avgBlue = 0;
        //获取平均值
        for (int x = -blurSize; x <= blurSize; x++) {
            for (int y = -blurSize; y <= blurSize; y++) {
                int targetX = i + x;
                int targetY = j + y;
                if (targetX < 0 || targetX >= this.imageWidth
                        || targetY < 0 || targetY >= this.imageHeight) {
                    continue;
                }
                Object data = image.getRaster().getDataElements(targetX, targetY, null);
                int red = image.getColorModel().getRed(data);
                int green = image.getColorModel().getGreen(data);
                int blue = image.getColorModel().getBlue(data);
                avgRed += (double) red * weights[x + blurSize][y + blurSize];
                avgGreen += (double) green * weights[x + blurSize][y + blurSize];
                avgBlue += (double) blue * weights[x + blurSize][y + blurSize];


            }
        }
        //这里将r、g、b再转化为rgb值，因为bufferedImage没有提供设置单个颜色的方法，只能设置rgb。rgb最大为8388608，当大于这个值时，应减去255*255*255即16777216
        int rgb = (((int) avgRed * 256 + (int) avgGreen) * 256 + (int) avgBlue);

        if (rgb > 8388608) {
            rgb = rgb - 16777216;
        }
        return rgb;


    }
}
