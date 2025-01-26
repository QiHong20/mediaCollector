package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.DataEncrypt;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class FilePreUploadVO extends PreUploadResponseVO {


    private InfoVO info;

    private PreUploadRequestVO preUploadRequestVO;

    /**
     * 从0开始，当一个文件需要按照20GB分割上传时使用
     */
    private Integer index;
    /**
     * 是否已上传
     */
    private Boolean uploaded;

    /**
     * 已上传的分片index
     */
    private Set<Integer> uploadedBlockList = new HashSet<>();

    @JsonIgnore
    private DataEncrypt dataEncrypt;

    /**
     * 文件id
     */
    private Long fsId;


    @JsonIgnore
    public CreateFileRequestVO toCreateFileApi() {
        CreateFileRequestVO copy = BeanUtils.copy(preUploadRequestVO, CreateFileRequestVO.class);
        copy.setUploadid(this.getUploadId());
        return copy;

    }


}
