package com.qihong.model.vo;

import com.qihong.model.enums.CartoonScraperTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CartoonScraperMeta {
    /**
     * 刮削类别
     */
    private CartoonScraperTypeEnum cartoonScraperTypeEnum;
//    /**
//     * 电影名称
//     */
//    private String movieName;
    /**
     * 平台id（TMDB ID ,IMDBID等）
     */
    private String target;

    private Integer cartoonId;

    private Integer libraryId;

    private Boolean isChildCartoon = false;

    /**
     * 章节名
     */
    private String episodeName;
    private Integer episodeIndex;
    /**
     * 附带的
     */
    private Object attach;

    public CartoonScraperMeta(CartoonScraperTypeEnum cartoonScraperTypeEnum, Integer cartoonId, Integer libraryId, String target) {
        this(cartoonScraperTypeEnum, cartoonId, libraryId, target, null);
    }

    public CartoonScraperMeta(CartoonScraperTypeEnum cartoonScraperTypeEnum, Integer cartoonId, Integer libraryId, String target, Object attach) {
        this.cartoonScraperTypeEnum = cartoonScraperTypeEnum;
        this.target = target;
        this.cartoonId = cartoonId;
        this.libraryId = libraryId;
        this.attach = attach;
    }


}
