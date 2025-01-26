package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Library;
import com.qihong.model.vo.BatchRenameRequestVO;
import com.qihong.model.vo.Result;
import com.qihong.service.ICartoonService;
import com.qihong.service.ILibraryService;
import com.qihong.service.IMovieService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/batch")
@Slf4j
public class BatchController extends BaseController {

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private ICartoonService cartoonService;


    /**
     * 批量修改名称
     */
    @PostMapping("rename")
    @ModifyData
    public Result<Void> rename(@RequestBody @Validated BatchRenameRequestVO batchRenameRequestVO) throws IOException {
        switch (batchRenameRequestVO.getTypeEnum()) {
            case CARTOON_PAGE -> cartoonService.batchRenamePage(batchRenameRequestVO.getData());
            default -> {

                Library library = libraryService.getById(batchRenameRequestVO.getLibraryId());
                switch (library.getTypeEnum()) {
                    case MOVIE -> movieService.batchRename(batchRenameRequestVO.getData());
                    case CARTOON -> cartoonService.batchRename(batchRenameRequestVO.getData());
                    default -> throw new RuntimeException("暂未实现");
                }
            }
        }
        return success();
    }


}
