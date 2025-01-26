package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.vo.SelectItem;
import lombok.Data;

/**
 * @TableName tv_studio
 */
@TableName(value = "tv_studio")
@Data
public class TvStudio implements RetainItem, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField(exist = false)
    private String studio;

    /**
     *
     */
    private Integer tvId;

    /**
     *
     */
    private Integer studioId;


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
    public Integer getRetainId() {
        return studioId;
    }

    @Override
    public String getItemLabel() {
        return studio;
    }

    @Override
    public Integer getItemId() {
        return studioId;
    }
}
