package com.qihong.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class PageResultVO<T> {
    /**
     * 数据
     */
    private List<T> data;
    /**
     * 总条数
     */
    private Long total;


    public PageResultVO(List<T> data, Long total) {
        this.data = data;
        this.total = total;
    }

    public PageResultVO(List<T> data) {
        this.data = data;
        this.total = (long) data.size();
    }
}
