package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data

@JsonIgnoreProperties(ignoreUnknown = true)
public class RefreshAccessTokenResponseVO {
    private String access_token;
    private String expires_in;
    private String refresh_token;
    private String scope;
    private String session_secret;
    private String session_key;

}
