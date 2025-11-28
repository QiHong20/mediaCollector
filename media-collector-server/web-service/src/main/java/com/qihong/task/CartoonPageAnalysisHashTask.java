//package com.qihong.task;
//
//import com.qihong.model.entity.Cartoon;
//import com.qihong.model.entity.CartoonPageHash;
//import com.qihong.model.entity.Library;
//import com.qihong.model.enums.LibraryTypeEnum;
//import com.qihong.service.ICartoonPageHashService;
//import com.qihong.service.ICartoonPageService;
//import com.qihong.service.ICartoonService;
//import com.qihong.service.ILibraryService;
//import com.qihong.utils.FileUtils;
//import com.qihong.utils.ImageUtils;
//import com.qihong.utils.JsonUtils;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections4.CollectionUtils;
//import org.apache.commons.io.IOUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//
//import java.io.File;
//import java.io.InputStream;
//import java.nio.file.Files;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Objects;
//
/// /@Component
//@Slf4j
//public class CartoonPageAnalysisHashTask {
//
//
//    @Autowired
//    private ILibraryService libraryService;
//
//    @Autowired
//    private ICartoonService cartoonService;
//
//    @Autowired
//    private ICartoonPageService cartoonPageService;
//
//    @Autowired
//    private ICartoonPageHashService cartoonPageHashService;
//
//    @Scheduled(cron = "0 * * * * *")
//    public void autoMatch() throws InterruptedException {
//        List<Library> libraryList = libraryService.selectByType(LibraryTypeEnum.CARTOON);
//        for (Library library : libraryList) {
//            if (!Objects.equals(library.getDataAnalyse(), 1)) {
//                continue;
//            }
//            List<String> filePath = Arrays.stream(StringUtils.split(library.getFilePath(), ",")).toList();
//            List<File> collect = filePath.stream()
//                    .distinct()
//                    .map(File::new)
//                    .filter(File::exists)
//                    .toList();
//            if (CollectionUtils.isEmpty(collect)) {
//                continue;
//            }
//            List<Cartoon> cartoonList = cartoonService.selectByLibraryId(library.getId());
//
//            for (Cartoon cartoon : cartoonList) {
//
//                File cartoonFile = new File(cartoon.getFilePath());
//                if (!cartoonFile.exists()) {
//                    continue;
//                }
//
//
//                List<CartoonPage> cartoonPageList = cartoonPageService.selectNotAnalyseHashList(cartoon.getId());
//
//
////                List<CartoonPageHash> list = new ArrayList<>();
//                for (CartoonPage cartoonPage : cartoonPageList) {
//                    File cartoonPageFile = new File(cartoonPage.getFilePath());
//                    if (!cartoonPageFile.exists() || cartoonFile.length() <= 0) {
//                        continue;
//                    }
//
//                    try (InputStream inputStream = Files.newInputStream(cartoonPageFile.toPath())) {
//                        byte[] imageByte = IOUtils.toByteArray(inputStream);
//                        String md5 = FileUtils.md5(imageByte);
//
//                        String pHash = ImageUtils.computePHash(imageByte);
//                        float[] floats = ImageUtils.computeHistogramData(imageByte);
//
//                        CartoonPageHash cartoonPageHash = new CartoonPageHash();
//                        cartoonPageHash.setMd5(md5);
//                        cartoonPageHash.setPerceptualHash(pHash);
//                        cartoonPageHash.setHistogram(JsonUtils.toJson(floats));
//                        cartoonPageHash.setCartoonId(cartoon.getId());
//                        cartoonPageHash.setCartoonPageId(cartoonPage.getId());
//                        cartoonPageHash.setLibraryId(cartoonPage.getLibraryId());
////                        list.add(cartoonPageHash);
//                        cartoonPageHashService.save(cartoonPageHash);
//                    } catch (Exception e) {
//                        log.error("error is：{} ", JsonUtils.toJson(cartoonPage), e);
//                    }
//
//
//                }
////                cartoonPageHashService.saveBatch(list);
//
//
//            }
//
//
//        }
//
//    }
//
//}
