package com.qihong.model.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class QueryMetaResponseVO {
    /**
     * 属性查询列表
     */
    private PropertyQueryVO propertyQuery;

    @Data
    public static class PropertyQueryVO {
        /**
         * 查询1
         */
        private List<PropertyData> property1;
        /**
         * 查询2
         */
        private List<PropertyData> property2;
        /**
         * 查询模式
         */
        private List<PropertyData> queryMode;



        @Data
        public static class PropertyData {
            private String name;
            private String property;
            private String queryUrl;
            private String queryKey;
        }
    }

    /**
     * 排序列表
     */
    private List<QueryOrderSelectVO> orderList = new ArrayList<>();
}
