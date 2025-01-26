//package com.qihong.common.task;
//
//import com.qihong.common.Handler;
//import com.qihong.common.task.executor.BaseTask;
//import com.qihong.utils.PdfUtils;
//import lombok.extern.slf4j.Slf4j;
//
//import java.io.File;
//import java.util.List;
//
///**
// * 生成pdf任务
// */
//@Slf4j
//public class GeneratePdfTask extends BaseTask {
//    /**
//     * 图片列表
//     */
//    private List<File> imageFileList;
//    /**
//     * 输出文件
//     */
//    private File destFile;
//
//    /**
//     * 成功回调
//     */
//    private Handler successHandle;
//    /**
//     * 失败回调
//     */
//    private Handler errorHandle;
//
//    public GeneratePdfTask(List<File> imageFileList, File destFile, Handler successHandle) {
//        this(imageFileList, destFile, successHandle, null);
//    }
//
//    public GeneratePdfTask(List<File> imageFileList, File destFile, Handler successHandle, Handler errorHandle) {
//        this.imageFileList = imageFileList;
//        this.destFile = destFile;
//        this.successHandle = successHandle;
//        this.errorHandle = errorHandle;
//    }
//
//    @Override
//    public void task() {
//        try {
//            PdfUtils.generatePdf(imageFileList, destFile);
//            if (successHandle != null) {
//                successHandle.handle(destFile);
//            }
//        } catch (Exception e) {
//            log.error("error is ", e);
//            if (destFile.exists()) {
//                destFile.delete();
//            }
//            if (errorHandle != null) {
//                errorHandle.handle(null);
//            }
//        }
//    }
//
//    @Override
//    public String getTaskName() {
//        return "生成pdf";
//    }
//}
