package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Author;
import com.qihong.model.vo.AuthorMergeRequestVO;
import com.qihong.model.vo.AuthorVO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author lovec
 * @description 针对表【author】的数据库操作Service
 * @createDate 2022-08-07 11:28:35
 */
public interface IAuthorService extends IService<Author> {

    void checkDb(Author author);

    Author getByAuthor(String author);

    List<Author> list(AuthorVO authorVO);

    @Transactional
    void merge(AuthorMergeRequestVO authorMergeRequestVO);

    List<Author> search(String keyword, Integer libraryId, Integer limit);
}
