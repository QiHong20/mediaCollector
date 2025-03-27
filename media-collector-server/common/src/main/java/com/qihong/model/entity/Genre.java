package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.SelectItem;
import com.qihong.model.vo.search.tmdb.TmdbMovieDetailVo;
import com.qihong.model.vo.search.tmdb.TmdbTvDetailVo;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName genre
 */
@TableName(value = "genre")
@Data
public class Genre implements Serializable, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     *
     */
    private String genre;

    /**
     *
     */
    private Integer tmdbId;

    /**
     *
     */
    private Integer scraperType;

    @TableField(exist = false)
    private String libraryIds;


    @JsonIgnore
    public MovieScraperTypeEnum getScraperTypeEnum() {
        return MovieScraperTypeEnum.parse(scraperType);
    }

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public static Genre from(TmdbMovieDetailVo.Genres genres) {
        Genre genre = new Genre();
        genre.setScraperType(MovieScraperTypeEnum.TMDB.getType());
        genre.setGenre(StringUtils.trim(genres.getName()));
        genre.setTmdbId(genres.getId());
        return genre;

    }

    public static Genre from(TmdbTvDetailVo.Genres genres) {
        Genre genre = new Genre();
        genre.setScraperType(MovieScraperTypeEnum.TMDB.getType());
        genre.setGenre(StringUtils.trim(genres.getName()));
        genre.setTmdbId(genres.getId());
        return genre;
    }

    public static Genre from(String name) {
        Genre genre = new Genre();
        genre.setGenre(StringUtils.trim(name));
        return genre;

    }

    @Override
    public String getItemLabel() {
        return genre;
    }

    @Override
    public Integer getItemId() {
        return id;
    }


    /**
     * 下载任务表
     * @TableName download_tasks
     */
    @TableName(value ="download_tasks")
    @Data
    public static class DownloadTasks {
        /**
         *
         */
        @TableId(type = IdType.AUTO)
        private Long id;

        /**
         * 0-等待中,1-下载中,2-已完成,3-已暂停,4-失败
         */
        private Integer status;

        /**
         * 下载保存路径
         */
        private String downloadPath;

        /**
         * 下载进度0-1
         */
        private Double progress;

        /**
         * 下载速度(B/s)
         */
        private Long downloadSpeed;

        /**
         * 已上传量(字节)
         */
        private Long uploaded;

        /**
         * 已下载量(字节)
         */
        private Long downloaded;

        /**
         * 当前连接的对等节点数
         */
        private Integer peers;

        /**
         * 当前种子数
         */
        private Integer seeders;

        /**
         * 磁力链的info_hash，40字符SHA1值
         */
        private String infoHash;

        /**
         * 资源名称
         */
        private String name;

        /**
         * 类型 1 磁力链  2 torrent
         */
        private Integer type;

        /**
         * 文件列表JSON格式
         */
        private String files;

        /**
         * 总大小(字节)
         */
        private Long totalSize;

        /**
         * 文件数量
         */
        private Integer fileCount;

        /**
         * 资源描述
         */
        private String description;

        /**
         *
         */
        private Date createTime;

        /**
         *
         */
        private Date updateTime;

        /**
         * 完成时间
         */
        private Date completeTime;
    }
}
