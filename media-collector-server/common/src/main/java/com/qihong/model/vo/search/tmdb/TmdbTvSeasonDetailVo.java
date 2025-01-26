package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.Actor;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.BaseTvEpisodeDetailVo;
import com.qihong.model.vo.BaseTvSeasonDetailVo;
import com.qihong.service.IActorService;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class TmdbTvSeasonDetailVo extends BaseTvSeasonDetailVo {

    @JsonProperty("_id")
    private String _id;
    @JsonProperty("air_date")
    private String airDate;
    private List<Episodes> episodes;
    private String name;
    private String overview;
    private Integer id;
    @JsonProperty("poster_path")
    private String posterPath;
    @JsonProperty("season_number")
    private Integer seasonNumber;

    private TmdbTvSeasonCreditVo credits;

    @Override
    public List<Actor> getActorList() {

        IActorService actorService = SpringContextUtils.getBean(IActorService.class);
        return credits.getCast().stream().map(TmdbTvSeasonCreditVo.Cast::toActor).peek(actorService::checkDb).toList();
    }

    @Override
    public List<Actor> getProducerList() {
        IActorService actorService = SpringContextUtils.getBean(IActorService.class);
        return credits.getCrew().stream().map(TmdbTvSeasonCreditVo.Crew::toActor).peek(actorService::checkDb).toList();
    }

    @Override
    public String getMatchedId() {
        return id.toString();
    }

    @Override
    public String getPosterUrl() {
        return posterPath;
    }

    @Override
    public String getTitle() {
        return name;
    }

    @Override
    public String getReleaseDate() {
        return getAirDate();
    }


    @Data
    public static class Episodes extends BaseTvEpisodeDetailVo {

        @JsonProperty("air_date")
        private String airDate;
        @JsonProperty("episode_number")
        private Integer episodeNumber;
        private List<Crew> crew;
        @JsonProperty("guest_stars")
        private List<GuestStars> guestStars;
        private Integer id;
        private String name;
        private String overview;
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

        private Integer runtime;

        @JsonProperty("show_id")
        private Integer showId;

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


    }

    @Data
    public static class GuestStars {

        @JsonProperty("credit_id")
        private String creditId;
        private Integer order;
        private String character;
        private Boolean adult;
        private Integer gender;
        private Integer id;
        @JsonProperty("episode_count")
        private Integer episodeCount;
        @JsonProperty("known_for_department")
        private String knownForDepartment;
        private String name;
        @JsonProperty("original_name")
        private String originalName;

        @JsonProperty("person_id")
        private String personId;
        private Double popularity;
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


    @Data
    public static class Crew {

        private String department;
        private String job;
        @JsonProperty("credit_id")
        private String creditId;
        private Boolean adult;
        private Integer gender;
        private Integer id;
        @JsonProperty("known_for_department")
        private String knownForDepartment;
        private String name;
        @JsonProperty("original_name")
        private String originalName;
        private Double popularity;
        @JsonProperty("profile_path")
        private String profilePath;
        @JsonProperty("person_id")
        private String personId;

        public static Actor toActor(Crew crew) {
            Actor movieProducer = new Actor();
            movieProducer.setName(crew.getName());
            movieProducer.setRole(crew.getJob());
            movieProducer.setTmdbId(crew.getId());
            movieProducer.setScraperType(MovieScraperTypeEnum.TMDB.getType());
            movieProducer.setName(crew.getName());
            movieProducer.setThumbUrl(crew.getProfilePath());
            return movieProducer;
        }

    }

}
