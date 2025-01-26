package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class TmdbActorDetailVO {
    private Boolean adult;
    /**
     * 别名
     */
    @JsonProperty("also_known_as")
    private List<String> alsoKnownAs;

    private String biography;

    private String birthday;

    private String homepage;

    private String deathDay;

    private Integer gender;

    private Integer id;

    private String imdb_id;

    private String known_for_department;
    private String name;
    @JsonProperty("place_of_birth")
    private String placeOfBirth;
    private String popularity;
    private String profile_path;

}
