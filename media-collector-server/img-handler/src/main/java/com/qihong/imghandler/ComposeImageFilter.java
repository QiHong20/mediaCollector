package com.qihong.imghandler;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 组合
 */
public class ComposeImageFilter implements ImageFilter {

    private List<ImageFilter> imageFilterList = new ArrayList<>();

    public ComposeImageFilter(ImageFilter... imageFilter) {
        imageFilterList.addAll(Arrays.asList(imageFilter));
    }

    @Override
    public Object filter(BufferedImage image) {

        Object o = image;
        for (ImageFilter imageFilter : imageFilterList) {
            if (o instanceof BufferedImage) {
                o = imageFilter.filter((BufferedImage) o);
            } else {
                throw new RuntimeException("只有最后一个能返回非BufferedImage的对象");
            }
        }
        return o;
    }
}
