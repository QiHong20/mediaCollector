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
public class MovieTag implements RetainItem, SelectItem<Integer> {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer movieId;

    private Integer tagId;

    @TableField(exist = false)
    private String tag;

    /**
     * @see BindTypeEnum#getType()
     */
    private Integer type;

    /**
     * @see CartoonScraperTypeEnum#getType()
     */
    private Integer sourceType;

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
