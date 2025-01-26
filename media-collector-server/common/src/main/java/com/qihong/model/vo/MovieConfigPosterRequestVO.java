package com.qihong.model.vo;

import lombok.Data;

@Data
public class MovieConfigPosterRequestVO {
    /**
     * 电影id
     */
    private Integer movieId;
    /**
     * 预览图片id
     */
    private Integer moviePreviewId;
}
