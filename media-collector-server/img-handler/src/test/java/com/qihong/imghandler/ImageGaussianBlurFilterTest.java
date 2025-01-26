package com.qihong.imghandler;

import org.junit.jupiter.api.Test;

public class ImageGaussianBlurFilterTest {

    //    private String testImagePath = "C:\\Users\\admin\\Desktop\\三视图\\";
    private String testImagePath = "F:\\temp\\image\\";

    @Test
    public void imageToGBlur() {
        ImageHandleUtils.customerConvert(testImagePath + "1.jpg", testImagePath + 2 + ".jpg",
                new ImageGaussianBlurFilter(4));

    }

}
