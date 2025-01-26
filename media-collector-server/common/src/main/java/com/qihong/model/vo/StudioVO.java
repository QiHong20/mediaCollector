package com.qihong.model.vo;

import com.qihong.model.entity.Studio;
import lombok.Data;

/**
 * @TableName studio
 */
@Data
public class StudioVO extends Studio {
    private Integer libraryId;

    private Integer limit;

}
