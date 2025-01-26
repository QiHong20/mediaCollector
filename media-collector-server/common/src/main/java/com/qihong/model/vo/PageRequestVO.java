package com.qihong.model.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

@Data
public class PageRequestVO {
    private Integer page = 1;
    private Integer pageSize = 10;

    public <T> Page<T> toPage() {
        return new Page<>(page, pageSize);
    }

}
