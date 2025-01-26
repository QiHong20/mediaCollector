package com.qihong.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Actor;
import com.qihong.model.vo.ActorHeadImgUpdateRequestVO;
import com.qihong.model.vo.ActorVO;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 *
 */
public interface IActorService extends IService<Actor> {


    Actor getByNameAndScraperType(String name, Integer scraperType);

    void checkDb(Actor actor);

    Actor getByName(String name);

    Actor getByTmdbId(Integer tmdbId);

    List<Actor> list(ActorVO actorVO);

    Page<Actor> selectPage(Page<Actor> page, ActorVO actorVO);
    List<Actor> selectList(ActorVO actorVO);

    void refreshInfo(Integer actorId);

    ResponseEntity<byte[]> getThumbResponse(Integer id, Integer width, Double quality);

    List<Actor> search(String keyword, Integer libraryId, Integer limit);

    void updateHeadImg(ActorHeadImgUpdateRequestVO actorHeadImgUpdateRequestVO);

}
