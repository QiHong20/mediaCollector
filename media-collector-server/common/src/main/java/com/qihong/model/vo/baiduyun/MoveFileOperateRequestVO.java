package com.qihong.model.vo.baiduyun;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Data
public class MoveFileOperateRequestVO {
    /**
     * 0 同步，1 自适应，2 异步
     */
    private Integer async = 0;

    private String filelist;

    /**
     * 全局ondup,遇到重复文件的处理策略,
     * fail(默认，直接返回失败)、newcopy(重命名文件)、overwrite、skip
     */
    private String ondup = "overwrite";

    @Data
    @NoArgsConstructor
    public static class MoveFileVO {
        private String path;

        private String newname;

        private String dest;

        private String ondup = "overwrite";

        public MoveFileVO(String src, String newname) {
//                this.path = URLEncoder.encode(src, StandardCharsets.UTF_8);
            this.path = src;
            this.dest = StringUtils.substring(newname, 0, StringUtils.lastIndexOf(newname, "/"));
            this.newname = StringUtils.substring(newname, StringUtils.lastIndexOf(newname, "/"));
        }
    }

}
