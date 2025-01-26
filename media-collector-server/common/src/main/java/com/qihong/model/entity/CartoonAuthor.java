package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.vo.SelectItem;
import lombok.Data;

/**
 * @TableName cartoon_author
 */
@TableName(value = "cartoon_author")
@Data
public class CartoonAuthor implements RetainItem , SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     *
     */
    private Integer cartoonId;

    /**
     *
     */
    private Integer authorId;

    /**
     * @see BindTypeEnum#getType()
     */
    private Integer type;

    /**
     * @see CartoonScraperTypeEnum#getType()
     */
    private Integer sourceType;

    @TableField(exist = false)
    private String name;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @Override
    public Integer getRetainId() {
        return authorId;
    }

    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Integer getItemId() {
        return authorId;
    }
}
