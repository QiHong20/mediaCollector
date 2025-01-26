package com.qihong.common;

import com.qihong.utils.ImageUtils;

import java.io.File;

public class ImageUtilsTests {


    public static void main(String[] args) {

        double i = ImageUtils.computeSimilarityByPh(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\5 - 副本.jpg"));
        System.out.println(i);
        i = ImageUtils.computeSimilarityByPh(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\6 - 副本 - 副本 (2).jpg"));
        System.out.println(i);
        i = ImageUtils.computeSimilarityByPh(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\55.jpg"));
        System.out.println(i);

        i = ImageUtils.computeSimilarityByPh(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\66.jpg"));
        System.out.println(i);

        i = ImageUtils.computeSimilarityByPh(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\77.jpg"));
        System.out.println(i);


        i = ImageUtils.computeSimilarityByHistogram(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\5 - 副本.jpg"));
        System.out.println(i);
        i = ImageUtils.computeSimilarityByHistogram(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\6 - 副本 - 副本 (2).jpg"));
        System.out.println(i);
        i = ImageUtils.computeSimilarityByHistogram(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\55.jpg"));
        System.out.println(i);

        i = ImageUtils.computeSimilarityByHistogram(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\66.jpg"));
        System.out.println(i);

        i = ImageUtils.computeSimilarityByHistogram(new File("F:\\temp_cartoon\\test\\5.jpg"), new File("F:\\temp_cartoon\\test\\77.jpg"));
        System.out.println(i);
    }
}
