package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TmdbTvExternalIdsVO {
    @JsonProperty("imdb_id")
    private String imdbId;

    @JsonProperty("freebase_mid")
    private String freebaseMid;

    @JsonProperty("freebase_id")
    private String freebaseId;

    @JsonProperty("tvdb_id")
    private Integer tvdbId;

    @JsonProperty("tvrage_id")
    private Integer tvrageId;

    @JsonProperty("facebook_id")
    private String facebookId;

    @JsonProperty("instagram_id")
    private String instagramId;

    @JsonProperty("twitter_id")
    private String twitterId;

    @JsonProperty("id")
    private Integer id;


}
