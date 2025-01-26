package com.qihong.imghandler;


import com.qihong.imghandler.util.ColorCutQuantizer;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * 像素化图片
 * 通过方块大小 （并不是通过间隔多个像素点混合颜色取值）
 */
@NoArgsConstructor
@Slf4j
public class GenerateMainColorImageFilter implements ImageFilter<BufferedImage> {
    private Integer maxColors = 5;

    private int imageWidth;

    private int imageHeight;
    private int mainColorImageWidth = 500;
    private int mainColorImageHeight = 1000;

    public GenerateMainColorImageFilter(Integer maxColors) {
        this.maxColors = maxColors;
    }

    /**
     * 备选
     */

    public GenerateMainColorImageFilter(Integer maxColors, Integer mainColorImageWidth, Integer mainColorImageHeight) {
        this.maxColors = maxColors;
        this.mainColorImageWidth = mainColorImageWidth;
        this.mainColorImageHeight = mainColorImageHeight;
    }

    @Override
    public BufferedImage filter(BufferedImage image) {
        BufferedImage destPicture;
        imageWidth = image.getWidth();
        imageHeight = image.getHeight();
        int[] pixels = new int[imageWidth * imageHeight];
        destPicture = new BufferedImage(mainColorImageWidth, mainColorImageHeight,
                BufferedImage.TYPE_3BYTE_BGR);
        // 获取图像上下文
        Graphics g = createGraphics(destPicture, imageWidth, imageHeight);
        int index = 0;
        for (int i = image.getMinX(); i < imageWidth; i++) {
            for (int j = image.getMinY(); j < imageHeight; j++) {
                pixels[index++] = image.getRGB(i, j);
            }
        }
        ColorCutQuantizer colorCutQuantizer = new ColorCutQuantizer(pixels, maxColors);
        List<Color> quantizedColors = colorCutQuantizer.getQuantizedColors();

        int rowHeight = mainColorImageHeight / this.maxColors;
        for (int i = 0; i < quantizedColors.size(); i++) {
            Color color = quantizedColors.get(i);
            g.setColor(color);
            g.fillRect(0, i * rowHeight, mainColorImageWidth, rowHeight);
        }
        g.dispose();
//        int destWidth=(int)Constant.GIF_WIDTH;
//        int destHeight=(int)(imageHeight/rate);
//        Image scaledInstance = destPicture.getScaledInstance(destWidth, destHeight, Image.SCALE_DEFAULT);
//        BufferedImage i=new BufferedImage()
        return destPicture;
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
