package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.qihong.annotations.ModifyData;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.BaiduyunLog;
import com.qihong.model.entity.Library;
import com.qihong.model.vo.*;
import com.qihong.model.vo.baiduyun.BaiduyunGetAccessTokenVO;
import com.qihong.service.*;
import com.qihong.utils.BeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/baiduyun")
@Slf4j
public class BaiduyunController extends BaseController {


    @Autowired
    private IMovieService movieService;

    @Autowired
    private IConfigService configService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private ICartoonPageService cartoonPageService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private EMailService eMailService;

    @Autowired
    private BaiDuYunService baiDuYunService;

    @Autowired
    private BaiduyunLogService baiduyunLogService;


    @GetMapping("info")
    public Result<BaiduUserDetailVO> info() {
        BaiduUserDetailVO baiduUserDetailVO = new BaiduUserDetailVO();
        ConfigVo refreshToken = configService.getValue(SystemKeyEnum.BAIDUYUN.section, "refresh_token");
        if (refreshToken != null) {
            baiduUserDetailVO.setBinded(true);
            baiDuYunService.refreshNetdiskInfo();
            baiDuYunService.refreshUserInfo();
            baiduUserDetailVO.setUserInfo(baiDuYunService.getUserInfo());
            baiduUserDetailVO.setNetdiskInfo(baiDuYunService.getNetdiskInfo());
        }
        return success(baiduUserDetailVO);
    }


    @GetMapping("library/list")
    public Result<List<LibraryListResponseVO>> list() {
        List<Library> list;
        if (!isShowNsfw()) {
            list = libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0));
        } else {
            list = libraryService.list();
        }

        List<LibraryBaiduUploadCondition> libraryBaiduUploadCondition = new ArrayList<>();
        List<Runnable> tasks = new ArrayList<>(Lists.newArrayList(
                () -> libraryBaiduUploadCondition.addAll(movieFileService.getLibraryBaiduUploadCondition()),
                () -> libraryBaiduUploadCondition.addAll(cartoonService.getLibraryBaiduUploadCondition()),
                () -> libraryBaiduUploadCondition.addAll(cartoonPageService.getLibraryBaiduUploadCondition())));
        asyncHandleService.runSameWebTaskSync(tasks);
        //添加已上传数量 和大小
        for (Library library : list) {

            for (LibraryBaiduUploadCondition baiduUploadCondition : libraryBaiduUploadCondition) {
                if (Objects.equals(library.getId(), baiduUploadCondition.getLibraryId())) {
                    if (library.getLibraryBaiduUploadCondition() == null) {
                        library.setLibraryBaiduUploadCondition(baiduUploadCondition);
                    } else {
                        LibraryBaiduUploadCondition temp = library.getLibraryBaiduUploadCondition();
                        temp.setUploadedAmount(temp.getUploadedAmount() + baiduUploadCondition.getUploadedAmount());
                        temp.setUploadedSize(temp.getUploadedSize() + baiduUploadCondition.getUploadedSize());
                        temp.setTotalSize(temp.getTotalSize() + baiduUploadCondition.getTotalSize());
                        temp.setTotalAmount(temp.getTotalAmount() + baiduUploadCondition.getTotalAmount());
                    }


                }
            }
        }


        return Result.success(list.stream().map(LibraryListResponseVO::from).collect(Collectors.toList()));
    }


    @PostMapping("updateLibrary")
    @ModifyData
    public Result<Void> updateLibrary(@RequestBody @Validated UpdateLibraryBaiduConfigRequestVO updateLibraryBaiduConfigRequestVO) {
        Library copy = BeanUtils.copy(updateLibraryBaiduConfigRequestVO, Library.class);
        libraryService.updateById(copy);
        return success();
    }


    @GetMapping("bindUrl")
    public Result<String> bind() {
        return success(baiDuYunService.getOAuthUrl());
    }

    @GetMapping("bind/{code}")
    @ModifyData
    public Result<Void> bind(@PathVariable String code) {
        BaiduyunGetAccessTokenVO accessToken = baiDuYunService.bindAndGetAccessToken(code);

        configService.setValue(SystemKeyEnum.BAIDUYUN.section, "access_token", accessToken.getAccess_token());
        configService.setValue(SystemKeyEnum.BAIDUYUN.section, "refresh_token", accessToken.getRefresh_token());

        baiDuYunService.refreshUserInfo();
        baiDuYunService.refreshNetdiskInfo();
        return success();
    }


    @PostMapping("log/list")
    public Result<Page<BaiduyunLog>> logList(@RequestBody @Validated BaiduyunLogRequestVO baiduyunLogRequestVO) {

        BaiduyunLogVO vo = BeanUtils.copy(baiduyunLogRequestVO, BaiduyunLogVO.class);

        if (!this.isShowNsfw()) {
            List<Integer> list = libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0)).stream().map(Library::getId).toList();
            vo.setLibraryIdList(list);
        }

        Page<BaiduyunLog> baiduyunLogPage = new Page<>(baiduyunLogRequestVO.getPage(), baiduyunLogRequestVO.getPageSize());

        Page<BaiduyunLog> page = baiduyunLogService.selectPage(baiduyunLogPage, vo);
        return success(page);
    }


    @GetMapping("report")
    public Result<List<BaiduyunUploadReportVO>> report() {
        List<Integer> libraryIdList;
        if (!this.isShowNsfw()) {
            libraryIdList = libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0)).stream().map(Library::getId).toList();
        } else {
            libraryIdList = libraryService.list().stream().map(Library::getId).toList();
        }
        List<BaiduyunUploadReportVO> baiduyunUploadReportVOS = baiduyunLogService.selectReport(libraryIdList);
        Map<Integer, String> map = new HashMap<>();
        for (BaiduyunUploadReportVO baiduyunUploadReportVO : baiduyunUploadReportVOS) {
            baiduyunUploadReportVO.setLibraryName(map.computeIfAbsent(baiduyunUploadReportVO.getLibraryId(), v -> libraryService.getById(v).getName()));
        }
        return success(baiduyunUploadReportVOS);
    }
}
