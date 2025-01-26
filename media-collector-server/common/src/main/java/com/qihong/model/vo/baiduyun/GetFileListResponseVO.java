package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetFileListResponseVO {
    private Integer cursor;
    private String errmsg;
    private Integer errno;
    private Integer has_more;
    private List<BDFileVO> list;

    private String request_id;


}
