package com.qihong.model.vo;

import com.qihong.model.entity.DownloadTasks;
import lombok.Data;

import java.util.List;

@Data

public class DownloadTasksVO extends DownloadTasks {
    private String keyword;
    private List<Integer> libraryIdList;

    private Integer pieceAmount;
    private Integer pieceLength;
}
