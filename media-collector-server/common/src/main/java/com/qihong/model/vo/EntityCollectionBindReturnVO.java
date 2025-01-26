package com.qihong.model.vo;

import com.qihong.model.entity.EntityCollection;
import lombok.Data;

import java.util.List;

@Data
public class EntityCollectionBindReturnVO {
    private List<EntityCollection> saveList;
    private List<Integer> collectionId;
}
