package com.qihong.model.vo;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.net.URI;

@Data
@Slf4j
public class CartoonPageDownloadItem {
    /**
     * 下载地址
     */
    private String url;
    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 排序
     */
    private Integer sort;


    private Integer isCover = 0;


    public static CartoonPageDownloadItem fromUrl(String url) {
        CartoonPageDownloadItem cartoonPageDownloadItem = new CartoonPageDownloadItem();
        cartoonPageDownloadItem.setUrl(url);
        try {
            cartoonPageDownloadItem.setFileName(new File(new URI(url).getPath()).getName());
        } catch (Exception e) {
            log.error("error is", e);
            cartoonPageDownloadItem.setFileName(url);
        }


        return cartoonPageDownloadItem;
    }


}
