package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.CartoonTag;
import com.qihong.model.entity.Tag;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.mapper.CartoonTagMapper;
import com.qihong.service.ICartoonService;
import com.qihong.service.ICartoonTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lovec
 * @description 针对表【cartoon_tag】的数据库操作Service实现
 * @createDate 2022-08-07 11:28:35
 */
@Service
public class CartoonTagServiceImpl extends ServiceImpl<CartoonTagMapper, CartoonTag>
        implements ICartoonTagService {

    @Autowired
    private ICartoonTagService cartoonTagService;

    @Autowired
    private ICartoonService cartoonService;

    @Override
    public List<CartoonTag> selectAllByCartoonId(Integer cartoonId) {
        QueryWrapper<CartoonTag> wrapper = new QueryWrapper<>();
        wrapper.eq("`cartoon_tag`.cartoon_id", cartoonId);
        return this.getBaseMapper().selectAllList(wrapper);

    }

    @Override
    public boolean saveBatch(Collection<CartoonTag> entityList) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    @Transactional
    public void clear(Integer cartoonId) {
        //不会清除用户自定义
        cartoonTagService.remove(new QueryWrapper<CartoonTag>()
                .eq("cartoon_id", cartoonId)
                .ne("type", BindTypeEnum.CUSTOMER.getType()));
    }

    @Override
    @Transactional
    public void removeByCartoonIdAndInTagIdList(Integer cartoonId, List<Integer> needDeleteList) {
        if (CollectionUtils.isEmpty(needDeleteList)) {
            return;
        }
        cartoonTagService.remove(new QueryWrapper<CartoonTag>().eq("cartoon_id", cartoonId).in("tag_id", needDeleteList));
    }

    @Override
    public void removeByCartoonIdsAndInTagIdList(List<Integer> cartoonIds, List<Integer> needDeleteList) {
        if (CollectionUtils.isEmpty(needDeleteList)) {
            return;
        }
        cartoonTagService.remove(new QueryWrapper<CartoonTag>().in("cartoon_id", cartoonIds).in("tag_id", needDeleteList));
    }

    @Override
    @Transactional
    public void bind(Integer cartoonId, List<Tag> tagList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        cartoonTagService.bindWithTagId(cartoonId, tagList.stream().map(Tag::getId).collect(Collectors.toList()), sourceTypeEnum, needClear);
    }

    @Override
    @Transactional
    public void bindWithTagId(Integer cartoonId, List<Integer> tagList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        bindWithTagId(cartoonId, tagList, sourceTypeEnum, needClear, true);
    }

    @Override
    @Transactional
    public List<CartoonTag> bindWithTagId(Integer cartoonId, List<Integer> tagList, CartoonScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave) {
        boolean needReAnalyse = false;
        if (needClear) {
            cartoonTagService.clear(cartoonId);
            needReAnalyse = true;
        }
        List<CartoonTag> saveList = new ArrayList<>();
        for (Integer tagId : tagList) {

            if (cartoonTagService.countByCartoonIdAndTagId(cartoonId, tagId) > 0) {
                continue;
            }
            needReAnalyse = true;

            CartoonTag cartoonTag = new CartoonTag();
            cartoonTag.setCartoonId(cartoonId);
            cartoonTag.setTagId(tagId);

            if (sourceTypeEnum != null) {
                cartoonTag.setType(BindTypeEnum.SYSTEM.getType());
                cartoonTag.setSourceType(sourceTypeEnum.getType());
            } else {
                cartoonTag.setType(BindTypeEnum.CUSTOMER.getType());
            }
            saveList.add(cartoonTag);
            if (needSave) {
                cartoonTagService.save(cartoonTag);
            }
        }

        if (needReAnalyse) {
            cartoonService.markNeedAnalysisSimilarity(cartoonId);
        }
        return saveList;
    }

    @Override
    public void bind(Integer cartoonId, List<Tag> tagList, CartoonScraperTypeEnum sourceTypeEnum) {
        cartoonTagService.bind(cartoonId, tagList, sourceTypeEnum, false);
    }

    @Override
    public long countByCartoonIdAndTagId(Integer cartoonId, Integer tagId) {
        return cartoonTagService.count(new QueryWrapper<CartoonTag>().eq("cartoon_id", cartoonId).eq("tag_id", tagId));
    }

    @Override
    public List<CartoonTag> selectByInTagId(List<Integer> tagList) {
        return cartoonTagService.list(new QueryWrapper<CartoonTag>().in("tag_id", tagList));

    }
}




