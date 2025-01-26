package com.qihong.imghandler;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

@Slf4j
public class MathTests {
    @Test
    public void test1() {
        double a = 3;


        double[][] weights = new double[3][3];
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {

                double weight = 1 / (2 * Math.PI * Math.pow(a, 2)) * Math.pow(Math.E, -1 * (Math.pow(x, 2) + Math.pow(y, 2)) / (2 * Math.pow(a, 2)));
                weights[x + 1][y + 1] = weight;
            }
        }
        for (int x = -1; x <= 1; x++) {
            log.info("{}\t{}\t{}", weights[x + 1][0], weights[x + 1][1], weights[x + 1][2]);
        }


    }
}
