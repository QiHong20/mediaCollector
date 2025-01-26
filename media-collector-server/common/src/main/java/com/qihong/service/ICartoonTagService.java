package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.CartoonTag;
import com.qihong.model.entity.Tag;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【cartoon_tag】的数据库操作Service
 * @createDate 2022-08-07 11:28:35
 */
public interface ICartoonTagService extends IService<CartoonTag> {

    List<CartoonTag> selectAllByCartoonId(Integer cartoonId);

    @Transactional
    void clear(Integer cartoonId);

    @Transactional
    void removeByCartoonIdAndInTagIdList(Integer cartoonId, List<Integer> needDeleteList);

    void removeByCartoonIdsAndInTagIdList(List<Integer> cartoonIds, List<Integer> needDeleteList);


    @Transactional
    void bind(Integer cartoonId, List<Tag> tagList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear);

    @Transactional
    void bindWithTagId(Integer cartoonId, List<Integer> tagList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear);

    @Transactional
    List<CartoonTag> bindWithTagId(Integer cartoonId, List<Integer> tagList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave);

    void bind(Integer cartoonId, List<Tag> tagList, CartoonScraperTypeEnum sourceTypeEnum);

    long countByCartoonIdAndTagId(Integer cartoonId, Integer tagId);

    List<CartoonTag> selectByInTagId(List<Integer> tagList);

}
