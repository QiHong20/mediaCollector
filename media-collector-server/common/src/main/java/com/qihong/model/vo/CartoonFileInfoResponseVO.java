package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.CartoonPage;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.FileUtils;
import lombok.Data;

import java.util.List;

@Data
public class CartoonFileInfoResponseVO {

    private String title;

    /**
     * 文件大小
     */
    private Long fileSize;

    @JsonProperty("prettyFileSize")
    public String prettyFileSize() {
        if (fileSize == null) {
            return "";
        }
        return FileUtils.toPrettyFileSize(fileSize);
    }

    private List<CartoonPageFileInfoResponseVO> pageList;

    @Data
    public static class CartoonPageFileInfoResponseVO {
        private Integer id;
        /**
         * 漫画id
         */
        private Integer cartoonId;
        /**
         * 文件地址
         */
        private String filePath;
        /**
         * 来源
         */
        private Integer source;
        /**
         * 是否下载完成
         */
        private Integer downloaded;
        /**
         * 高度
         */
        private Integer height;
        /**
         * 宽度
         */
        private Integer width;


        /**
         * 文件大小
         */
        private Long fileSize;

        @JsonProperty("prettyFileSize")
        public String prettyFileSize() {
            if (fileSize == null) {
                return "";
            }
            return FileUtils.toPrettyFileSize(fileSize);
        }


        public static CartoonPageFileInfoResponseVO from(CartoonPage cartoonPage) {
            return BeanUtils.copy(cartoonPage, CartoonPageFileInfoResponseVO.class);
        }
    }


}
