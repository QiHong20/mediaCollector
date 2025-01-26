package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.Actor;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.search.base.BaseMovieCreditList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class TmdbMovieCreditVo extends BaseMovieCreditList {


    private Integer id;
    /**
     * 演员
     */
    private List<Cast> cast = new ArrayList<>();
    /**
     * 工作人员
     */
    private List<Crew> crew = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @EqualsAndHashCode
    public static class Cast {
        @JsonProperty("cast_id")
        private Integer castId;

        private String character;

        @JsonProperty("credit_id")
        private String creditId;

        private Integer gender;

        private Integer id;

        private String name;

        @JsonProperty("original_name")
        private String originalName;

        private Integer order;

        private Double popularity;


        private Boolean adult;

        @JsonProperty("known_for_department")
        private String knownForDepartment;

        @JsonProperty("profile_path")
        private String profilePath;

        public static Actor toActor(Cast cast) {
            Actor actor = new Actor();
            actor.setName(cast.getName());
            actor.setScraperType(MovieScraperTypeEnum.TMDB.getType());
            actor.setRole(cast.getCharacter());
            actor.setThumbUrl(cast.getProfilePath());
            actor.setTmdbId(cast.getId());
            return actor;
        }

    }

    @Data
    @NoArgsConstructor
    @EqualsAndHashCode
    public static class Crew {
        @JsonProperty("credit_id")
        private String creditId;
        private String department;
        private Integer gender;
        private Integer id;
        private String job;
        private String name;
        @JsonProperty("profile_path")
        private String profilePath;
        @JsonProperty("cast_id")
        private Integer castId;
        private String character;
        @JsonProperty("original_name")
        private String originalName;
        private Integer order;
        private Double popularity;
        private Boolean adult;
        @JsonProperty("known_for_department")
        private String knownForDepartment;


        public static Actor toProducer(Crew crew) {
            Actor actor = new Actor();
            actor.setName(crew.getName());
            actor.setRole(crew.getJob());
            actor.setTmdbId(crew.getId());
            actor.setScraperType(MovieScraperTypeEnum.TMDB.getType());
            actor.setName(crew.getName());
            actor.setThumbUrl(crew.getProfilePath());
            return actor;
        }
    }


}
