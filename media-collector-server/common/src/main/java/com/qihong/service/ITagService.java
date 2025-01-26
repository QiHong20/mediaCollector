package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Tag;
import com.qihong.model.vo.TagMergeRequestVO;
import com.qihong.model.vo.TagVO;

import java.util.List;

/**
 *
 */
public interface ITagService extends IService<Tag> {

    void checkDb(Tag tag);

    Tag getByTmdbId(Integer tmdbId);

    Tag getByTag(String tag);

    List<Tag> list(TagVO tagVO);

    void merge(TagMergeRequestVO tagMergeRequestVO);

    List<Tag> search(String keyword, Integer libraryId, Integer limit);
}
