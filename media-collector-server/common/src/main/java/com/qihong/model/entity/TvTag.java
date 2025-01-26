package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.vo.SelectItem;
import lombok.Data;

/**
 * @TableName tv_tag
 */
@TableName(value = "tv_tag")
@Data
public class TvTag implements RetainItem, SelectItem<Integer> {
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
    private Integer tagId;

    @TableField(exist = false)
    private String tag;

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

    @Override
    public String getItemLabel() {
        return tag;
    }

    @Override
    public Integer getItemId() {
        return tagId;
    }

    @Override
    public Integer getRetainId() {
        return tagId;
    }
}
