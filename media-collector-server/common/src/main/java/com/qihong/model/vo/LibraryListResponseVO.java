package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.Library;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.utils.BeanUtils;
import lombok.Data;

@Data
public class LibraryListResponseVO {

    private Integer id;
    /**
     * 名称
     */
    private String name;
    /**
     * 类型
     *
     * @see LibraryTypeEnum#getType()
     */
    private Integer type;

    @JsonProperty("typeName")
    public String typeName() {
        return LibraryTypeEnum.parse(type).getMessage();
    }

    /**
     * 是否上传百度云
     */
    private Integer needUploadBd;

    /**
     * 上传是否需要加密
     */
    private Integer uploadEncrypt;

    private Long totalSize;

    private Long totalAmount;

    private Long uploadedSize;

    private Long uploadedAmount;

    /**
     * 封面比例，默认为null
     */
    private Integer posterRate;

    /**
     * 合集显示模式 1 资料库中隐藏合集 2 资料库中显示合集,但不显示合集中的项 3 资料库中合集和项都显示
     */
    private Integer collectionMode;

    public static LibraryListResponseVO from(Library library) {
        LibraryListResponseVO copy = BeanUtils.copy(library, LibraryListResponseVO.class);

        if (library.getLibraryBaiduUploadCondition() != null) {
            copy.setTotalAmount(library.getLibraryBaiduUploadCondition().getTotalAmount());
            copy.setTotalSize(library.getLibraryBaiduUploadCondition().getTotalSize());
            copy.setUploadedAmount(library.getLibraryBaiduUploadCondition().getUploadedAmount());
            copy.setUploadedSize(library.getLibraryBaiduUploadCondition().getUploadedSize());
        }
        return copy;
    }
}
