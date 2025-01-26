package com.qihong.imghandler;


import com.qihong.imghandler.util.ColorCutQuantizer;
import com.qihong.imghandler.util.ColorUtils;
import lombok.NoArgsConstructor;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 像素化图片
 * 通过方块大小 （并不是通过间隔多个像素点混合颜色取值）
 */
@NoArgsConstructor
public class ImagePixelationFilter implements ImageFilter<BufferedImage> {
    private Integer pixelationSize = 5;

    private int imageWidth;

    private int imageHeight;

    private int maxColor = 4;
    private PixelationMode pixelationMode = PixelationMode.Default;
    /**
     * 备选
     */
    private List<Color> optionalColorList = new ArrayList<Color>();

    public ImagePixelationFilter(Integer pixelationSize) {
        this.pixelationSize = pixelationSize;
    }

    public ImagePixelationFilter(Integer pixelationSize, PixelationMode mode) {
        this.pixelationSize = pixelationSize;
        this.pixelationMode = mode;
    }

    public ImagePixelationFilter(Integer pixelationSize, PixelationMode mode, int maxColor) {
        this.pixelationSize = pixelationSize;
        this.pixelationMode = mode;
        this.maxColor = maxColor;
    }

    public enum PixelationMode {
        /**
         * 默认的，取左上角第一个像素的颜色 作为块的颜色
         */
        Default,
        /**
         * 首先 获取 该块的所有像素颜色匹配最接近的备选颜色，然后选出次数最多的颜色作为该块的颜色
         */
        Colors,
        /**
         * 首先 获取 该块左上角第一个像素的颜色，然后将该颜色匹配最接近的备选颜色作为该块的额颜色
         */
        ColorFirst;
    }


    @Override
    public BufferedImage filter(BufferedImage image) {
        BufferedImage destPicture;
        imageWidth = image.getWidth();
        imageHeight = image.getHeight();
        destPicture = new BufferedImage(imageWidth, imageHeight,
                BufferedImage.TYPE_3BYTE_BGR);

        if (this.pixelationMode.equals(PixelationMode.ColorFirst) || this.pixelationMode.equals(PixelationMode.Colors)) {
            int index = 0;
            int[] pixels = new int[imageWidth * imageHeight];
            for (int i = image.getMinX(); i < imageWidth; i++) {
                for (int j = image.getMinY(); j < imageHeight; j++) {
                    pixels[index++] = image.getRGB(i, j);
                }
            }

            ColorCutQuantizer colorCutQuantizer = new ColorCutQuantizer(pixels, this.maxColor);
            this.optionalColorList = colorCutQuantizer.getQuantizedColors();
        }

        // 获取图像上下文
        Graphics g = createGraphics(destPicture, imageWidth, imageHeight);
        for (int i = image.getMinX(); i < imageWidth; i += pixelationSize) {
            for (int j = image.getMinY(); j < imageHeight; j += pixelationSize) {
                Color color = this.computeColor(image, i, j);
                g.setColor(color);
                g.fillRect(i, j, pixelationSize, pixelationSize);
            }
        }
        g.dispose();
//        int destWidth=(int)Constant.GIF_WIDTH;
//        int destHeight=(int)(imageHeight/rate);
//        Image scaledInstance = destPicture.getScaledInstance(destWidth, destHeight, Image.SCALE_DEFAULT);
//        BufferedImage i=new BufferedImage()
        return destPicture;
    }

    private Color computeColor(BufferedImage image, int i, int j) {
        Color color = null;
        switch (this.pixelationMode) {
            case Default:
                color = new Color(image.getRGB(i, j));
                break;
            case Colors:
                //获取所有的像素点
                int maxi = Math.min((i + this.pixelationSize), imageWidth);
                int maxj = Math.min((j + this.pixelationSize), imageHeight);
                List<Color> boxAllColorList = new ArrayList<>();
                for (; i < maxi; i++) {
                    for (; j < maxj; j++) {
                        boxAllColorList.add(new Color(image.getRGB(i, j)));
                    }
                }
                //计算该颜色最接近的颜色（通过传进来的颜色数组）
                List<Color> distCurrColorList = new ArrayList<>();
                for (Color curColor : boxAllColorList) {
                    double minDistance = Double.MAX_VALUE;
                    Color distColor = null;
                    for (Color optionalColor : optionalColorList) {
                        double distance = ColorUtils.colorDistance(curColor, optionalColor);
                        if (distance < minDistance) {
                            minDistance = distance;
                            distColor = optionalColor;
                        }
                    }
                    distCurrColorList.add(distColor);
                }
                //获取最多的那个颜色
                Map<Color, List<Color>> collect = distCurrColorList
                        .stream()
                        .collect(Collectors.groupingBy(v -> v));

                int maxCount = 0;
                for (Color colorKeySet : collect.keySet()) {
                    List<Color> colors = collect.get(colorKeySet);
                    if (maxCount < colors.size()) {
                        maxCount = colors.size();
                        color = colorKeySet;
                    }
                }
                break;
            case ColorFirst:
                double minDistance = Double.MAX_VALUE;
                Color tempColor = null;
                for (Color optionalColor : optionalColorList) {
                    double distance = ColorUtils.colorDistance(new Color(image.getRGB(i, j)), optionalColor);
                    if (distance < minDistance) {
                        minDistance = distance;
                        tempColor = optionalColor;
                    }
                }
                color = tempColor;
                break;

        }
        return color;
    }

    /**
     * 画板默认一些参数设置
     *
     * @param image  图片
     * @param width  图片宽
     * @param height 图片高
     * @return
     */
    private static Graphics createGraphics(BufferedImage image, int width,
                                           int height) {
        Graphics g = image.createGraphics();
        g.setColor(null); // 设置背景色
        g.fillRect(0, 0, width, height);// 绘制背景
        g.setColor(Color.BLACK); // 设置前景色
        return g;
    }
}
