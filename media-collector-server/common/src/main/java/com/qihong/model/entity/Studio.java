package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.SelectItem;
import com.qihong.model.vo.search.tmdb.TmdbMovieDetailVo;
import com.qihong.model.vo.search.tmdb.TmdbTvDetailVo;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * @TableName studio
 */
@TableName(value = "studio")
@Data
public class Studio implements Serializable, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     *
     */
    private String studio;

    @JsonIgnore
    public MovieScraperTypeEnum getScraperTypeEnum() {
        return MovieScraperTypeEnum.parse(scraperType);
    }

    /**
     * 类型
     */
    private Integer scraperType;

    /**
     * 第三方id
     */
    private Integer tmdbId;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public static Studio from(TmdbMovieDetailVo.ProductionCompanies productionCompanies) {
        Studio studio = new Studio();
        studio.setStudio(StringUtils.trim(productionCompanies.getName()));
        studio.setScraperType(MovieScraperTypeEnum.TMDB.getType());
        studio.setTmdbId(productionCompanies.getId());

        return studio;
    }

    public static Studio from(TmdbTvDetailVo.ProductionCompanies productionCompanies) {
        Studio studio = new Studio();
        studio.setStudio(StringUtils.trim(productionCompanies.getName()));
        studio.setScraperType(MovieScraperTypeEnum.TMDB.getType());
        studio.setTmdbId(productionCompanies.getId());
        return studio;
    }


    public static Studio from(String studioName) {
        Studio studio = new Studio();
        studio.setStudio(StringUtils.trim(studioName));
        return studio;
    }


    @Override
    public String getItemLabel() {
        return studio;
    }

    @Override
    public Integer getItemId() {
        return id;
    }


}
