package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaiduyunGetAccessTokenVO {
    private Long expires_in;
    private String refresh_token;
    private String access_token;
    private String session_secret;
    private String session_key;
    private String scope;
}
