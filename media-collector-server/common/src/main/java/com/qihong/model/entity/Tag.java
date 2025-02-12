package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.SelectItem;
import com.qihong.model.vo.search.tmdb.TmdbMovieKeywordsVo;
import com.qihong.model.vo.search.tmdb.TmdbTvKeywordsVo;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * @TableName tag
 */
@TableName(value = "tag")
@Data
public class Tag implements Serializable, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * tmdb平台id
     */
    private Integer tmdbId;

    /**
     *
     */
    private String tag;

    private Integer parentId;

    private Integer scraperType;

    @TableField(exist = false)
    private String libraryIds;

    @TableField(exist = false)
    private String exactTag;


    @JsonIgnore
    public MovieScraperTypeEnum getScraperTypeEnum() {
        return MovieScraperTypeEnum.parse(scraperType);
    }

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public static Tag from(TmdbMovieKeywordsVo.Keyword keyword) {

        Tag tag = new Tag();
        tag.setTag(StringUtils.trim(keyword.getName()));
        tag.setTmdbId(keyword.getId());
        tag.setScraperType(MovieScraperTypeEnum.TMDB.getType());
        return tag;

    }

    public static Tag from(TmdbTvKeywordsVo.Keyword keyword) {
        Tag tag = new Tag();
        tag.setTag(StringUtils.trim(keyword.getName()));
        tag.setTmdbId(keyword.getId());
        tag.setScraperType(MovieScraperTypeEnum.TMDB.getType());
        return tag;
    }

    public static Tag from(String name) {

        Tag tag = new Tag();
        tag.setTag(StringUtils.trim(name));
        return tag;

    }


    @Override
    public String getItemLabel() {
        return tag;
    }

    @Override
    public Integer getItemId() {
        return id;
    }


}
