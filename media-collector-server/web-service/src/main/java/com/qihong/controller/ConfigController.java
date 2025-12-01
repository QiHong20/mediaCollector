package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.SysConfig;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.Result;
import com.qihong.service.*;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.SpringContextUtils;
import com.qihong.webdav.SecurityManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/config")
@Slf4j
public class ConfigController extends BaseController {


    @Autowired
    private IMovieService movieService;

    @Autowired
    private IConfigService configService;

    @Autowired
    private EMailService eMailService;

    @Autowired
    private DnsService dnsService;

    @Autowired
    private BaiDuYunService baiDuYunService;

    @Autowired
    private List<FileCacheService> fileCacheServiceList;
    @Lazy
    @Autowired
    private DownloadTasksService downloadTasksService;


    /**
     * 获取
     */
    @GetMapping("{section}")
    public Result<Map<String, String>> get(@PathVariable String section) {
        List<SysConfig> configList = configService.selectBySection(section);
        Map<String, String> map = new HashMap<>();
        for (SysConfig sysConfig : configList) {
            map.put(sysConfig.getKey(), sysConfig.getValue());
        }
        return Result.success(map);
    }

    /**
     * 获取
     */
    @GetMapping("{section}/{key}")
    public Result<String> get(@PathVariable String section, @PathVariable String key) {
        ConfigVo value = configService.getValue(section, key);
        if (value != null) {
            return success(value.getValue());
        }
        return success();
    }

    /**
     * 设置
     */
    @ModifyData
    @PostMapping("{section}")
    public Result<Void> set(@PathVariable String section, @RequestBody Map<String, String> configMap) {
        for (String key : configMap.keySet()) {
            configService.setValue(section, key, configMap.get(key));
            this.handle(section, key);
        }
        this.handle(section);
        return success();
    }

    /**
     * 设置
     */
    @ModifyData
    @PostMapping("{section}/{key}")
    public Result<Void> set(@PathVariable String section, @PathVariable String key, @RequestBody String body) {
        configService.setValue(section, key, body);
        this.handle(section, key);
        this.handle(section);

        return success();
    }

    private void handle(String section, String key) {
        SystemKeyEnum keyEnum = SystemKeyEnum.parse(section);
        switch (keyEnum) {
            case SYSTEM -> {
                switch (key) {
                    case "cachePath":
                        fileCacheServiceList.forEach(FileCacheService::changeCacheFile);
                }
            }
            case DOWNLOAD_TASK -> {
                downloadTasksService.config();
            }
            case SHARE -> {
                switch (key) {
                    case "webdav" -> {
                        SecurityManager bean = SpringContextUtils.getBean(SecurityManager.class);
                        if (bean != null) {
                            bean.init();
                        }
                    }

                }
            }
            case SYSTEM_DDNS -> dnsService.sync();
            case BAIDUYUN -> baiDuYunService.init();
        }
    }

    private void handle(String section) {
        SystemKeyEnum keyEnum = SystemKeyEnum.parse(section);
        switch (keyEnum) {
            case SYSTEM_PROXY ->//重置http
                    HttpClientUtil.updateOkHttpClient();
            case SYSTEM_EMAIL -> //重置email配置
                    eMailService.init();
        }
    }


}
