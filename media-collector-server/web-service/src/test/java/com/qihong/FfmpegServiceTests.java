package com.qihong;

import com.qihong.model.enums.SubtitleTypeEnum;
import com.qihong.service.FfmpegService;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.Charset;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = Application.class)
@ActiveProfiles("qihong")
@Slf4j
public class FfmpegServiceTests {

    @Autowired
    private FfmpegService ffmpegService;

    @Test
    public void test() {
        System.out.println(ffmpegService.getFfmpegPath());
    }

    @Test
    public void rtmpTest() {

        String ffmpegPath = ffmpegService.getFfmpegPath();
        System.out.println(ffmpegPath);

    }


    @Test
    public void convertSubtitle() throws Exception {
        String filePath = "C:\\volume1\\xxx\\动画\\里番\\1994\\1994-07-08 同級生 夏の終わりに\\(18禁アニメ) 同級生 ～夏の終わりに～ 第1話 「田中美沙」 (SpursEngine 960x720 H.264 AAC).XLSub(1).ssa";
        String encoding = FileUtils.getEncoding(filePath);
        String string = IOUtils.toString(new FileInputStream("C:\\volume1\\xxx\\动画\\里番\\1994\\1994-07-08 同級生 夏の終わりに\\(18禁アニメ) 同級生 ～夏の終わりに～ 第1話 「田中美沙」 (SpursEngine 960x720 H.264 AAC).XLSub(1).ssa"), Charset.forName(encoding));
        log.info(string);

        String text = ffmpegService.convertSubtitleType(new File("C:\\volume1\\xxx\\动画\\里番\\1994\\1994-07-08 同級生 夏の終わりに\\(18禁アニメ) 同級生 ～夏の終わりに～ 第1話 「田中美沙」 (SpursEngine 960x720 H.264 AAC).XLSub(1).ssa"), SubtitleTypeEnum.SRT);

        System.out.println(text);

    }
}
