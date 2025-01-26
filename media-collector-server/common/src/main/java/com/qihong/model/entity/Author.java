package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.SelectItem;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * @TableName author
 */
@TableName(value = "author")
@Data
public class Author implements Serializable, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 类型
     */
    private Integer scraperType;

    private Integer parentId;

    @TableField(exist = false)
    private String libraryIds;

    /**
     * 原名
     */
    private String originalName;

    @JsonIgnore
    public MovieScraperTypeEnum getScraperTypeEnum() {
        return MovieScraperTypeEnum.parse(scraperType);
    }

    /**
     * 姓名
     */
    private String name;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public static Author from(String name) {
        Author author = new Author();
        author.setName(StringUtils.trim(name));
        return author;
    }


    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Integer getItemId() {
        return id;
    }
}
