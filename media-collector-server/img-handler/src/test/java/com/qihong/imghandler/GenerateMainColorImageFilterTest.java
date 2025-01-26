package com.qihong.imghandler;


import org.junit.jupiter.api.Test;

public class GenerateMainColorImageFilterTest {

    //    private String testImagePath = "C:\\Users\\admin\\Desktop\\三视图\\";
    private String testImagePath = "F:\\temp\\image\\";


    /**
     * 生成图片主要颜色
     *
     * @throws Exception
     */
    @Test
    public void generateMainColorImageFilter() throws Exception {
        ImageHandleUtils.customerConvert(testImagePath + "src.jpg", testImagePath + "-mainColor.jpg",
                new GenerateMainColorImageFilter(10));
    }

}
