package com.qihong.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.encoder.ByteMatrix;
import com.google.zxing.qrcode.encoder.Encoder;
import com.google.zxing.qrcode.encoder.QRCode;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Hashtable;
import java.util.Map;

@Slf4j
public class QrCodeUtils {

//    @Test
//    public  void test1() {
//        int size = 500;
//        try {
////            String bg = "http://img11.hc360.cn/11/busin/109/955/b/11-109955021.jpg";
//            BufferedImage img = QrCodeGenV3.of("msgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgmsgms").setW(size)
//                    .setH(size)
//                    .setErrorCorrection(ErrorCorrectionLevel.H)
//                    .newDrawOptions()
//                    .setEnableScale(true)
//
//                    .setDrawStyle(DrawStyle.CIRCLE)
////                    .newRenderResource(new QrResource().setImg("jihe/a.png")).build()
////                    .createSource(1, 3, new QrResource().setImg("jihe/b.png")).build()
////                    .createSource(3, 1, new QrResource().setImg("jihe/c.png")).build()
////                    .createSource(2, 3, new QrResource().setImg("jihe/e.png")).build()
////                    .createSource(3, 2, new QrResource().setImg("jihe/f.png")).build()
////                    .createSource(2, 2, new QrResource().setImg("jihe/g.png")).build()
////                    .createSource(4, 3, new QrResource().setImg("jihe/h.png")).build().over()
////                    .complete()
////                    .newLogoOptions().setLogo().complete()
////                    .newDetectOptions() // 设置三个探测点的图形
////                    .setResource(new QrResource().setImg("jihe/PDP.png")).complete()
////                    .newBgOptions() // 设置背景图
////                    .setBgStyle(BgStyle.PENETRATE)
////                    .setBg(new QrResource().setImg(bg))
////                    .setStartX(10).setStartY(100)
////                    .complete()
//                    .complete()
//                    .build().asImg();
//            System.out.println("over");
//            ImageIO.write(img, "png", new File("D://1.png"));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    private static ByteMatrix getByteMatrix(String content, ErrorCorrectionLevel errorCorrectionLevel,
                                            Map<EncodeHintType, ?> hints) {
        try {
            QRCode encode = Encoder.encode(content, errorCorrectionLevel, hints);
            return encode.getMatrix();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 创建普通的二维码
     *
     * @param content  内容
     * @param width    图片宽度
     * @param fileType 文件类型
     */
    public static byte[] createNormalQRImage(String content, int width, String fileType) {

        try {
            // Create the ByteMatrix for the QR-Code that encodes the given String
            Hashtable<EncodeHintType, Object> hintMap = new Hashtable<>();
            hintMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hintMap.put(EncodeHintType.CHARACTER_SET, "utf-8");
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            // Make the BufferedImage that are to hold the QRCode
            BitMatrix matrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, width, hintMap);
            int targetWidth = matrix.getWidth();
            int targetHeight = matrix.getHeight();
            BufferedImage image = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
            image.createGraphics();
            Graphics2D graphics = (Graphics2D) image.getGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, targetWidth, targetHeight);
            // Paint and save the image using the ByteMatrix
            graphics.setColor(Color.BLACK);
            for (int i = 0; i < targetWidth; i++) {
                for (int j = 0; j < targetHeight; j++) {
                    if (matrix.get(i, j)) {
                        graphics.fillRect(i, j, 1, 1);
//                        int centerX = i * 2 + 1;
//                        int centerY = j * 2 + 1;
//                        int radius = 1;
//                        graphics.fillOval(centerX - radius, centerY - radius, 2 * radius, 2 * radius); // 绘制圆形点
                    }
                }
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ImageIO.write(image, fileType, byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        ByteMatrix byteMatrix = getByteMatrix("www.baidu.com", ErrorCorrectionLevel.H, null);

        for (byte[] bytes : byteMatrix.getArray()) {
            for (byte aByte : bytes) {
                if (aByte == 1) {
                    System.out.print("*");
                } else {
                    System.out.print(" ");
                }
                System.out.print("--");

            }
            System.out.println();
        }


    }

    /**
     * 创建二维码
     *
     * @param content  内容
     * @param width    宽度
     * @param fileType 文件类型
     */
    public static byte[] createQRImage(String content, int width, String fileType) {

        try {
            // Create the ByteMatrix for the QR-Code that encodes the given String
            Hashtable<EncodeHintType, Object> hintMap = new Hashtable<>();
            hintMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hintMap.put(EncodeHintType.CHARACTER_SET, "utf-8");
            ByteMatrix byteMatrix = getByteMatrix(content, ErrorCorrectionLevel.H, hintMap);
            BufferedImage image = new BufferedImage(width, width, BufferedImage.TYPE_INT_RGB);
            image.createGraphics();
            Graphics2D graphics = (Graphics2D) image.getGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, width, width);
            // Paint and save the image using the ByteMatrix
            graphics.setColor(Color.BLACK);
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < width; j++) {
                    if (byteMatrix.get(i, j) == 1) {
                        graphics.fillRect(i, j, 1, 1);
//                        int centerX = i * 2 + 1;
//                        int centerY = j * 2 + 1;
//                        int radius = 1;
//                        graphics.fillOval(centerX - radius, centerY - radius, 2 * radius, 2 * radius); // 绘制圆形点
                    }
                }
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ImageIO.write(image, fileType, byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
