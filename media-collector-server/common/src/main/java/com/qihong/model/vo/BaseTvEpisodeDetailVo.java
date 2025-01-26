package com.qihong.model.vo;

import com.qihong.model.entity.Actor;

import java.util.List;

public abstract class BaseTvEpisodeDetailVo {
    public abstract String getTitle();

    public abstract String getMatchedId();

    public abstract String getReleaseDate();

    public abstract Integer getRuntime();

    public abstract String getId();

    public abstract String getOverview();

    public abstract String getPosterUrl();

    public abstract Integer getEpisodeNumber();

    public abstract List<Actor> getActorList();

    public abstract List<Actor> getProducerList();

}
