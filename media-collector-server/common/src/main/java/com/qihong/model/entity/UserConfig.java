package com.qihong.model.entity;

import com.aliyuncs.utils.StringUtils;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.model.vo.UserEntityViewConfigVO;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.JsonUtils;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 */
@TableName(value = "user_config")
@Data
public class UserConfig implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private String librarySortConfig;


    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @JsonIgnore
    public LibrarySortConfig getLibrarySortConfigEntity() {
        if (StringUtils.isEmpty(librarySortConfig)) {
            return new LibrarySortConfig();
        }

        return JsonUtils.parse(librarySortConfig, LibrarySortConfig.class);
    }

    @Data
    public static class LibrarySortConfig {
        private List<SortVO> sortList = new ArrayList<>();

        @Data
        public static class SortVO {
            private Integer id;
            private Integer sort;

        }


    }

}
