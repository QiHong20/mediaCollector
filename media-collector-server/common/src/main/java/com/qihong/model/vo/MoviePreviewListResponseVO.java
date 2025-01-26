package com.qihong.model.vo;

import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.MoviePreview;
import com.qihong.model.enums.MoviePreviewRoleEnum;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class MoviePreviewListResponseVO {

    private Integer id;

    private String fileName;

    private String uuid;

    private Integer sort;

    private String originFileName;

    private Long runtime;

    private String url;

    private String gifUrl;

    /**
     * 宽度
     */
    private Integer width;
    /**
     * 高度
     */
    private Integer height;


    private List<MoviePreviewItemVO> list;


    public static MoviePreviewListResponseVO from(MovieFile movieFile) {
        MoviePreviewListResponseVO moviePreviewListResponseVO = BeanUtils.copy(movieFile, MoviePreviewListResponseVO.class);
        if (movieFile.getVideoInfo() != null) {
            moviePreviewListResponseVO.setRuntime(movieFile.getVideoInfo().getDurationInSeconds());
            moviePreviewListResponseVO.setWidth(movieFile.getWidth());
            moviePreviewListResponseVO.setHeight(movieFile.getHeight());
        }
        return moviePreviewListResponseVO;
    }

    @Data
    public static class MoviePreviewItemVO {
        private Integer id;

        private Integer movieFileId;


        /**
         * 角色  part：部分预览 preview：整体预览（片中取十份）
         *
         * @see MoviePreviewRoleEnum#getType()
         */
        private Integer role;

        /**
         * 开始时间
         */
        private Double startTime;


        /**
         * 持续时间
         */
        private Double duration;
        /**
         * 宽度
         */
        private Integer width;
        /**
         * 高度
         */
        private Integer height;

        /**
         * 电影id
         */
        private Integer movieId;

        private Date createTime;

        private Integer isFavorite;

        public static MoviePreviewItemVO from(MoviePreview moviePreview) {
            MoviePreviewItemVO copy = BeanUtils.copy(moviePreview, MoviePreviewItemVO.class);
            return copy;
        }
    }


}
