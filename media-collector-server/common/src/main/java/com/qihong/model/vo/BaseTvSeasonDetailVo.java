package com.qihong.model.vo;

import com.qihong.model.entity.Actor;

import java.util.List;

public abstract class BaseTvSeasonDetailVo {


    public abstract String getReleaseDate();

    public abstract Integer getSeasonNumber();

    public abstract String getOverview();

    public abstract String getMatchedId();

    public abstract List<? extends BaseTvEpisodeDetailVo> getEpisodes();

    public abstract String getPosterUrl();

    public abstract String getTitle();

    public abstract List<Actor> getActorList();

    public abstract List<Actor> getProducerList();
}
