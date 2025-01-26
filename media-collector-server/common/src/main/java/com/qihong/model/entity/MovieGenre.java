package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.vo.SelectItem;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class MovieGenre implements RetainItem, SelectItem<Integer> {
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 电影id
     */
    private Integer movieId;
    @TableField(exist = false)
    private String genre;
    private Integer genreId;

    /**
     * @see BindTypeEnum#getType()
     */
    private Integer type;

    /**
     * @see CartoonScraperTypeEnum#getType()
     */
    private Integer sourceType;

    public static MovieGenre create(String genre) {
        MovieGenre movieGenre = new MovieGenre();
        movieGenre.setGenre(genre);
        return movieGenre;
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
