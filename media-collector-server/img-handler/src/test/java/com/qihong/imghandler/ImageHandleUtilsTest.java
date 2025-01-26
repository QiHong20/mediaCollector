package com.qihong.imghandler;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class ImageHandleUtilsTest {

    //    private String testImagePath = "C:\\Users\\admin\\Desktop\\三视图\\";
    private String testImagePath = "F:\\temp\\";

    @Test
    public void imageToChar() throws Exception {
        //图片转字符串
        String charStr = ImageHandleUtils.imageToChar(testImagePath + "1.png");
        IOUtils.write(charStr, new FileOutputStream(testImagePath + "dest1.txt"), StandardCharsets.UTF_8);
    }

    @Test
    public void imageToCharImage() throws Exception {
        //图片转字符串图片
        ImageHandleUtils.imageToChar(testImagePath + "1.jpg", testImagePath + "dest1.jpg");
        ImageHandleUtils.imageToChar(testImagePath + "2.jpg", testImagePath + "dest2.jpg");
    }

    @Test
    public void composeImageFilter() throws Exception {
        ImageHandleUtils.customerConvert(testImagePath + "src8.jpg", testImagePath + "dest1.jpg",
                new ComposeImageFilter(
//                        new ImageToCharFilter(),
//                        new ImageGrayFilter(),
                        new ImageGaussianBlurFilter(100),
                        new ImageGaussianBlurFilter(8),
                        new ImageGaussianBlurFilter(4),
                        new ImageGaussianBlurFilter(2),
                        new ImageGaussianBlurFilter(2),
                        new ImageGaussianBlurFilter(2),
                        new ImageGaussianBlurFilter(2),
                        new ImageGaussianBlurFilter(2)
                ));
    }

    @Test
    public void gifToChar() throws Exception {
        //gif转字符串gif
        ImageHandleUtils.gifToChar(testImagePath + "1.gif", testImagePath + "char.gif");
    }




}
