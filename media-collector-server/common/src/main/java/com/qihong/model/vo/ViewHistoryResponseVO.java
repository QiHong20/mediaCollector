package com.qihong.model.vo;

import com.qihong.model.entity.UserEntity;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.Date;

@Data
public class ViewHistoryResponseVO {
    private String title;

    private String year;

    private String tvTitle;

    private Integer tvSeasonNumber;
    private Integer tvEpisodeNumber;

    private Integer seasonAmount;

    private Integer episodeAmount;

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
     * @see UserEntityTypeEnum#getType()
     */
    private Integer type;


    /**
     * 上一次观看的点
     */
    private String lastViewPoint;

    /**
     * 上一次看的时间
     */
    private Date lastViewTime;

    private String tvEpisodeTitle;
    private Integer pageAmount;

    public static ViewHistoryResponseVO from(UserEntity userEntity) {
        ViewHistoryResponseVO copy = BeanUtils.copy(userEntity, ViewHistoryResponseVO.class);
        copy.setId(copy.getEntityId());
        return copy;
    }
}
