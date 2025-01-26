package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.Actor;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.BaseTvEpisodeDetailVo;
import com.qihong.service.IActorService;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class TmdbTvEpisodeDetailVo extends BaseTvEpisodeDetailVo {


    @JsonProperty("air_date")
    private String airDate;
    private List<Crew> crew;
    @JsonProperty("episode_number")
    private Integer episodeNumber;
    @JsonProperty("guest_stars")
    private List<GuestStars> guestStars;
    private String name;
    private String overview;

    private Integer runtime;
    private Integer id;
    @JsonProperty("production_code")
    private String productionCode;
    @JsonProperty("season_number")
    private Integer seasonNumber;
    @JsonProperty("still_path")
    private String stillPath;
    @JsonProperty("vote_average")
    private Double voteAverage;
    @JsonProperty("vote_count")
    private Integer voteCount;

    @Override
    public String getMatchedId() {
        return id.toString();
    }

    @Override
    public String getPosterUrl() {
        return stillPath;
    }

    @Override
    public String getId() {
        return id.toString();
    }


    @Override
    public String getTitle() {
        return name;
    }

    @Override
    public String getReleaseDate() {
        return airDate;
    }

    @Override
    public List<Actor> getActorList() {
        IActorService actorService = SpringContextUtils.getBean(IActorService.class);
        return guestStars.stream().map(GuestStars::toActor).peek(actorService::checkDb).toList();
    }

    @Override
    public List<Actor> getProducerList() {
        IActorService actorService = SpringContextUtils.getBean(IActorService.class);
        return crew.stream().map(Crew::toActor).peek(actorService::checkDb).toList();
    }

    @Data
    public static class Crew {

        private Integer id;
        @JsonProperty("credit_id")
        private String creditId;
        private String name;
        private String department;
        private String job;
        @JsonProperty("profile_path")
        private String profilePath;

        public static Actor toActor(Crew crew) {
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

    @Data
    public static class GuestStars {
        private Integer id;
        private String name;
        @JsonProperty("credit_id")
        private String creditId;
        private String character;
        private Integer order;
        @JsonProperty("profile_path")
        private String profilePath;

        public static Actor toActor(GuestStars cast) {
            Actor actor = new Actor();
            actor.setName(cast.getName());
            actor.setScraperType(MovieScraperTypeEnum.TMDB.getType());
            actor.setRole(cast.getCharacter());
            actor.setThumbUrl(cast.getProfilePath());
            actor.setTmdbId(cast.getId());
            return actor;
        }
    }

}
