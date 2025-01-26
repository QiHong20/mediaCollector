package com.qihong.model.vo;

import com.qihong.model.entity.Library;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
public class LibraryInfoResponseVO {

    private Integer id;

    private String name;

    /**
     * 类型
     *
     * @see LibraryTypeEnum#getType()
     */
    private Integer type;

    private List<String> filePathList = new ArrayList<>();


    /**
     * 下载位置
     */
    private String downloadFilePath;

    /**
     * 上传文件夹
     */
    private String uploadFilePath;
    /**
     * 缓存文件夹
     */
    private String cacheFilePath;
    /**
     * 封面比例，默认为150
     */
    private Integer posterRate;


    /**
     * 合集显示模式 1 资料库中隐藏合集 2 资料库中显示合集,但不显示合集中的项 3 资料库中合集和项都显示
     */
    private Integer collectionMode;


    public static LibraryInfoResponseVO from(Library library) {
        LibraryInfoResponseVO copy = BeanUtils.copy(library, LibraryInfoResponseVO.class);
        String[] split = StringUtils.split(library.getFilePath(), ",");
        if (ArrayUtils.isNotEmpty(split)) {
            copy.setFilePathList(Arrays.stream(split).toList());

        }

        return copy;
    }
}
