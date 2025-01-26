//package com.qihong;
//
//import com.luciad.imageio.webp.WebPReadParam;
//import com.luciad.imageio.webp.WebPWriteParam;
//import org.junit.jupiter.api.Test;
//
//import javax.imageio.IIOImage;
//import javax.imageio.ImageIO;
//import javax.imageio.ImageReader;
//import javax.imageio.ImageWriter;
//import javax.imageio.stream.FileImageInputStream;
//import javax.imageio.stream.FileImageOutputStream;
//import java.awt.image.BufferedImage;
//import java.io.File;
//import java.io.IOException;
//
//public class WebpTests {
//
//
////    Webp编码
//    @Test
//    public void encode() throws IOException {
//        String inputPngPath = "test_pic/test.png";
//        String inputJpgPath = "test_pic/test.jpg";
//        String outputWebpPath = "test_pic/test_.webp";
//
//        // Obtain an image to encode from somewhere
//        BufferedImage image = ImageIO.read(new File(inputJpgPath));
//
//        // Obtain a WebP ImageWriter instance
//        ImageWriter writer = ImageIO.getImageWritersByMIMEType("image/webp").next();
//
//        // Configure encoding parameters
//        WebPWriteParam writeParam = new WebPWriteParam(writer.getLocale());
//        writeParam.setCompressionMode(WebPWriteParam.MODE_DEFAULT);
//
//        // Configure the output on the ImageWriter
//        writer.setOutput(new FileImageOutputStream(new File(outputWebpPath)));
//
//        // Encode
//        writer.write(null, new IIOImage(image, null, null), writeParam);
//    }
//
////    Webp解码
//
//    @Test
//    public void decode() throws IOException {
//        String inputWebpPath = "C:\\myfile\\temp\\00002.webp";
//        String outputPngPath = "C:\\myfile\\temp\\00002.png";
//
//        // Obtain a WebP ImageReader instance
//        ImageReader reader = ImageIO.getImageReadersByMIMEType("image/webp").next();
//
//        // Configure decoding parameters
//        WebPReadParam readParam = new WebPReadParam();
//        readParam.setBypassFiltering(true);
//
//        // Configure the input on the ImageReader
//        reader.setInput(new FileImageInputStream(new File(inputWebpPath)));
//
//        // Decode the image
//        BufferedImage image = reader.read(0, readParam);
//
//        ImageIO.write(image, "png", new File(outputPngPath));
//
//
//    }
//}
