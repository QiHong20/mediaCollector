package com.qihong.model.vo;

import com.qihong.model.entity.Movie;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.List;

@Data
public class MovieRelationVO {
    private String subject;
    private List<MovieRelationItemVO> items;

    @Data
    public static class MovieRelationItemVO {
        private Integer movieId;
        private String title;
        private String year;
        private String premiered;

        public static MovieRelationItemVO from(Movie movie) {
            MovieRelationItemVO movieRelationItemVO = BeanUtils.copy(movie, MovieRelationItemVO.class);
            movieRelationItemVO.setMovieId(movie.getId());
            return movieRelationItemVO;
        }
    }
}
