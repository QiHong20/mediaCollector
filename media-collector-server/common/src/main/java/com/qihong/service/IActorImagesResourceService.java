package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.ActorImagesResource;
import com.qihong.model.enums.MovieScraperTypeEnum;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 *
 */
public interface IActorImagesResourceService extends IService<ActorImagesResource> {

    List<ActorImagesResource> selectByActorIdWithoutData(Integer actorId);


    ActorImagesResource getLastByActorIdAndScraperType(Integer actorId, MovieScraperTypeEnum movieScraperTypeEnum);

    ResponseEntity<byte[]> getThumbResponse(Integer id, Integer width, Double quality);

    ActorImagesResource getByActorIdAndSelectedWithoutData(Integer actorId, Integer selected);

    void updateImagesByActorId(Integer actorId);

    ActorImagesResource getByIdWithoutData(Integer imageId);

}
