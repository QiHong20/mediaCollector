package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.*;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Data
@Slf4j
public class ActorListResponseVO {

    private Integer actorId;
    private String name;
    @JsonProperty("title")
    public String title() {
        return name;
    }
    private String role;
    private String type;
    private String deathday;
    private String birthday;

    private String sex;
    private String plot;
    private String alias;

    /**
     * 爱好
     */
    private String hobby;
    /**
     * 身高
     */
    private Integer height;
    /**
     * 罩杯
     */
    private String cup;
    /**
     * 胸围
     */
    private Integer bust;
    /**
     * 腰围
     */
    private Integer waist;
    /**
     * 臀围
     */
    private Integer hips;


    /**
     * 原名
     */
    private String originalName;

    /**
     * 出生地
     */
    private String placeOfBirth;


    private Integer tmdbId;


    /**
     * 额外的参数
     */
    private Object extendProperty;
    private String extendPropertyType;
    /**
     * 照片版本
     */
    private Integer thumbVersion;

    private Double userRate;


    @JsonIgnore
    private Integer dmmId;

    @JsonProperty("id")
    public Integer getId() {
        return actorId;
    }


    @JsonProperty("detailUrl")
    public String detailUrl() {
        if (dmmId != null) {
            return "https://actress.dmm.co.jp/-/detail/=/actress_id=" + dmmId;
        }

        if (tmdbId != null) {
            return "https://www.themoviedb.org/person/" + tmdbId;
        }
        return null;
    }

//    private Integer dmmId;

    public static ActorListResponseVO from(MovieActor movieActor) {
        ActorListResponseVO copy = BeanUtils.copy(movieActor, ActorListResponseVO.class);
        return copy;
    }

    public static ActorListResponseVO from(MovieProducer movieProducer) {
        ActorListResponseVO copy = BeanUtils.copy(movieProducer, ActorListResponseVO.class);
        copy.setActorId(movieProducer.getProducerId());
        return copy;
    }

    private static Integer getRoleOrder(String role) {
        if (StringUtils.contains(role, "导演")) {
            return 0;
        }

        if (StringUtils.contains(role, "编剧")) {
            return 1;
        }
        if (StringUtils.contains(role, "原作")) {
            return 2;
        }
        if (StringUtils.contains(role, "剪辑")) {
            return 3;
        }
        return 9;

    }
    public static void sort(List<ActorListResponseVO> collect) {
        for (ActorListResponseVO actorListResponseVO : collect) {
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "director")) {
                actorListResponseVO.setRole("导演");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Comic Book")) {
                actorListResponseVO.setRole("漫画原作");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Writer")) {
                actorListResponseVO.setRole("编剧");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Producer")) {
                actorListResponseVO.setRole("制片人");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Co-Producer")) {
                actorListResponseVO.setRole("联合制片人");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Original Music Composer")) {
                actorListResponseVO.setRole("原创音乐作曲家");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Screenplay")) {
                actorListResponseVO.setRole("剧本");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Director of Photography")) {
                actorListResponseVO.setRole("摄影指导");
            }

            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Production Design")) {
                actorListResponseVO.setRole("制作设计");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Art Direction")) {
                actorListResponseVO.setRole("美术指导");
            }

            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Executive Producer")) {
                actorListResponseVO.setRole("执行制片人");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Costume Design")) {
                actorListResponseVO.setRole("服装设计");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "一助导演")) {
                actorListResponseVO.setRole("一助导演");
            }

            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Editor")) {
                actorListResponseVO.setRole("剪辑");
            }
            if (StringUtils.equalsIgnoreCase(actorListResponseVO.getRole(), "Original Series Creator")) {
                actorListResponseVO.setRole("小说原作");
            }
        }
        List<ActorListResponseVO> needDeleteProducer = new ArrayList<>();
        //去重
        for (ActorListResponseVO actorItem : collect) {
            if (needDeleteProducer.contains(actorItem)) {
                continue;
            }
            for (ActorListResponseVO actorListResponseVO : collect) {
                if (actorItem == actorListResponseVO) {
                    continue;
                }
                if (needDeleteProducer.contains(actorListResponseVO)) {
                    continue;
                }
                if (Objects.equals(actorListResponseVO.getActorId(), actorItem.getActorId())) {
                    actorItem.setRole(actorItem.getRole() + " / " + actorListResponseVO.getRole());
                    String[] split = StringUtils.splitByWholeSeparator(actorItem.getRole(), " / ");
                    actorItem.setRole(Arrays.stream(split).sorted(Comparator.comparingInt(ActorListResponseVO::getRoleOrder)).collect(Collectors.joining(" / ")));
                    needDeleteProducer.add(actorListResponseVO);
                }
            }
        }
        collect.removeAll(needDeleteProducer);
        collect.sort(Comparator.comparingInt(v -> getRoleOrder(v.getRole())));

    }

    public static ActorListResponseVO from(TvActor tvActor) {
        ActorListResponseVO copy = BeanUtils.copy(tvActor, ActorListResponseVO.class);
        return copy;
    }

    public static ActorListResponseVO from(TvProducer tvProducer) {
        ActorListResponseVO copy = BeanUtils.copy(tvProducer, ActorListResponseVO.class);
        copy.setActorId(tvProducer.getProducerId());
        return copy;
    }


    public static ActorListResponseVO from(Actor actor) {
        ActorListResponseVO copy = BeanUtils.copy(actor, ActorListResponseVO.class);
        copy.setActorId(actor.getId());
        return copy;

    }
}
