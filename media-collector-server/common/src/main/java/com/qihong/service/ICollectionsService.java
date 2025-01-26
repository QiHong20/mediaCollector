package com.qihong.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Collections;
import com.qihong.model.enums.CollectionTypeEnum;
import com.qihong.model.vo.CollectionAddRequestVO;
import com.qihong.model.vo.CollectionRuleEditRequestVO;
import com.qihong.model.vo.CollectionUpdateRequestVO;
import com.qihong.model.vo.CollectionsVO;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 */
public interface ICollectionsService extends IService<Collections> {

    void checkDb(Collections collections);

    Collections getByNameAndLibraryId(String name, Integer id);

    void refreshEntityAmount(Integer id);

    Page<Collections> selectPage(Page<Collections> page, CollectionsVO collectionVO);

    List<Collections> selectList(CollectionsVO collectionVO);

    Collections getByUuid(String uuid);

    byte[] generateThumb(String uuid);

    List<Collections> selectByLibraryIdAndTypeAndInName(Integer libraryId, CollectionTypeEnum directory, List<String> filePathList);

    Collections newDirectoryCollection(Integer libraryId, String filePath);

    List<Collections> selectByLibraryId(Integer libraryId);

    ResponseEntity<byte[]> getPosterResponse(Integer id, Integer width, Double quality);

    void deleteOne(Integer id);

    void refreshThumb(Integer id);

    void ruleEdit(CollectionRuleEditRequestVO collectionRuleEditRequestVO);

    @Transactional
    Collections add(CollectionAddRequestVO collectionAddRequestVO);

    void ruleEntityRefresh(Integer id);

    void edit(CollectionUpdateRequestVO cartoonUpdateRequestVO);

    void autoRuleRunAll();

    List<Collections> search(String keyword, Integer libraryId, Integer limit);
}
