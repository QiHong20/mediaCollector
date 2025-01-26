package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.service.BaiDuYunService;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PreUploadResponseVO {

    private String path;

    @JsonProperty("uploadid")
    private String uploadId;


    /**
     * 返回类型，系统内部状态字段
     * 2表示已经存在
     */
    @JsonProperty("return_type")
    private Integer returnType;

    /**
     * 需要上传的切片
     */
    @JsonProperty("block_list")
    private List<Integer> blockList = new ArrayList<>();

    /**
     * 错误码
     */
    private Integer errno;

    @JsonProperty("request_id")
    private String requestId;




    public boolean isSuccess() {
        if (Objects.equals(errno, -1) || Objects.equals(errno, 111) || Objects.equals(errno, -6)) {
            BaiDuYunService bean = SpringContextUtils.getBean(BaiDuYunService.class);
            bean.refreshAccessToken();
            throw new BaiDuYunService.BaiduTokenExpiredException();
        }
        return Objects.equals(errno, 0);
    }



    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class InfoVO {

        /**
         * 文件大小
         */
        private Long size;

        private Integer category;

        private Integer isdir;


        @JsonProperty("request_id")
        private String requestId;

        private String path;


        @JsonProperty("fs_id")
        private Long fsId;

        private String md5;

        private Long ctime;

        private Long mtime;

    }


}
