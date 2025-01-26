package com.qihong.model.vo;

import lombok.Data;

@Data
public class TmdbConfigVo {
    private String apiKey;
    private String lang;
    private Boolean useProxy;
}
