package com.qihong;

import com.qihong.utils.ImageUtils;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;

@Slf4j
public class JMTTImagePartTests {
    /**
     * e=漫画id
     * t=图片编号
     */
    private int getNum(Integer e, String t) {
        var a = 10;
        if (e >= 268850) {
            var n = e + t;
//            switch (n = (n = (n = md5(n)).substr(-1)).charCodeAt(),
            String s = DigestUtils.md5Hex(n + "");
            char c = s.charAt(s.length() - 1);

            int i = (int) c;

            i %= 10;

            switch (i) {
                case 0:
                    a = 2;
                    break;
                case 1:
                    a = 4;
                    break;
                case 2:
                    a = 6;
                    break;
                case 3:
                    a = 8;
                    break;
                case 4:
                    a = 10;
                    break;
                case 5:
                    a = 12;
                    break;
                case 6:
                    a = 14;
                    break;
                case 7:
                    a = 16;
                    break;
                case 8:
                    a = 18;
                    break;
                case 9:
                    a = 20;
            }
        }
        return a;
    }

    @Test
    public void test() {
        System.out.println(getNum(366229, "00053"));
    }

    /**
     * var l = a.split(".");
     * l = l[0];
     * for (var o = get_num(aid, l), m = parseInt(s % o), c = 0; c < o; c++) {
     * var g = r
     * , h = Math.floor(s / o)
     * , p = h * c
     * , u = s - h * (c + 1) - m;
     * 0 == c ? h += m : p += m,
     * i.drawImage(e, 0, u, g, h, 0, p, g, h)
     * }
     *
     * @throws IOException    
     */
    @Test
    public void generateImage() throws IOException {
//        BufferedImage read = ImageIO.read(new File("C:\\myfile\\temp_cartoon\\00005.webp"));
        BufferedImage read = ImageIO.read(new File("C:\\myfile\\temp_cartoon\\00002.webp"));
        int num = getNum(366229, "00002");
        log.info("碎片数量：{}", num);
        int height = read.getHeight();
        int width = read.getWidth();
//先%碎片数量，然后减去取的余 ，再整除 ，多出的添加至最后一块
        int more = height % num;


        int everyHeight = (height - more) / num;

        log.info("每块碎片高度：{}", everyHeight);
        log.info("最后一块碎片高度：{}", everyHeight + more);
        int fragmentHeight = 0;

        byte[][] data = new byte[num][];
        for (int i = 0; i < num; i++) {
            fragmentHeight = everyHeight;

            if (i == num - 1) {
                fragmentHeight += more;
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            Thumbnails.of(read)
                    .sourceRegion(0, i * everyHeight, width, fragmentHeight)
                    .scale(1.0)
                    .outputFormat("jpg")
                    .toOutputStream(byteArrayOutputStream);
            data[i] = byteArrayOutputStream.toByteArray();
        }
        ArrayUtils.reverse(data);

        byte[] bytes = ImageUtils.verticalJoin(width, false, data);
        Thumbnails.of(new ByteArrayInputStream(bytes))
                .outputFormat("jpg")
                .scale(1.0)
                .toOutputStream(new FileOutputStream("C:\\myfile\\temp_cartoon\\0002.jpg"));

    }
}
