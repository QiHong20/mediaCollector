//package com.qihong.common.task;
//
//import com.qihong.common.Handler;
//import com.qihong.common.task.executor.BaseTask;
//import com.qihong.service.ICartoonService;
//import com.qihong.utils.SpringContextUtils;
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//public class CartoonRenameTask extends BaseTask {
//
//    private Integer cartoonId;
//    private String cartoonName;
//    private Handler handler;
//
//    @Override
//    public String getTaskName() {
//        return "重命名或整理所选漫画";
//    }
//
//    public CartoonRenameTask(Integer cartoonId, String cartoonName, Handler handler) {
//        this.cartoonId = cartoonId;
//        this.cartoonName = cartoonName;
//    }
//
//    @Override
//    public void task() {
//        log.info("正在重名名漫画,当前剩余任务数量为：{}", this.getTaskLength());
//        ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
//        cartoonService.cartoonRename(cartoonId, cartoonName);
//        log.info("重名名漫画完成,当前剩余任务数量为：{}", this.getTaskLength() - 1);
//        handler.handle(null);
//
//    }
//}
