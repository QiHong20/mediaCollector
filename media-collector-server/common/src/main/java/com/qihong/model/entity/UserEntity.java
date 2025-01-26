package com.qihong.model.entity;

import com.aliyuncs.utils.StringUtils;
import com.baomidou.mybatisplus.annotation.*;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.model.vo.UserEntityViewConfigVO;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName user_entity
 */
@TableName(value = "user_entity")
@Data
public class UserEntity implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 库i
     */
    private Integer libraryId;

    /**
     * 对象id
     */
    private Integer entityId;

    /**
     * 用户id
     */
    private Integer userId;
    /**
     * @see UserEntityTypeEnum#getType()
     */
    private Integer type;

    /**
     * 观看次数
     */
    private Integer viewCount;

    /**
     * 是否已播放 0 未播放 1 已播放 -1 正在播放
     */
    private Integer viewed;
    /**
     * 看完的时间点
     */
    private Date viewedTime;

    /**
     * 上一次观看的点
     */
    private String lastViewPoint;
    /**
     * 已看百分比
     */
    private Double viewedPercent;

    /**
     * 上一次看的时间
     */
    private Date lastViewTime;

    private String viewConfigJson;

    public UserEntityViewConfigVO getViewConfig() {
        if (StringUtils.isEmpty(viewConfigJson)) {
            return new UserEntityViewConfigVO();
        }
        return BeanUtils.copy(viewConfigJson, UserEntityViewConfigVO.class);
    }




    /**
     * 备注
     */
    private String remark;

    /**
     * 评分
     */
    private Double rate;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;


    @TableField(exist = false)
    private String title;
    @TableField(exist = false)
    private String year;
    @TableField(exist = false)
    private String tvTitle;
    @TableField(exist = false)
    private String tvEpisodeTitle;
    @TableField(exist = false)
    private Integer tvSeasonNumber;
    @TableField(exist = false)
    private Integer tvEpisodeNumber;
    @TableField(exist = false)
    private Integer seasonAmount;
    @TableField(exist = false)
    private Integer episodeAmount;
    @TableField(exist = false)
    private Integer pageAmount;
}
