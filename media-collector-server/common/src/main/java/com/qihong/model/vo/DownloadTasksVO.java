package com.qihong.model.vo;

import com.qihong.model.entity.DownloadTasks;
import lombok.Data;

@Data

public class DownloadTasksVO extends DownloadTasks {
    private String keyword;
}
