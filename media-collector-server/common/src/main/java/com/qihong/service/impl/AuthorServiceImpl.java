package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Author;
import com.qihong.model.entity.CartoonAuthor;
import com.qihong.model.mapper.AuthorMapper;
import com.qihong.model.vo.AuthorMergeRequestVO;
import com.qihong.model.vo.AuthorVO;
import com.qihong.service.IAuthorService;
import com.qihong.service.ICartoonAuthorService;
import com.qihong.service.ICartoonService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lovec
 * @description 针对表【author】的数据库操作Service实现
 * @createDate 2022-08-07 11:28:35
 */
@Service
public class AuthorServiceImpl extends ServiceImpl<AuthorMapper, Author>
        implements IAuthorService {
    @Autowired
    private IAuthorService authorService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private ICartoonAuthorService cartoonAuthorService;

    @Override
    public void checkDb(Author author) {
        if (author == null) {
            return;
        }
        if (author.getId() != null) {
            return;
        }

        Author authorDb = authorService.getByAuthor(author.getName());
        if (authorDb == null) {
            authorService.save(author);
        } else {
            author.setId(authorDb.getId());
            if (!Objects.equals(authorDb.getParentId(), 0)) {
                Author parent = getTopAuthor(authorDb.getParentId());
                if (parent != null) {
                    author.setId(parent.getId());
                }
            }

        }
    }


    private Author getTopAuthor(Integer id) {
        Author tag = authorService.getById(id);
        if (tag == null) {
            return null;
        }

        if (!Objects.equals(tag.getParentId(), 0)) {
            return getTopAuthor(id);
        }
        return tag;
    }

    @Override
    public Author getByAuthor(String author) {
        return authorService.getOne(new QueryWrapper<Author>().eq("name", author));
    }

    @Override
    public List<Author> list(AuthorVO authorVO) {
        QueryWrapper<Author> queryWrapper = new QueryWrapper<>();

        if (authorVO.getLibraryId() != null) {
            queryWrapper.inSql("id", "select distinct cartoon_author.author_id  from cartoon left join cartoon_author on `cartoon`.id=`cartoon_author`.cartoon_id where `cartoon`.library_id=" + authorVO.getLibraryId());
        }

        queryWrapper.like(StringUtils.isNotEmpty(authorVO.getName()), "name", authorVO.getName());
        queryWrapper.eq(StringUtils.isNotEmpty(authorVO.getExactName()), "name", authorVO.getExactName());

        if (authorVO.getLimit() != null) {
            queryWrapper.last("limit " + authorVO.getLimit());
        }


        return authorService.list(queryWrapper);
    }

    @Override
    public List<Author> search(String keyword, Integer libraryId, Integer limit) {
        QueryWrapper<Author> genreQueryWrapper = new QueryWrapper<>();
        genreQueryWrapper.isNotNull("cartoon_author.id");
        genreQueryWrapper.like("author.name", keyword);
        if (libraryId != null) {
            genreQueryWrapper.eq("cartoon.library_id", libraryId);
        }
        genreQueryWrapper.groupBy("author.id");

        genreQueryWrapper.last("limit " + limit);

        return this.getBaseMapper().search(genreQueryWrapper);
    }

    @Override
    @Transactional
    public void merge(AuthorMergeRequestVO authorMergeRequestVO) {
        Author masterAuthor = Author.from(authorMergeRequestVO.getMasterAuthor());
        authorService.checkDb(masterAuthor);

        List<String> authorList = authorMergeRequestVO.getAuthorList();

        authorList.remove(authorMergeRequestVO.getMasterAuthor());
        List<Author> subAuthorList = authorService.list(new QueryWrapper<Author>().in("name", authorList));
        if (CollectionUtils.isEmpty(subAuthorList)) {
            return;
        }

        for (Author author : subAuthorList) {
            author.setParentId(masterAuthor.getId());
            authorService.updateById(author);
        }
        handleCartoonAuthor(subAuthorList, masterAuthor);
    }


    private void handleCartoonAuthor(List<Author> subAuthorList, Author masterAuthor) {
        List<CartoonAuthor> cartoonAuthorList = cartoonAuthorService.selectByInAuthorId(subAuthorList.stream().map(Author::getId).collect(Collectors.toList()));

        List<Integer> cartoonIdList = cartoonAuthorList.stream().map(CartoonAuthor::getCartoonId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(cartoonIdList)) {
            return;
        }
        cartoonIdList.forEach(cartoonService::markNeedAnalysisSimilarity);

        LambdaUpdateWrapper<CartoonAuthor> updateAuthorWrapper = new LambdaUpdateWrapper<>();
        updateAuthorWrapper.in(CartoonAuthor::getAuthorId, subAuthorList.stream().map(Author::getId).collect(Collectors.toList()));
        updateAuthorWrapper.set(CartoonAuthor::getAuthorId, masterAuthor.getId());
        cartoonAuthorService.update(updateAuthorWrapper);
    }
}




