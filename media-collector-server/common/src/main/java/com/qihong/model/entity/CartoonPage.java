package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.CartoonPageSourceEnum;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.enums.DownloadedEnum;
import com.qihong.model.vo.CartoonPageDownloadItem;
import com.qihong.utils.FileUtils;
import com.qihong.utils.JsonUtils;
import com.qihong.utils.PdfUtils;
import com.qihong.utils.UuidUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.Date;

/**
 * 漫画page表（每张页的各项信息）
 */
@Data
@Slf4j
public class CartoonPage {
    @TableId(type = IdType.AUTO)
    private Integer id;


    /**
     * uuid
     */
    @TableField(fill = FieldFill.INSERT)
    private String uuid = UuidUtils.getStringUuid();
    /**
     * 漫画id
     */
    private Integer cartoonId;
    /**
     * 文件全路径
     */
    private String filePath;

    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 父文件夹路径
     */
    private String parentFilePath;
    /**
     * 图片url
     */
    private String url;
    /**
     * 库id
     */
    private Integer libraryId;
    /**
     * 文件大小
     */
    private Long fileSize;
    /**
     * 宽度
     */
    private Integer width;
    /**
     * 高度
     */
    private Integer height;
    /**
     * 是否已下载
     *
     * @see DownloadedEnum#getType()
     */
    private Integer downloaded;

    /**
     * 是否是封面  1 是  0 否
     */
    private Integer isCover;

    /**
     * @see CartoonPageSourceEnum#getType()
     */
    private Integer source;

    @JsonIgnore
    public CartoonPageSourceEnum getSourceEnum() {
        return CartoonPageSourceEnum.parse(source);
    }

    /**
     * 来源类型
     *
     * @see CartoonScraperTypeEnum#getType()
     */
    private Integer sourceType;

    @JsonIgnore
    public CartoonScraperTypeEnum getSourceTypeEnum() {
        return CartoonScraperTypeEnum.parse(sourceType);
    }

    /**
     * 排序，从小到大
     */
    private Integer sort;

    private String pdfPos;

    @JsonIgnore
    public PdfUtils.PdfDataVO.PdfImageInfoVO getPdfPosVO() {
        return JsonUtils.parse(this.getPdfPos(), PdfUtils.PdfDataVO.PdfImageInfoVO.class);
    }


    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    private String oldFilePath;

//    /**
//     * 百度上传id
//     */
//    private String bdUploadId;
//
//    /**
//     * 是否需要上传百度
//     */
//    private Integer needUploadBd;
//    /**
//     * 上一次上传位置
//     */
//    private String lastUploadPath;
//
//    /**
//     * 百度云文件唯一id
//     */
//    private Long bdFsId;


    @TableField(exist = false)
    private Integer isFavorite;


    @TableField(exist = false)
    private Cartoon cartoon;


    public static CartoonPage from(CartoonPageDownloadItem cartoonPageDownloadItem, Cartoon cartoon) {

        CartoonPage cartoonPage = new CartoonPage();
        cartoonPage.setUrl(cartoonPageDownloadItem.getUrl());
        cartoonPage.setCartoonId(cartoon.getId());
        cartoonPage.setSort(cartoonPageDownloadItem.getSort());
        File directoryFile = new File(cartoon.getFilePath());
        File file = new File(directoryFile, FileUtils.getCanSaveFileName(cartoonPageDownloadItem.getFileName()));
        cartoonPage.setFilePath(file.getAbsolutePath());
        cartoonPage.setFileName(file.getName());
        cartoonPage.setDownloaded(0);
//        cartoonPage.setNeedUploadBd(1);
        cartoonPage.setParentFilePath(directoryFile.getAbsolutePath());
        cartoonPage.setSource(CartoonPageSourceEnum.NETWORK.getType());
        cartoonPage.setLibraryId(cartoon.getLibraryId());
        cartoonPage.setIsCover(cartoonPageDownloadItem.getIsCover());


        return cartoonPage;

    }
}
