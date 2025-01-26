package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Author;
import com.qihong.model.entity.CartoonAuthor;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.mapper.CartoonAuthorMapper;
import com.qihong.service.ICartoonAuthorService;
import com.qihong.service.ICartoonService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lovec
 * @description 针对表【cartoon_author】的数据库操作Service实现
 * @createDate 2022-08-07 11:28:35
 */
@Service
public class CartoonAuthorServiceImpl extends ServiceImpl<CartoonAuthorMapper, CartoonAuthor>
        implements ICartoonAuthorService {
    @Autowired
    private ICartoonAuthorService cartoonAuthorService;

    @Autowired
    private ICartoonService cartoonService;

    @Override
    public List<CartoonAuthor> selectAllByCartoonId(Integer cartoonId) {
        QueryWrapper<CartoonAuthor> wrapper = new QueryWrapper<>();
        wrapper.eq("`cartoon_author`.cartoon_id", cartoonId);
        return this.getBaseMapper().selectAllList(wrapper);

    }

    @Override
    public boolean saveBatch(Collection<CartoonAuthor> entityList) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    @Transactional
    public void clear(Integer cartoonId) {
        cartoonAuthorService.remove(new QueryWrapper<CartoonAuthor>().eq("cartoon_id", cartoonId).ne("type", BindTypeEnum.CUSTOMER.getType()));
    }

    @Override
    @Transactional
    public void removeByCartoonIdAndInAuthorIdList(Integer cartoonId, List<Integer> needDeleteList) {
        if (CollectionUtils.isEmpty(needDeleteList)) {
            return;
        }
        cartoonAuthorService.remove(new QueryWrapper<CartoonAuthor>().eq("cartoon_id", cartoonId).in("author_id", needDeleteList));
    }

    @Override
    public void removeByCartoonIdsAndInAuthorIdList(List<Integer> cartoonIds, List<Integer> needDeleteList) {
        if (CollectionUtils.isEmpty(needDeleteList)) {
            return;
        }
        cartoonAuthorService.remove(new QueryWrapper<CartoonAuthor>().in("cartoon_id", cartoonIds).in("author_id", needDeleteList));
    }

    @Override
    @Transactional
    public void bind(Integer cartoonId, List<Author> authorList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        cartoonAuthorService.bindWithAuthorId(cartoonId, authorList.stream().map(Author::getId).collect(Collectors.toList()), sourceTypeEnum, needClear);
    }
    @Override
    @Transactional
    public void bindWithAuthorId(Integer cartoonId, List<Integer> authorIdList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        bindWithAuthorId(cartoonId, authorIdList, sourceTypeEnum, needClear, true);
    }

    @Override
    @Transactional
    public List<CartoonAuthor> bindWithAuthorId(Integer cartoonId, List<Integer> authorIdList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave) {
        boolean needReAnalyse = false;
        if (needClear) {
            cartoonAuthorService.clear(cartoonId);
            needReAnalyse = true;
        }
        List<CartoonAuthor> saveList = new ArrayList<>();
        for (Integer authorId : authorIdList) {

            if (cartoonAuthorService.countByCartoonIdAndAuthorId(cartoonId, authorId) > 0) {
                continue;
            }
            needReAnalyse = true;
            CartoonAuthor cartoonAuthor = new CartoonAuthor();
            cartoonAuthor.setCartoonId(cartoonId);
            cartoonAuthor.setAuthorId(authorId);

            if (sourceTypeEnum != null) {
                cartoonAuthor.setType(BindTypeEnum.SYSTEM.getType());
                cartoonAuthor.setSourceType(sourceTypeEnum.getType());
            } else {
                cartoonAuthor.setType(BindTypeEnum.CUSTOMER.getType());
            }
            saveList.add(cartoonAuthor);
            if (needSave) {
                cartoonAuthorService.save(cartoonAuthor);
            }
        }

        if (needReAnalyse) {
            cartoonService.markNeedAnalysisSimilarity(cartoonId);
        }
        return saveList;
    }

    @Override
    public void bind(Integer cartoonId, List<Author> authorList, CartoonScraperTypeEnum sourceTypeEnum) {
        cartoonAuthorService.bind(cartoonId, authorList, sourceTypeEnum, false);
    }

    @Override
    public long countByCartoonIdAndAuthorId(Integer cartoonId, Integer authorId) {
        return cartoonAuthorService.count(new QueryWrapper<CartoonAuthor>().eq("cartoon_id", cartoonId).eq("author_id", authorId));
    }

    @Override
    public List<CartoonAuthor> selectByInAuthorId(List<Integer> authorIdList) {
        return cartoonAuthorService.list(new QueryWrapper<CartoonAuthor>().in("author_id", authorIdList));

    }

    @Override
    public CartoonAuthor getPrimaryAuthorByCartoonId(Integer cartoonId) {
        QueryWrapper<CartoonAuthor> wrapper = new QueryWrapper<>();
        wrapper.eq("`cartoon_author`.cartoon_id", cartoonId);
        wrapper.last("limit 1 ");
        List<CartoonAuthor> cartoonAuthors = this.getBaseMapper().selectAllList(wrapper);

        if (CollectionUtils.isEmpty(cartoonAuthors)) {
            return null;
        } else {
            return cartoonAuthors.get(0);
        }
    }
}




