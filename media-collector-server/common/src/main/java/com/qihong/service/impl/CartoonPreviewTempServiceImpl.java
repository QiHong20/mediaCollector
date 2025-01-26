package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.CartoonPreviewTemp;
import com.qihong.model.enums.DownloadedEnum;
import com.qihong.model.mapper.CartoonPreviewTempMapper;
import com.qihong.service.ICartoonPageService;
import com.qihong.service.ICartoonPreviewTempService;
import com.qihong.service.IConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author qihong
 */
@Service
@Slf4j
public class CartoonPreviewTempServiceImpl extends ServiceImpl<CartoonPreviewTempMapper, CartoonPreviewTemp> implements ICartoonPreviewTempService {

    @Autowired
    private ICartoonPageService cartoonPageService;

    @Autowired
    private ICartoonPreviewTempService cartoonPreviewTempService;


    @Autowired
    private IConfigService configService;

    @Override
    public List<CartoonPreviewTemp> getByCartoonId(int cartoonId) {
        return cartoonPreviewTempService.list(new QueryWrapper<CartoonPreviewTemp>()
                .eq("cartoon_id", cartoonId)
                .orderByAsc("sort")
        );
    }

    @Override
    public void removeByCartoonId(int cartoonId) {
        cartoonPreviewTempService.remove(new QueryWrapper<CartoonPreviewTemp>().eq("cartoon_id", cartoonId));
    }

    @Override
    public CartoonPreviewTemp getByCartoonPageId(Integer cartoonPageId) {
        return cartoonPreviewTempService.getOne(new QueryWrapper<CartoonPreviewTemp>()
                .eq("cartoon_page_id", cartoonPageId)
                .last("limit 1")
        );
    }

    @Override
    public void removeByCartoonPageId(Integer cartoonPageId) {
        cartoonPreviewTempService.remove(new QueryWrapper<CartoonPreviewTemp>().eq("cartoon_page_id", cartoonPageId));
    }

    @Override
    public void setCartoonPreviewTempDownloaded(Integer cartoonPreviewTempId) {
        //仅修改downloaded字段
        CartoonPreviewTemp cartoonPreviewTemp = new CartoonPreviewTemp();
        cartoonPreviewTemp.setId(cartoonPreviewTempId);
        cartoonPreviewTemp.setDownloaded(DownloadedEnum.DONE.getType());
        cartoonPreviewTempService.updateById(cartoonPreviewTemp);
    }
}
