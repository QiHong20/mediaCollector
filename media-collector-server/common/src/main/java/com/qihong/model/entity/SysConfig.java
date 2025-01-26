package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;


@Data
public class SysConfig {
    @TableId(type = IdType.AUTO)
    private Integer id;
    @TableField(value = "`section`")
    private String section;
    @TableField(value = "`key`")
    private String key;
    @TableField(value = "`value`")
    private String value;
}
