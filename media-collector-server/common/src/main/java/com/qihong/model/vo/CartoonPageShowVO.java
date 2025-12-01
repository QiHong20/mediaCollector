package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.CartoonPageSourceEnum;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.enums.DownloadedEnum;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.service.JmttCartoonScraperService;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.FileUtils;
import lombok.Data;

import java.util.Objects;

@Data
public class CartoonPageShowVO {
    private Integer id;
    /**
     * uuid
     */
    private String uuid;

    /**
     * 漫画id
     */
    private Integer cartoonId;

    /**
     * 是否是封面  1 是  0 否
     */
    private Integer isCover;

    private Integer libraryType = LibraryTypeEnum.CARTOON_PAGE.getType();

    /**
     * 文件名
     */
    private String fileName;

    @JsonProperty
    public String getTitle() {
        return fileName;
    }

    /**
     * 排序，从小到大
     */
    private Integer sort;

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
     * @see CartoonPageSourceEnum#getType()
     */
    private Integer source;

    /**
     * jmttParts
     */
    private Integer jmttParts = 0;
    /**
     * 文件全路径
     */
    private String filePath;

    private Integer isFavorite;
    private Boolean isVideo = false;

    public static CartoonPageShowVO from(MovieFile cartoonPage) {
        CartoonPageShowVO copy = BeanUtils.copy(cartoonPage, CartoonPageShowVO.class);
//            copy.setFileName(new File(cartoonPage.getFilePath()).getName());
        if (Objects.equals(cartoonPage.getSource(), 1)
                && Objects.equals(cartoonPage.getSourceTypeEnum(), CartoonScraperTypeEnum.JMTT)
                && !Objects.equals(1, cartoonPage.getIsCover())
        ) {

            Cartoon cartoon = cartoonPage.getCartoon();
            if (cartoon != null && Objects.equals(cartoon.getNotJmttCompose(), 0)) {
                int num = JmttCartoonScraperService.getNum(cartoon.getJmttId(), FileUtils.getPrefixName(cartoonPage.getFileName()));
                copy.setJmttParts(num);
            }

        }
        copy.setIsVideo(cartoonPage.isVideo());

        return copy;
    }
}
