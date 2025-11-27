//package com.qihong.service;
//
//import com.baomidou.mybatisplus.extension.service.IService;
//import com.qihong.common.task.executor.AbstractTaskManager;
//import com.qihong.common.task.executor.BaseTask;
//import com.qihong.model.vo.CartoonPageVO;
//import com.qihong.model.vo.LibraryBaiduUploadCondition;
//
//import java.io.File;
//import java.io.IOException;
//import java.io.OutputStream;
//import java.util.Comparator;
//import java.util.List;
//import java.util.Locale;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
//public interface ICartoonPageService extends IService<CartoonPage> {
//
//    default Integer getPageIndex(String name) {
//
//        try {
//            String target = name.toLowerCase(Locale.ROOT);
//            target = target.replaceAll("\\(", "");
//            target = target.replaceAll("\\)", "");
//            Matcher matcher = Pattern.compile("^.*?(\\d+)\\.(jpg|webp|png|jpeg)", Pattern.DOTALL).matcher(target);
//            while (matcher.find()) {
//                return Integer.parseInt(matcher.group(1));
//            }
//        } catch (Exception e) {
//
//        }
//        return 9999999;
//    }
//
//    default void sort(List<CartoonPage> list) {
//        list.sort(Comparator.comparingInt(a -> getPageIndex(new File(a.getFilePath()).getName())));
//    }
//
//    AbstractTaskManager getDataUpdateTaskManager();
//
//    List<CartoonPage> getByCartoonId(Integer cartoonId);
//
//    CartoonPage getByCartoonIdAndFileName(Integer id, String cartoonFileName);
//
//
//    void removeByCartoonId(Integer cartoonId);
//
//    /**
//     * 保存一个本地的漫画page
//     */
//    CartoonPage saveLocalPage(Integer cartoonId, File cartoonFile, Integer libraryId);
//
//    CartoonPage getByUrl(Integer cartoonId, String imageUrl);
//
//    void setCartoonPageDownloaded(Integer cartoonPageId);
//
//    CartoonPage getByCartoonIdAndIndex(Integer id, Integer resourceIndex);
//
//
//    CartoonPage getByFilePath(String absolutePath);
//
//    CartoonPage getByUuid(String uuid);
//
//    List<CartoonPage> selectByCartoonId(Integer cartoonId);
//
//    void uploadBd(Integer cartoonPageId, BaseTask.ProgressHandler progressHandler);
//
//    void checkAndSave(Integer cartoonId, List<CartoonPage> pageList);
//
//    void download(Integer cartoonPageId);
//
//    /**
//     * 查找未分析图片hash的page
//     *
//     * @param cartoonId 漫画id
//     */
//    List<CartoonPage> selectNotAnalyseHashList(Integer cartoonId);
//
//    CartoonPage getCover(Integer cartoonId);
//
//    long countUnDownloadedByCartoonId(Integer cartoonId);
//
//    List<CartoonPage> selectList(CartoonPageVO cartoonPageVO);
//
//    long getSumFileSizeByLibraryId(Integer id);
//
//    File getFileByUuid(String uuid);
//
//    void uploadBd(Integer integer);
//
//    List<LibraryBaiduUploadCondition> getLibraryBaiduUploadCondition();
//
//    byte[] getBytesByUuid(String uuid);
//
//    byte[] readByteRange(CartoonPage cartoonPage, long start, long end) throws IOException;
//
//    void readByteRange(OutputStream os, CartoonPage cartoonPage, long start, long end) throws IOException;
//
//    BaseTask updateCartoonPageInfo(Integer id);
//
//}
