package com.qihong.model.vo;

import com.qihong.model.entity.CartoonPage;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 漫画page表（每张页的各项信息）
 */
@Data
@Slf4j
public class CartoonPageVO extends CartoonPage {
    private List<Integer> idList;

    private Integer userId;
}
