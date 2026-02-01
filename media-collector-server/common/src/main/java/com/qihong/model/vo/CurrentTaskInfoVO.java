package com.qihong.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.utils.BeanUtils;
import com.torrent4j.model.PeerInfo;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class CurrentTaskInfoVO {

    private String taskName;
    private Integer peerAmount;

    private Integer seedAmount;
    /**
     * 已完成块数量
     */
    private Integer pieceAmount;
    private List<Integer> downloadingPieces = new ArrayList<>();
    private List<Integer> downloadDonePieces = new ArrayList<>();
    private Integer completeAmount;

    private Integer connectionAmount;
    private Double progress;
    /**
     * 总大小(字节)
     */
    private Long totalSize;
    /**
     * 需要下载的大小
     */
    private Long needDownloadFileSize;

    /**
     * 文件数量
     */
    private Integer fileCount;
    private Integer needDownloadFileCount;
    /**
     * 完成的文件数量
     */
    private Integer completeFileCount;


    /**
     * 上传大小(字节)
     */
    private Long totalUpload;
    /**
     * 下载大小(字节)
     */
    private Long totalDownload;

    /**
     * 分享率
     */
    private Double shareRatio;


    private String infoHash;

    private List<DownloadTaskFileInfoVO> fileList = new ArrayList<>();

    private List<PeerInfo> peerList = new ArrayList<>();

    @Data
    public static class DownloadTaskFileInfoVO {


        private Long id;

        /**
         * 任务的hash
         */
        private String infoHash;

        /**
         * 0-等待中,1-下载中,2-已完成,3-已暂停,4-失败
         */
        private Integer status;

        /**
         * 下载保存路径
         */
        private String downloadPath;

        /**
         * 下载进度0-1
         */
        private Double progress;


        @TableField("`index`")
        private Integer index;


        private Long fileSize;
        /**
         * 已下载量(字节)
         */
        private Long downloaded;


        /**
         * 资源路径
         */
        private String filePath;

        private String fileName;


        /**
         * 完成时间
         */
        private Date completeTime;

        public static DownloadTaskFileInfoVO from(DownloadTasksFile downloadTasksFile) {
            DownloadTaskFileInfoVO copy = BeanUtils.copy(downloadTasksFile, DownloadTaskFileInfoVO.class);
            String[] split = StringUtils.split(downloadTasksFile.getFilePath(), "\\");
            copy.setFileName(split[split.length - 1]);

            return copy;
        }
    }
}
