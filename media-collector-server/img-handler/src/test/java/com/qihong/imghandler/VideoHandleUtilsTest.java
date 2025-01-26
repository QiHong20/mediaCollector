package com.qihong.imghandler;

import org.junit.jupiter.api.Test;

public class VideoHandleUtilsTest {

    private String testPath = "F:\\temp\\video\\";

    @Test
    public void buildGif() throws Exception {
        //视频转gif
        VideoHandleUtils.buildGif(testPath + "1.mp4", testPath + "1.gif");

    }

    @Test
    public void buildCharGif() throws Exception {
        //视频转字符串gif
        VideoHandleUtils.buildCharGif(testPath + "123.mp4", testPath + "123.gif");


    }

    @Test
    public void buildCharGifWithTime() throws Exception {
        //视频转字符串gif 指定时间
        VideoHandleUtils.buildCharGif(testPath + "1.mp4", testPath + "dest10-5000.gif", 0, 5000);
    }

    @Test
    public void buildGifVideo() throws Exception {
        //视频转字符串视频
//         VideoHandleUtils.buildGifVideo("F:\\workspace\\idea-workspace\\img2char\\test\\videos\\1.mp4","F:\\workspace\\idea-workspace\\img2char\\test\\videos\\dest1.mp4");
        VideoHandleUtils.buildGifVideo(testPath + "1.mp4", testPath + "dest1.mp4");
//         VideoHandleUtils.buildGifVideo("F:\\workspace\\idea-workspace\\img2char\\test\\videos\\Reimu 灵梦+音乐.mp4","C:\\Users\\mis\\Desktop\\images\\Reimu 灵梦+音乐dest.mp4",null,1000);
        //VideoHandleUtils.fetchFrame("F:\\workspace\\idea-workspace\\img2char\\test\\videos\\123.mp4","C:\\Users\\mis\\Desktop\\images\\123.jpg",null);
        // VideoHandleUtils.buildGif("F:\\workspace\\idea-workspace\\img2char\\test\\videos\\Reimu 灵梦+音乐.mp4","C:\\Users\\mis\\Desktop\\images\\Reimu 灵梦+音乐gray.gif",null,15000,new GrayFilter(), VideoHandleUtils.ConvertRangeType.Time);

//        VideoHandleUtils.buildGifVideo("F:\\workspace\\idea-workspace\\img2char\\test\\videos\\极乐净土.mp4", "C:\\Users\\mis\\Desktop\\images\\charDest2.mp4",null,15000);
//        VideoHandleUtils.buildCharGif("F:\workspace\idea-workspace\img2char\test\videos\\极乐净土.mp4","C:\\Users\\mis\\Desktop\\images\\xxx.gif",null,2500);
    }

    @Test
    public void buildVideo() throws Exception {
        //视频转字符串视频
        VideoHandleUtils.buildVideo("F:\\temp\\功夫\\功夫.mkv",
                "F:\\temp_test\\功夫2.mkv",
                0,
                10000,
                new ComposeImageFilter(
                        new ImageScaleFilter(1),
                        new ImagePixelationFilter(20)
                )
        );
    }


}
