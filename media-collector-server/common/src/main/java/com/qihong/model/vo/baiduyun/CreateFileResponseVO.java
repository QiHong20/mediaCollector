package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Objects;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateFileResponseVO {

    private Integer errno;


    @JsonProperty("fs_id")
    private Long fsId;
    private String md5;
    private String server_filename;
    private String category;
    private String path;
    private String size;
    private String ctime;
    private String mtime;
    private String isdir;
    private String name;

    public boolean isSuccess() {
        return Objects.equals(errno, 0);
    }

}
