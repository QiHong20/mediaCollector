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
public class MovieStudio implements RetainItem, SelectItem<Integer> {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer movieId;
    @TableField(exist = false)
    private String studio;

    private Integer studioId;
    /**
     * @see BindTypeEnum#getType()
     */
    private Integer type;

    /**
     * @see CartoonScraperTypeEnum#getType()
     */
    private Integer sourceType;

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
