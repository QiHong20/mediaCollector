package com.qihong.model.vo;

import com.qihong.model.entity.DownloadTasks;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.List;

@Data
public class DownloadTaskInfoResponseVO {
    /**
     * 是否已存在
     */
    private Boolean isExist;
    /**
     * 已上传量(字节)
     */
    private Long uploaded;

    /**
     * 每个块的大小
     */
    private Integer pieceLength;

    /**
     * 总共的块数量
     */
    private Integer pieceAmount;


    /**
     * 磁力链的info_hash，40字符SHA1值
     */
    private String infoHash;

    /**
     * 资源名称
     */
    private String name;


    /**
     * 总大小(字节)
     */
    private Long totalSize;

    /**
     * 文件数量
     */
    private Integer fileCount;
    List<DownloadFileInfo> fileList;

    public static DownloadTaskInfoResponseVO from(DownloadTasks downloadTasks) {
        DownloadTaskInfoResponseVO copy = BeanUtils.copy(downloadTasks, DownloadTaskInfoResponseVO.class);
        if (downloadTasks.getId() != null) {
            copy.setIsExist(true);
        }
        return copy;
    }
}
