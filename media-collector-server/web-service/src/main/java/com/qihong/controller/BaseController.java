package com.qihong.controller;

import com.qihong.model.vo.Result;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.ILibraryService;
import com.qihong.service.MessageService;
import com.qihong.utils.SubjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class BaseController {

    @Autowired
    protected MessageService messageService;

    @Autowired
    protected ILibraryService libraryService;

    @Autowired
    protected AsyncHandleService asyncHandleService;


    protected Integer getUserId() {
        return SubjectUtils.getUserId();
    }


    protected boolean isShowNsfw() {
        return SubjectUtils.getUser().getShowNsfw();
    }

    protected List<Integer> getNotNsfwLibraryIds() {
        return libraryService.selectNotNsfwLibraryIds();
    }


    public <T> Result<T> success(T data) {
        return Result.success(data);
    }

    public <T> Result<T> success() {
        return Result.success();
    }
}
