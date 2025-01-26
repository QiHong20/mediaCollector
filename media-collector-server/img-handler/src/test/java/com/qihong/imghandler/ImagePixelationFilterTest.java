package com.qihong.imghandler;

import org.junit.jupiter.api.Test;

public class ImagePixelationFilterTest {

    //    private String testImagePath = "C:\\Users\\admin\\Desktop\\三视图\\";
    private String testImagePath = "F:\\temp\\image\\";

    @Test
    public void ImagePixelationFilter() throws Exception {
        for (int i = 1; i < 100; i++) {
            ImageHandleUtils.customerConvert(testImagePath + "src.jpg", testImagePath + i + ".jpg",
                    new ImagePixelationFilter(i));
        }
    }


    @Test
    public void imageToPixelation2() throws Exception {
        for (int i = 1; i < 50; i++) {
            ImageHandleUtils.customerConvert(testImagePath + "src.jpg", testImagePath + i + "-1" + ".jpg",
                    new ImagePixelationFilter(i, ImagePixelationFilter.PixelationMode.ColorFirst, 4));
        }
    }

    @Test
    public void imageToPixelation3() throws Exception {
        for (int i = 1; i < 50; i++) {
            ImageHandleUtils.customerConvert(testImagePath + "src.jpg", testImagePath + i + "-2" + ".jpg",
                    new ImagePixelationFilter(i, ImagePixelationFilter.PixelationMode.Colors, 4));
        }
    }

    @Test
    public void imageToPixelation4() throws Exception {
        this.imageToPixelation2();
        this.imageToPixelation3();
    }

    @Test
    public void imageToPixelationaa() throws Exception {
        for (int i = 1; i < 50; i++) {
            ImageHandleUtils.customerConvert(testImagePath + "src8.jpg", testImagePath + i + "-1" + ".jpg",
                    new ImageCustomWidthHeightPixelationFilter(i, computeHeight(i), ImageCustomWidthHeightPixelationFilter.PixelationMode.ColorFirst, 4));
        }
    }

    private int computeHeight(int i) {
        int i1 = (int) (i / 6.8 * 5);
        if (i1 <= 0) {
            i1 = 1;
        }
        return i1;

    }

    @Test
    public void imageToPixelationbb() throws Exception {
        for (int i = 1; i < 50; i++) {
            ImageHandleUtils.customerConvert(testImagePath + "src8.jpg", testImagePath + i + "-2" + ".jpg",
                    new ImageCustomWidthHeightPixelationFilter(i, computeHeight(i), ImageCustomWidthHeightPixelationFilter.PixelationMode.Colors, 4));
        }
    }

    @Test
    public void imageToPixelationcc() throws Exception {
        this.imageToPixelationaa();
        this.imageToPixelationbb();
    }


    @Test
    public void imageToPixelationWithGenerateMainColorImageFilter() throws Exception {
        for (int i = 1; i < 100; i++) {
            ImageHandleUtils.customerConvert(testImagePath + "src.jpg", testImagePath + i + ".jpg",
                    new ImagePixelationFilter(i));
        }
    }

}
