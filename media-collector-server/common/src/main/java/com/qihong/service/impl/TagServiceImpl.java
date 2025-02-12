package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.CartoonTag;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieTag;
import com.qihong.model.entity.Tag;
import com.qihong.model.mapper.TagMapper;
import com.qihong.model.vo.TagMergeRequestVO;
import com.qihong.model.vo.TagVO;
import com.qihong.service.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 *
 */
@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag>
        implements ITagService {

    @Autowired
    private ITagService tagService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IMovieTagService movieTagService;

    @Autowired
    private ICartoonTagService cartoonTagService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private ICartoonService cartoonService;

    @Override
    public void checkDb(Tag tag) {
        if (tag == null) {
            return;
        }
        if (tag.getId() != null) {
            return;
        }


        Tag tagDb = tagService.getByTag(tag.getTag());
        if (tagDb == null) {
            tagService.save(tag);
        } else {
            tag.setId(tagDb.getId());
            if (!Objects.equals(tagDb.getParentId(), 0)) {

                Tag parent = getTopTag(tagDb.getParentId());
                if (parent != null) {
                    tag.setId(parent.getId());
                }
            }
        }
    }

    private Tag getTopTag(Integer id) {
        Tag tag = tagService.getById(id);
        if (tag == null) {
            return null;
        }

        if (!Objects.equals(tag.getParentId(), 0)) {
            return getTopTag(id);
        }
        return tag;
    }

    @Override
    public Tag getByTmdbId(Integer tmdbId) {
        return tagService.getOne(new QueryWrapper<Tag>().eq("tmdb_id", tmdbId));
    }

    @Override
    public Tag getByTag(String tag) {
        return tagService.getOne(new QueryWrapper<Tag>().eq("tag", tag));
    }

    @Override
    public List<Tag> list(TagVO tagVO) {
        QueryWrapper<Tag> queryWrapper = new QueryWrapper<>();

        if (tagVO.getLibraryId() != null) {
            Library library = libraryService.getById(tagVO.getLibraryId());
            switch (library.getTypeEnum()) {
                case MOVIE ->
                        queryWrapper.inSql("id", "select distinct movie_tag.tag_id  from movie left join movie_tag on `movie`.id=`movie_tag`.MOVIE_ID where `movie`.library_id=" + tagVO.getLibraryId());
                case TV ->
                        queryWrapper.inSql("id", "select distinct tv_tag.tag_id  from tv left join tv_tag on `tv`.id=`tv_tag`.tv_id where `tv`.library_id=" + tagVO.getLibraryId());
                case CARTOON ->
                        queryWrapper.inSql("id", "select distinct cartoon_tag.tag_id  from cartoon left join cartoon_tag on `cartoon`.id=`cartoon_tag`.cartoon_id where `cartoon`.library_id=" + tagVO.getLibraryId());
            }
        } else if (CollectionUtils.isNotEmpty(tagVO.getLibraryIdList())) {
            String libraryIdList = tagVO.getLibraryIdList().stream().map(Object::toString).collect(Collectors.joining(","));
            queryWrapper.and(v -> v
                    .or(vv -> vv.inSql("id", "select distinct movie_tag.tag_id  from movie left join movie_tag on `movie`.id=`movie_tag`.MOVIE_ID where `movie`.library_id in (%s)".formatted( libraryIdList) ))
                    .or(vv -> vv.inSql("id", "select distinct tv_tag.tag_id  from tv left join tv_tag on `tv`.id=`tv_tag`.tv_id where `tv`.library_id in (%s)".formatted( libraryIdList) ))
                    .or(vv -> vv.inSql("id", "select distinct cartoon_tag.tag_id  from cartoon left join cartoon_tag on `cartoon`.id=`cartoon_tag`.cartoon_id where `cartoon`.library_id in (%s)".formatted( libraryIdList) ))
            );
        }
        queryWrapper.like(StringUtils.isNotEmpty(tagVO.getTag()), "tag", tagVO.getTag());
        queryWrapper.eq(StringUtils.isNotEmpty(tagVO.getExactTag()), "tag", tagVO.getExactTag());

        if (tagVO.getLimit() != null) {
            queryWrapper.last("limit " + tagVO.getLimit());
        }
        queryWrapper.eq("parent_id", 0);
        return tagService.list(queryWrapper);
    }

    @Override
    public List<Tag> search(String keyword, Integer libraryId, Integer limit) {

        QueryWrapper<Tag> genreQueryWrapper = new QueryWrapper<>();
        genreQueryWrapper.and(v -> v.or(vv -> vv.isNotNull("movie_tag.id")).or(vv -> vv.isNotNull("tv_tag.id")));
        if (libraryId != null) {
            genreQueryWrapper.and(v -> v.or(vv -> vv.eq("movie.library_id", libraryId)).or(vv -> vv.eq("tv.library_id", libraryId)));
        }
        genreQueryWrapper.like("tag.tag", keyword);
        genreQueryWrapper.groupBy("tag.id");

        genreQueryWrapper.last("limit " + limit);

        return this.getBaseMapper().search(genreQueryWrapper);
    }

    @Override
    @Transactional
    public void merge(TagMergeRequestVO tagMergeRequestVO) {
        Tag masterTag = Tag.from(tagMergeRequestVO.getMasterTag());
        tagService.checkDb(masterTag);


        List<String> tagList = tagMergeRequestVO.getTagList();

        tagList.remove(tagMergeRequestVO.getMasterTag());
        List<Tag> subTagList = tagService.list(new QueryWrapper<Tag>().in("tag", tagList));
        if (CollectionUtils.isEmpty(subTagList)) {
            return;
        }

        for (Tag tag : subTagList) {
            tag.setParentId(masterTag.getId());
            tagService.updateById(tag);
        }
        handleMovieTag(subTagList, masterTag);
        handleCartoonTag(subTagList, masterTag);
    }

    private void handleMovieTag(List<Tag> subTagList, Tag masterTag) {
        List<MovieTag> movieTagList = movieTagService.selectByInTagId(subTagList.stream().map(Tag::getId).collect(Collectors.toList()));

        List<Integer> movieIdList = movieTagList.stream().map(MovieTag::getMovieId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(movieIdList)) {
            return;
        }
        movieIdList.forEach(movieService::markNeedAnalysisSimilarity);

        LambdaUpdateWrapper<MovieTag> updateTagWrapper = new LambdaUpdateWrapper<>();
        updateTagWrapper.in(MovieTag::getTagId, subTagList.stream().map(Tag::getId).collect(Collectors.toList()));
        updateTagWrapper.set(MovieTag::getTagId, masterTag.getId());
        movieTagService.update(updateTagWrapper);
    }


    private void handleCartoonTag(List<Tag> subTagList, Tag masterTag) {
        List<CartoonTag> cartoonTagList = cartoonTagService.selectByInTagId(subTagList.stream().map(Tag::getId).collect(Collectors.toList()));

        List<Integer> cartoonIdList = cartoonTagList.stream().map(CartoonTag::getCartoonId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(cartoonIdList)) {
            return;
        }
        cartoonIdList.forEach(cartoonService::markNeedAnalysisSimilarity);

        LambdaUpdateWrapper<CartoonTag> updateTagWrapper = new LambdaUpdateWrapper<>();
        updateTagWrapper.in(CartoonTag::getTagId, subTagList.stream().map(Tag::getId).collect(Collectors.toList()));
        updateTagWrapper.set(CartoonTag::getTagId, masterTag.getId());
        cartoonTagService.update(updateTagWrapper);
    }
}




