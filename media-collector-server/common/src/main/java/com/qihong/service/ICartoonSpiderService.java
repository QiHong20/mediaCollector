package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.common.Handler;
import com.qihong.common.task.executor.AbstractTaskManager;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.CartoonSpider;
import com.qihong.utils.SpringContextUtils;

public interface ICartoonSpiderService extends IService<CartoonSpider> {

    /**
     * 获取自身引用方法（因多继承bean后 指定primary仍无法解决注入自身引用bean问题
     */
    default ICartoonSpiderService getThis() {
        return SpringContextUtils.getBean(ICartoonSpiderService.class);
    }


    AbstractTaskManager getDownloadTaskManager();

    /**
     * 获取漫画所有的图片page（未下载状态）
     *
     * @param cartoonId
     */
    void getCartoonPages(Integer cartoonId);

//
//    /**
//     * 获取页面内的所有漫画
//     *
//     * @param itemSourceUrl
//     * @param cartoonSpider
//     */
//    void getSiteCartoons(String itemSourceUrl, CartoonSpider cartoonSpider, Handler<Cartoon> getOneHandler);
}
