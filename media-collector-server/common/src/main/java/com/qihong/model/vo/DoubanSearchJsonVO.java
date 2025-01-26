package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class DoubanSearchJsonVO {
    private String type;

    public PayloadVO payload;

    @Data
    public static class PayloadVO {
        private String text;

        private List<PayloadVO.ItemVO> items;

        @Data
        public static class ItemVO {
            @JsonProperty("tpl_name")
            private String tplName;

            private String title;

            private Integer id;
            @JsonProperty("cover_url")
            private String coverUrl;
        }

    }

}
