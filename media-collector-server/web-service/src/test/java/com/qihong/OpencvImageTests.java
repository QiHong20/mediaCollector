package com.qihong;

import net.coobird.thumbnailator.Thumbnails;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class OpencvImageTests {

//    @Test
//    public void test() {
//        MatOfInt parameters = new MatOfInt(Imgcodecs.IMWRITE_WEBP_QUALITY, quality);
//        MatOfByte output = new MatOfByte();
//        if (Imgcodecs.imencode(".webp", image, output, parameters))
//            return output.toArray();
//        else
//            throw new IllegalStateException("Failed to encode the image as webp with quality " + quality);
//    }

    public static void main(String[] args) throws IOException {

//        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);


//        Imgcodecs imgcodecs = new Imgcodecs();
//        Mat imread = imgcodecs.imread("C:\\myfile\\temp\\xxxxxxxxxxxxxa-poster.webp");


        BufferedImage read = ImageIO.read(new File("C:\\myfile\\temp\\xxxxxxxxxxxxxa-poster.webp"));
        Thumbnails.of(read)
                .outputFormat("png")
                .scale(0.1)
                .toOutputStream(new FileOutputStream("C:\\myfile\\1.png"));


    }

}
