package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Tag;
import com.qihong.model.vo.Result;
import com.qihong.model.vo.TagMergeRequestVO;
import com.qihong.model.vo.TagVO;
import com.qihong.service.IMovieTagService;
import com.qihong.service.ITagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cartoon/tag")
@Slf4j
public class CartoonTagController extends BaseController {

    @Autowired
    private ITagService tagService;

    @Autowired
    private IMovieTagService movieTagService;


    /**
     * 获取所有tag
     */
    @PostMapping("list")
    public Result<List<Tag>> list(@RequestBody TagVO tagVO) {

        return success(tagService.list(tagVO));
    }


    /**
     * tag合并
     */
    @PostMapping("merge")
    @ModifyData
    public Result<Void> merge(@RequestBody @Validated TagMergeRequestVO tagMergeRequestVO) {
        tagService.merge(tagMergeRequestVO);
        return success();
    }

}
