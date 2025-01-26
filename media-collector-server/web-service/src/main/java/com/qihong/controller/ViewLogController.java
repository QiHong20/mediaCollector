package com.qihong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.model.entity.User;
import com.qihong.model.entity.ViewLog;
import com.qihong.model.vo.*;
import com.qihong.service.IUserService;
import com.qihong.service.IViewLogService;
import com.qihong.utils.BeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/viewLog")
@Slf4j
public class ViewLogController extends BaseController {

    @Autowired
    private IViewLogService viewLogService;

    @Autowired
    private IUserService userService;


    /**
     * 搜索
     */
    @PostMapping("page")
    public Result<PageResultVO<ViewLogResponseVO>> page(@RequestBody @Validated ViewLogPageRequestVO entitySearchRequestVO) {

        Page<ViewLog> page = viewLogService.selectPage(entitySearchRequestVO.toPage(), BeanUtils.copy(entitySearchRequestVO, ViewLogVO.class));

        Map<Integer, User> map = new HashMap<>();
        for (ViewLog record : page.getRecords()) {
            record.setUsername(map.computeIfAbsent(record.getUserId(), userService::getById).getUsername());
        }
        return success(new PageResultVO<>(page.getRecords().stream().map(ViewLogResponseVO::from).toList(), page.getTotal()));
    }


}
