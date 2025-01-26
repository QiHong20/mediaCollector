package com.qihong.model.vo;

import lombok.Data;

@Data
public class LibraryBaiduUploadCondition {
    private Integer libraryId;

    private Long totalSize;

    private Long totalAmount;

    private Long uploadedSize;

    private Long uploadedAmount;
}
