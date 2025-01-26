package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.CartoonPreviewTemp;

import java.util.List;

public interface ICartoonPreviewTempService extends IService<CartoonPreviewTemp> {


    List<CartoonPreviewTemp> getByCartoonId(int cartoonId);

    void removeByCartoonId(int cartoonId);

    CartoonPreviewTemp getByCartoonPageId(Integer cartoonPageId);

    void removeByCartoonPageId(Integer cartoonPageId);

    void setCartoonPreviewTempDownloaded(Integer cartoonPreviewTempId);
}
