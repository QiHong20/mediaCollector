package com.qihong.model.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.qihong.model.entity.RetainItem;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class MovieProducerVO implements RetainItem, SelectItem<Integer> {
    @JsonIgnore
    @TableId(type = IdType.AUTO)
    private Integer id;
    @JsonIgnore
    private Integer movieId;

    @TableField(exist = false)
    private String name;
    private String role;

    private Integer producerId;
    /**
     * @see BindTypeEnum#getType()
     */
    private Integer type;

    /**
     * @see CartoonScraperTypeEnum#getType()
     */
    private Integer sourceType;
    @TableField(exist = false)
    @JacksonXmlProperty(localName = "thumb")
    private String thumb;

    @Override
    public Integer getRetainId() {
        return producerId;
    }

    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Integer getItemId() {
        return producerId;
    }
}
