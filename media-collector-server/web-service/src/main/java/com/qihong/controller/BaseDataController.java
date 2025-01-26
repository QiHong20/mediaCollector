package com.qihong.controller;

import com.qihong.model.vo.Result;
import com.qihong.service.BaseDataService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/baseData")
@Slf4j
public class BaseDataController extends BaseController {

    @Autowired
    private BaseDataService baseDataService;

    @Data
    public static class LanguageSearchVO {

        private String keyword;
    }

    @PostMapping("/language/list")
    public Result<List<BaseDataService.ISO639_2>> list(@RequestBody LanguageSearchVO languageSearchVO) {
        List<BaseDataService.ISO639_2> collect = BaseDataService.getList()
                .stream()
                .filter(v -> StringUtils.contains(v.getIso639_1(), languageSearchVO.getKeyword())
                        || StringUtils.contains(v.getIso639_2(), languageSearchVO.getKeyword())
                        || StringUtils.contains(v.getChineseName(), languageSearchVO.getKeyword())
                        || StringUtils.contains(v.getEnglishName(), languageSearchVO.getKeyword())
                        || StringUtils.contains(v.getSil14(), languageSearchVO.getKeyword()))
                .collect(Collectors.toList());
        return success(collect);
    }


}
