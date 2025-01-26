package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FileInfoResponseVO {
    private String errmsg;
    private Integer errno;
    private List<BDFileVO> list;
    private String request_id;
}
