package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Author;
import com.qihong.model.entity.CartoonAuthor;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【cartoon_author】的数据库操作Service
 * @createDate 2022-08-07 11:28:35
 */
public interface ICartoonAuthorService extends IService<CartoonAuthor> {

    List<CartoonAuthor> selectAllByCartoonId(Integer cartoonId);

    @Transactional
    void clear(Integer cartoonId);

    @Transactional
    void removeByCartoonIdAndInAuthorIdList(Integer cartoonId, List<Integer> collect);

    void removeByCartoonIdsAndInAuthorIdList(List<Integer> cartoonIds, List<Integer> needDeleteList);


    @Transactional
    void bind(Integer cartoonId, List<Author> authorList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear);

    void bindWithAuthorId(Integer cartoonId, List<Integer> authorIdList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear);


    @Transactional
    List<CartoonAuthor> bindWithAuthorId(Integer cartoonId, List<Integer> authorIdList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave);

    void bind(Integer cartoonId, List<Author> authorList, CartoonScraperTypeEnum sourceTypeEnum);

    long countByCartoonIdAndAuthorId(Integer cartoonId, Integer authorId);

    List<CartoonAuthor> selectByInAuthorId(List<Integer> authorIdList);

    CartoonAuthor getPrimaryAuthorByCartoonId(Integer cartoonId);

}
