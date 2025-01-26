package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.vo.SelectItem;
import lombok.Data;

/**
 * @TableName tv_genre
 */
@TableName(value = "tv_genre")
@Data
public class TvGenre implements RetainItem, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     *
     */
    private Integer tvId;

    /**
     *
     */
    private Integer genreId;

    @TableField(exist = false)
    private String genre;

    /**
     * @see BindTypeEnum#getType()
     */
    private Integer type;

    /**
     *
     */
    private Integer sourceType;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public static TvGenre create(String genre) {
        TvGenre tvGenre = new TvGenre();
        tvGenre.setGenre(genre);
        return tvGenre;
    }

    @Override
    public Integer getRetainId() {
        return genreId;
    }

    @Override
    public String getItemLabel() {
        return genre;
    }

    @Override
    public Integer getItemId() {
        return genreId;
    }
}
