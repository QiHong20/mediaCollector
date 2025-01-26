package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.service.BaiDuYunService;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

@Data
@Slf4j
public class FileOperateResponseVO {


    private Integer errno;

    private String taskid;

    private String request_id;

    private List<InfoVO> info;

    @JsonIgnore
    private String newPath;


    @Data
    public static class InfoVO {

        private Integer errno;

        private String path;
    }

    @JsonIgnore
    public boolean isSuccess() {
        if (Objects.equals(errno, -1) || Objects.equals(errno, 111) || Objects.equals(errno, -6)) {
            BaiDuYunService bean = SpringContextUtils.getBean(BaiDuYunService.class);
            bean.refreshAccessToken();
            throw new BaiDuYunService.BaiduTokenExpiredException();
        }

        if (!CollectionUtils.isEmpty(info) && Objects.equals(info.get(0).getErrno(), 31034)) {
            try {
                log.info("正在等待重试");
                Thread.sleep(60000);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            throw new BaiDuYunService.BaiduTokenExpiredException();
        }
        return Objects.equals(errno, 0);
    }
}
