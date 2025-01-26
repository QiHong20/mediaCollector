package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class UploadFilePartResponseVO {
    private String md5;

    private String request_id;

    private Integer partseq;
}
