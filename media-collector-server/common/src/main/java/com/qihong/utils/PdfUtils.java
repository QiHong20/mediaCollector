package com.qihong.utils;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.kernel.pdf.xobject.PdfImageXObject;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.AreaBreak;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.properties.AreaBreakType;
import com.itextpdf.layout.properties.HorizontalAlignment;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class PdfUtils {

    public static void main(String[] args) throws IOException {

//        PdfDataVO analysis = analysis(new File("F:\\temp_cartoon\\一人之下（第001话～第100话）【老木制作】.pdf"));
//        log.info(JsonUtils.toJson(analysis));
//        int i = 2;
////        for (int i = 1; i <= analysis.getPages(); i++) {
////            byte[] pdfImageDataOfPage = getPdfImageDataOfPage(new File("F:\\temp_cartoon\\gy[国漫]【一人之下】PDF\\一人之下（第301话～第400话）【老木制作】.pdf"), i);
//        byte[] pdfImageDataOfPage = getPdfImageDataOfPage(new File("F:\\temp_cartoon\\一人之下（第001话～第100话）【老木制作】.pdf"), i);
//        if (pdfImageDataOfPage != null) {
//            FileUtils.write(pdfImageDataOfPage, new File("F:\\temp\\export" + i + ".jpg"));
//        }
////        }


        byte[] pdfImageDataOfPage = getPdfImageDataOfPage(new File("D://1.pdf"), 1);


    }

    @Data
    public static class PdfDataVO {
        private Integer pages;

        private Float width;

        private Float height;

        private List<PdfImageInfoVO> list;

        @Data
        public static class PdfImageInfoVO {
            private Integer page;
            private String name;
        }

    }

    public static PdfDataVO analysis(File file) {
        try (PdfDocument pdfDocument = new PdfDocument(new PdfReader(file))) {
            PdfDataVO pdfDataVO = new PdfDataVO();
            pdfDataVO.setPages(pdfDocument.getNumberOfPages());
            pdfDataVO.setHeight(pdfDocument.getDefaultPageSize().getHeight());
            pdfDataVO.setWidth(pdfDocument.getDefaultPageSize().getWidth());

            List<PdfDataVO.PdfImageInfoVO> list = new ArrayList<>();
            for (int i = 1; i <= pdfDocument.getNumberOfPages(); i++) {
                PdfPage pdfPage = pdfDocument.getPage(i);
                for (PdfName pdfName : pdfPage.getResources().getResourceNames().stream().toList()) {
                    PdfResources resources = pdfPage.getResources();
                    if (resources == null) {
                        continue;
                    }
                    try {
                        PdfImageXObject image = resources.getImage(pdfName);
                        if (image != null) {

                            PdfDataVO.PdfImageInfoVO pdfImageInfoVO = new PdfDataVO.PdfImageInfoVO();
                            pdfImageInfoVO.setName(pdfName.getValue());
                            pdfImageInfoVO.setPage(i);
                            list.add(pdfImageInfoVO);
                        }
                    } catch (Exception e) {

                    }
                }
            }
            pdfDataVO.setList(list);

            return pdfDataVO;
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

    public static byte[] getPdfImageDataOfPage(File file, Integer page) {
        try (PdfDocument pdfDocument = new PdfDocument(new PdfReader(file))) {
            PdfPage pdfPage = pdfDocument.getPage(page);
            for (PdfName pdfName : pdfPage.getResources().getResourceNames().stream().toList()) {
                PdfImageXObject image = pdfPage.getResources().getImage(pdfName);
                if (image != null) {
                    BufferedImage bufferedImage = image.getBufferedImage();
                    if (bufferedImage == null) {
                        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(image.getImageBytes());
                        BufferedImage read = ImageIO.read(byteArrayInputStream);
                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                        Thumbnails.of(read).scale(1).outputFormat("jpg").toOutputStream(byteArrayOutputStream);
                        return byteArrayOutputStream.toByteArray();
                    }
                    return ImageUtils.getData(bufferedImage);


                }
            }

            return null;

        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }



    public static byte[] getPdfImageDataOfPage(File file, Integer page, String value) {
        try (PdfDocument pdfDocument = new PdfDocument(new PdfReader(file))) {
            PdfPage pdfPage = pdfDocument.getPage(page);
            for (PdfName pdfName : pdfPage.getResources().getResourceNames().stream().toList()) {
                if (StringUtils.equals(value, pdfName.getValue())) {
                    PdfImageXObject image = pdfPage.getResources().getImage(pdfName);
                    if (image != null) {
                        BufferedImage bufferedImage = image.getBufferedImage();
                        if (bufferedImage == null) {
                            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(image.getImageBytes());
                            BufferedImage read = ImageIO.read(byteArrayInputStream);
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            Thumbnails.of(read).scale(1).outputFormat("jpg").toOutputStream(byteArrayOutputStream);
                            return byteArrayOutputStream.toByteArray();
                        }
                        return ImageUtils.getData(bufferedImage);

                    }
                }
            }

            return null;

        } catch (Exception e) {
            log.error("pdf:{} error is ", file.getAbsolutePath(), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 生成pdf
     *
     * @param imageFiles 图片文件地址列表
     * @param destFile   目标文件
     */
    public static void generatePdf(List<File> imageFiles, File destFile) {
//        Document doc = new Document(PageSize.A4, 5, 5, 5, 5); //new一个pdf文档

        try (PdfWriter pdfWriter = new PdfWriter(destFile)) {
            PdfDocument pdfDocument = new PdfDocument(pdfWriter);
//            new RectangleReadOnly(758, 1024), 5, 5, 5, 5
            Document doc = new Document(pdfDocument, new PageSize(758, 1024)); //new一个pdf文档
            doc.setMargins(5, 5, 5, 5);
            int count = 1;
            for (File imageFile : imageFiles) {
//                doc.newPage();  //在pdf创建一页
                Image image = new Image(ImageDataFactory.create(imageFile.getAbsolutePath())); //通过文件路径获取image

//                image.setAlignment(Image.MIDDLE);

                image.setHorizontalAlignment(HorizontalAlignment.CENTER);
                int indentation = 0;
                float scalerX = ((pdfDocument.getDefaultPageSize().getWidth() - doc.getLeftMargin() - doc.getRightMargin() - indentation) / image.getImageWidth());
                float scalerY = ((pdfDocument.getDefaultPageSize().getHeight() - doc.getTopMargin() - doc.getBottomMargin() - indentation) / image.getImageHeight());
                float scale = Math.min(scalerX, scalerY);
                image.scale(scale, scale);
//                image.scalePercent(Math.min(scalerX, scalerY));
                log.info("正在添加第{}张", count++);

                image.setMarginTop((pdfDocument.getDefaultPageSize().getHeight() - doc.getTopMargin() - doc.getBottomMargin() - indentation - image.getImageHeight() * scale) / (float) 2.0);
                doc.add(image);
                doc.add(new AreaBreak(AreaBreakType.NEXT_PAGE));
            }
            doc.close();
        } catch (Exception e) {
            log.error("error is ", e);
        }
    }

    public static byte[] generatePdf(List<File> imageFiles) {
        try {
            File tempFile = generatePdfFile(imageFiles);
            try (FileInputStream fileInputStream = new FileInputStream(tempFile)) {
                return IOUtils.toByteArray(fileInputStream);
            }


        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static File generatePdfFile(List<File> imageFiles) {
        try {
            File tempFile = File.createTempFile(UuidUtils.getStringUuid(), ".temp");
            tempFile.deleteOnExit();
            generatePdf(imageFiles, tempFile);
            return tempFile;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
