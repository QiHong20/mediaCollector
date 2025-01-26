package com.qihong.imghandler;

import java.awt.image.BufferedImage;

public interface ImageFilter<T> {
    T filter(BufferedImage image);
}
