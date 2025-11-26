package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.CartoonFileTypeEnum;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.vo.CartoonListResponseVO;
import com.qihong.model.vo.MoreAuthorCartoonList;
import com.qihong.utils.FileUtils;
import lombok.Data;

import java.io.File;
import java.util.Date;
import java.util.List;

/**
 * 漫画表
 */
@Data
public class Cartoon {
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 漫画名
     */
    private String title;

    @TableField("`desc`")
    private String desc;
    /**
     * 漫画url
     */
    private String url;

    private Integer libraryId;

    private Integer parentId;

    /**
     * 章节名
     */
    private String episodeName;

    /**
     * 第几集
     */
    private Integer episode;

    /**
     * 1 文件夹 2 pdf
     *
     * @see com.qihong.model.enums.CartoonFileTypeEnum#type
     */
    private Integer fileType;

    @JsonIgnore
    public CartoonFileTypeEnum getFileTypeEnum() {
        return CartoonFileTypeEnum.parse(this.fileType);
    }

    /**
     * 1 普通漫画 2 父级漫画（虚拟） 3 子漫画
     */
    private Integer type;

    @JsonIgnore
    public CartoonTypeEnum getTypeEnum() {
        return CartoonTypeEnum.parse(this.type);
    }


//    /**
//     * 是否需要上传百度
//     */
//    private Integer needUploadBd;
//    /**
//     * 上一次上传位置
//     */
//    private String lastUploadPath;

//    /**
//     * 百度上传id
//     */
//    private String bdUploadId;

    /**
     * 评分（平均）
     */
    private Double rate;
    /**
     * 封面版本
     */
    private Integer coverVersion;

    private String parentFilePath;

    /**
     * 漫画文件夹全路径
     */
    private String filePath;

    /**
     * 新的漫画父文件夹 （整理后生效）
     */
    private String newParentFilePath;
    /**
     * 是否需要分析相似度
     */
    private Integer needAnalysisSimilarity;

    /**
     * 作者
     */
    private String author;

    /**
     * 禁漫天堂id
     */
    private Integer jmttId;

    /**
     * 不需要禁漫天堂图片重组
     */
    private Integer notJmttCompose;

    private Integer nhentaiId;

    /**
     * 是否已经匹配过 1 匹配过 0 未匹配
     */
    private Integer matched;
    /**
     * 类型 本地，网络
     */
    private Integer source;
    /**
     * 是否已下载
     */
    private Integer downloaded;

    /**
     * 关联爬虫site
     */
    private Integer spiderId;
    /**
     * 源url
     */
    private String sourceUrl;
    /**
     * 信息文件地址
     */
    private String infoFilePath;
    private String oldFilePath;




    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
    /**
     * 分享者id
     */
    private String sharedResourceUser;
    /**
     * 分享者的resourceid
     */
    private Integer sharedResourceId;
    @TableField(exist = false)
    private List<CartoonPage> cartoonPageList;

    @TableField(exist = false)
    private List<Cartoon> episodeList;

    @TableField(exist = false)
    private List<CartoonTag> tagList;

    @TableField(exist = false)
    private List<CartoonAuthor> authorList;

    @TableField(exist = false)
    private List<EntityCollection> collections;
    @TableField(exist = false)
    private String coverUuid;


    @TableField(exist = false)
    private Integer viewCount;

    @TableField(exist = false)
    private Integer viewed;

    @TableField(exist = false)
    private Long cartoonSize;

    @TableField(exist = false)
    private Double userAvgRate;

    @TableField(exist = false)
    private Integer authorAmount;

    @TableField(exist = false)
    private String authorName;

    @TableField(exist = false)
    private Double userRate;


    @TableField(exist = false)
    private Double quality;

    @TableField(exist = false)
    private Double viewedPercent;

    /**
     * 上一次观看的点
     */
    @TableField(exist = false)
    private String lastViewPoint;


    @TableField(exist = false)
    private Integer pageAmount;
    @TableField(exist = false)
    private Integer childAmount;

    @TableField(exist = false)
    private Date lastViewTime;

    @TableField(exist = false)
    private Object extendProperty;
    @TableField(exist = false)
    private String extendPropertyType;
//    /**
//     * 百度云文件唯一id
//     */
//    private Long bdFsId;

    private Long fileSize;


    @TableField(exist = false)
    private List<CartoonListResponseVO> relationList;

    @TableField(exist = false)
    private List<CartoonListResponseVO> sameNameList;

    @TableField(exist = false)
    private MoreAuthorCartoonList sameAuthorList;

    public void wrap(File cartoonDirectory) {
        if (FileUtils.isDirectory(cartoonDirectory)) {
            this.setTitle(cartoonDirectory.getName());
        } else if (FileUtils.isPdf(cartoonDirectory)) {
            this.setTitle(FileUtils.getPrefixName(cartoonDirectory));
            this.setFileSize(cartoonDirectory.length());
        }

        this.setFilePath(cartoonDirectory.getAbsolutePath());
        this.setParentFilePath(cartoonDirectory.getParentFile().getAbsolutePath());
        this.setNewParentFilePath(cartoonDirectory.getParentFile().getAbsolutePath());
    }
}
