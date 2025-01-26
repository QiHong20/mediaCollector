package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Author;
import com.qihong.model.vo.AuthorMergeRequestVO;
import com.qihong.model.vo.AuthorVO;
import com.qihong.model.vo.Result;
import com.qihong.service.IAuthorService;
import com.qihong.service.IMovieTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cartoon/author")
@Slf4j
public class CartoonAuthorController extends BaseController {

    @Autowired
    private IAuthorService authorService;

    @Autowired
    private IMovieTagService movieTagService;


    /**
     * 获取所有author
     */
    @PostMapping("list")
    public Result<List<Author>> list(@RequestBody AuthorVO authorVO) {

        return success(authorService.list(authorVO));
    }

    /**
     * 作者合并
     */
    @PostMapping("merge")
    @ModifyData
    public Result<Void> merge(@RequestBody @Validated AuthorMergeRequestVO authorMergeRequestVO) {
        authorService.merge(authorMergeRequestVO);
        return success();
    }

}
