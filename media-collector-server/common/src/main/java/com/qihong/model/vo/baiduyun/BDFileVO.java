package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BDFileVO {
    private Integer category;
    @JsonProperty("fs_id")
    private Long fsId;
    private Integer isdir;
    private Long local_ctime;
    private Long local_mtime;
    private String md5;
    private String path;
    private Long server_ctime;
    private String server_filename;
    private Long server_mtime;
    private Long size;
    private String dlink;
    private ThumbVO thumbs;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ThumbVO {
        private String url1;
        private String url2;
        private String url3;
        private String url4;
        private String icon;
    }
}
