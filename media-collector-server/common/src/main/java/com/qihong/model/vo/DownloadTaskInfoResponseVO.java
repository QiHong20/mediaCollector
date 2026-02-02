package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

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
     * 原始磁力链
     */
    private String magnetUrl;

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
    private Integer downloadFileCount;

    List<DownloadFileInfo> fileList;
    List<TreeDownloadFileInfo> fileTree;


    @Data
    public static class TreeDownloadFileInfo {
        private Boolean isFile;
        /**
         * 文件夹为空
         */
        private Integer index;
        private Long fileSize;
        private Boolean needDownload;
        private String path;
        /**
         * 是否顶层
         */
        @JsonIgnore
        private Boolean isTop;
        @JsonIgnore
        private String oriPath;

        @JsonProperty("id")
        public String getId() {
            return oriPath + (isFile ? "" : "_path");
        }

        private List<TreeDownloadFileInfo> children = new ArrayList<>();


    }


    public static DownloadTaskInfoResponseVO from(DownloadTasks downloadTasks) {
        DownloadTaskInfoResponseVO copy = BeanUtils.copy(downloadTasks, DownloadTaskInfoResponseVO.class);
        if (downloadTasks.getId() != null) {
            copy.setIsExist(true);
        }
        List<DownloadFileInfo> fileList = downloadTasks.getFileList().stream()
                .filter(v -> !v.getIsPaddingFile())
                .collect(Collectors.toList());
        copy.setFileTree(convertToFileTree(fileList));
        copy.setDownloadFileCount(fileList.size());
        return copy;
    }

    public static List<TreeDownloadFileInfo> convertToFileTree(List<DownloadFileInfo> fileList) {
        if (fileList == null || fileList.isEmpty()) {
            return Collections.emptyList();
        }
        List<TreeDownloadFileInfo> result = new ArrayList<>();

        for (DownloadFileInfo downloadFileInfo : fileList) {
            if (StringUtils.contains(downloadFileInfo.getPath(), "\\")) {

                String[] menus = StringUtils.split(downloadFileInfo.getPath(), "\\");

                TreeDownloadFileInfo matchedNode = null;

                TreeDownloadFileInfo last = null;
                //查找
                boolean isAdd = false;

                boolean isMatched = false;
                for (int i = 0; i < menus.length; i++) {
                    String menu = menus[i];

                    if (!isAdd) {
                        isMatched = false;

                        for (TreeDownloadFileInfo child : (i == 0 ? result : matchedNode.getChildren())) {
                            if (StringUtils.equalsIgnoreCase(child.getPath(), menu)) {
                                matchedNode = child;
                                isMatched = true;
                                break;
                            }
                        }
                    }
                    if (!isMatched) {
                        if (last == null) {
                            last = matchedNode;
                        }
                        //添加
                        isAdd = true;

                        TreeDownloadFileInfo treeDownloadFileInfo = new TreeDownloadFileInfo();
                        treeDownloadFileInfo.setOriPath(downloadFileInfo.getPath());
                        treeDownloadFileInfo.setPath(menu);
                        if ((i == menus.length - 1)) {
                            treeDownloadFileInfo.setIsFile(true);
                            treeDownloadFileInfo.setFileSize(downloadFileInfo.getFileSize());
                            treeDownloadFileInfo.setIndex(downloadFileInfo.getIndex());
                        } else {
                            treeDownloadFileInfo.setIsFile(false);
                            treeDownloadFileInfo.setFileSize(0L);
                        }
                        if (last == null) {
                            result.add(treeDownloadFileInfo);
                            treeDownloadFileInfo.setIsTop(true);
                        } else {
                            last.getChildren().add(treeDownloadFileInfo);
                        }

                        last = treeDownloadFileInfo;
                    }
                }


//                }


            } else {

                //直接加入结果集
                TreeDownloadFileInfo treeDownloadFileInfo = new TreeDownloadFileInfo();
                treeDownloadFileInfo.setIsTop(false);
                treeDownloadFileInfo.setOriPath(downloadFileInfo.getPath());
                treeDownloadFileInfo.setPath(downloadFileInfo.getPath());
                treeDownloadFileInfo.setIsFile(true);
                treeDownloadFileInfo.setFileSize(downloadFileInfo.getFileSize());
                treeDownloadFileInfo.setIndex(treeDownloadFileInfo.getIndex());
                result.add(treeDownloadFileInfo);
            }

        }

        return result;

    }
}
