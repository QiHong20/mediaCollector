package com.qihong.imghandler.util;

import java.awt.*;

public class ColorUtils {
    public static final double MaxRGB = 255.0;
    public static double colorDistance(Color a, Color b) {
        int red1 = a.getRed();
        int green1 = a.getGreen();
        int blue1 = a.getBlue();
        int red2 = b.getRed();
        int green2 = b.getGreen();
        int blue2 = b.getBlue();
        double rmean = (red1 + red2) / 2.0d;
        int R = red1 - red2;
        int G = green1 - green2;
        int B = blue1 - blue2;
        return Math.sqrt((2 + rmean / 256d) * (Math.pow(R, 2)) + 4 * (Math.pow(G, 2)) + (2 + (255 - rmean) / 256) * (Math.pow(B, 2)));
    }


    public static double[] rgbToHsl(Color color) {
        int red = color.getRed();
        int blue = color.getBlue();
        int green = color.getGreen();
        double[] hsl = new double[3];

        double b, delta, g, max, min, r;

        double hue, saturation, luminosity;
        /*
         * Convert RGB to HSL colorspace.
         */
        r = (double) red / MaxRGB;
        g = (double) green / MaxRGB;
        b = (double) blue / MaxRGB;
        max = Math.max(r, Math.max(g, b));
        min = Math.min(r, Math.min(g, b));

        hue = 0.0;
        saturation = 0.0;
        luminosity = (min + max) / 2.0;
        delta = max - min;
        if (delta == 0.0) {
            hsl[0] = hue;
            hsl[1] = saturation;
            hsl[2] = luminosity;
            return hsl;
        }
        saturation = delta / ((luminosity <= 0.5) ? (min + max) : (2.0 - max - min));
        if (r == max)
            hue = (g == min ? 5.0 + (max - b) / delta : 1.0 - (max - g) / delta);
        else if (g == max)
            hue = (b == min ? 1.0 + (max - r) / delta : 3.0 - (max - b) / delta);
        else
            hue = (r == min ? 3.0 + (max - g) / delta : 5.0 - (max - r) / delta);
        hue /= 6.0;

        hsl[0] = hue;
        hsl[1] = saturation;
        hsl[2] = luminosity;
        return hsl;
    }
}
