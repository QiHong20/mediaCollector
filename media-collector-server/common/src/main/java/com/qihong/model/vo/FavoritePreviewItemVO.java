package com.qihong.model.vo;

import com.qihong.model.entity.MoviePreview;
import com.qihong.utils.BeanUtils;
import lombok.Data;

@Data
public class FavoritePreviewItemVO extends MoviePreviewListResponseVO.MoviePreviewItemVO {

    private Integer movieId;

    private Integer tvEpisodeId;

    public static FavoritePreviewItemVO from(MoviePreview moviePreview) {
        FavoritePreviewItemVO copy = BeanUtils.copy(moviePreview, FavoritePreviewItemVO.class);
        return copy;
    }
}
