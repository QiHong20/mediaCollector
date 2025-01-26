/*
 Navicat Premium Data Transfer

 Source Server         : movie-scraper(aliyun)
 Source Server Type    : MySQL
 Source Server Version : 50743 (5.7.43-log)
 Source Host           : 101.133.168.191:3306
 Source Schema         : movie-scraper

 Target Server Type    : MySQL
 Target Server Version : 50743 (5.7.43-log)
 File Encoding         : 65001

 Date: 25/01/2025 20:43:51
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for actor
-- ----------------------------
DROP TABLE IF EXISTS `actor`;
CREATE TABLE `actor`  (
                          `id`                  int(11) NOT NULL AUTO_INCREMENT,
                          `scraper_type`        int(11) NULL DEFAULT NULL COMMENT '类型',
                          `place_of_birth`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出生地',
                          `tmdb_id`             int(11) NULL DEFAULT NULL COMMENT 'tmdbid',
                          `dmm_id`              int(11) NULL DEFAULT NULL COMMENT 'dmmId',
                          `third_id`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '第三方id',
                          `javbus_id`           varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'javbus id',
                          `original_name`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原名',
                          `name`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '姓名',
                          `name_reading`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '日语读音',
                          `constellation`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '星座',
                          `thumb_resource_uuid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像数据id',
                          `need_download_thumb` int(11) NULL DEFAULT 0 COMMENT '是否需要下载头像',
                          `thumb_version`       int(11) NULL DEFAULT 1 COMMENT '照片版本',
                          `thumb_url`           text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '头像地址',
                          `deathday`            varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '死亡日期',
                          `birthday`            varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出生日期',
                          `sex`                 varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别',
                          `plot`                varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '人物介绍',
                          `blood`               varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '血型',
                          `alias`               varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '别名',
                          `hobby`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '爱好',
                          `height`              int(11) NULL DEFAULT NULL COMMENT '身高',
                          `cup`                 varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '罩杯',
                          `bust`                int(11) NULL DEFAULT NULL COMMENT '胸围',
                          `waist`               int(11) NULL DEFAULT NULL COMMENT '腰围',
                          `hips`                int(11) NULL DEFAULT NULL COMMENT '臀围',
                          `update_time`         datetime NULL DEFAULT NULL,
                          `create_time`         datetime NULL DEFAULT NULL,
                          PRIMARY KEY (`id`) USING BTREE,
                          UNIQUE INDEX `idx_tmdbid`(`tmdb_id`) USING BTREE,
                          INDEX                 `idx_name`(`name`) USING BTREE,
                          INDEX                 `idx_birthday`(`birthday`) USING BTREE,
                          INDEX                 `idx_create_time`(`create_time`) USING BTREE,
                          INDEX                 `idx_ut`(`update_time`) USING BTREE,
                          INDEX                 `idx_placeofbirth`(`place_of_birth`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 48362 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for actor_images_resource
-- ----------------------------
DROP TABLE IF EXISTS `actor_images_resource`;
CREATE TABLE `actor_images_resource`
(
    `id`           int(11) NOT NULL AUTO_INCREMENT,
    `actor_id`     int(11) NULL DEFAULT 1 COMMENT '演员id',
    `type`         int(11) NULL DEFAULT 1 COMMENT '1 用户上传 2 刮削获取',
    `uuid`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一标识（下载地址/uuid',
    `selected`     int(11) NULL DEFAULT 0,
    `scraper_type` int(11) NULL DEFAULT NULL,
    `file_size`    bigint(20) NULL DEFAULT NULL,
    `data`         longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '数据',
    `create_time`  datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_time`  datetime NULL DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uni_uuid`(`uuid`) USING BTREE,
    INDEX          `idx_type`(`type`) USING BTREE,
    INDEX          `idx_actorid`(`actor_id`) USING BTREE,
    INDEX          `idx_file_size`(`file_size`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 430 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for album
-- ----------------------------
DROP TABLE IF EXISTS `album`;
CREATE TABLE `album`
(
    `id`                 int(11) NOT NULL AUTO_INCREMENT,
    `library_id`         int(11) NULL DEFAULT NULL COMMENT '库id',
    `artist_id`          int(11) NULL DEFAULT NULL COMMENT '艺术家',
    `title`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '专辑标题',
    `matched`            int(11) NULL DEFAULT 0 COMMENT '是否已匹配',
    `scraper_type`       int(11) NULL DEFAULT NULL COMMENT '刮削类型',
    `year`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '年份',
    `rate`               decimal(11, 5) NULL DEFAULT NULL COMMENT '评分',
    `try_matched`        int(11) NULL DEFAULT 0 COMMENT '是否尝试过自动匹配',
    `original_title`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始标题',
    `sort_title`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '排序标题',
    `outline`            varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
    `premiered`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '首映',
    `release`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发行',
    `TRAILER`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `LANGUAGES`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `date_added`         datetime NULL DEFAULT NULL,
    `poster_version`     int(11) NULL DEFAULT 1 COMMENT '海报图片版本',
    `background_version` int(11) NULL DEFAULT 1 COMMENT '背景图片版本',
    `create_time`        datetime NULL DEFAULT NULL,
    `update_time`        datetime NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                `MOVIE_ORIGINAL_TITLE_INDEX`(`original_title`) USING BTREE,
    INDEX                `MOVIE_TITLE_INDEX`(`title`) USING BTREE,
    INDEX                `idx_year`(`year`) USING BTREE,
    INDEX                `idx_libraryid`(`library_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '专辑' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for artist
-- ----------------------------
DROP TABLE IF EXISTS `artist`;
CREATE TABLE `artist`
(
    `id`                  int(11) NOT NULL AUTO_INCREMENT,
    `scraper_type`        int(11) NULL DEFAULT NULL COMMENT '类型',
    `place_of_birth`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出生地',
    `third_id`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '第三方id',
    `original_name`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原名',
    `name`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '姓名',
    `name_reading`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '日语读音',
    `constellation`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '星座',
    `thumb_resource_uuid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像数据id',
    `need_download_thumb` int(11) NULL DEFAULT 0 COMMENT '是否需要下载头像',
    `thumb_version`       int(11) NULL DEFAULT 1 COMMENT '照片版本',
    `thumb_url`           text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '头像地址',
    `deathday`            varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '死亡日期',
    `birthday`            varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出生日期',
    `sex`                 varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别',
    `plot`                varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '人物介绍',
    `update_time`         datetime NULL DEFAULT NULL,
    `create_time`         datetime NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                 `idx_name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '艺术家' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for audio_info
-- ----------------------------
DROP TABLE IF EXISTS `audio_info`;
CREATE TABLE `audio_info`  (
                               `ID`            int(11) NOT NULL AUTO_INCREMENT,
                               `movie_id`      int(11) NULL DEFAULT NULL COMMENT '影片id',
                               `movie_file_id` int(11) NULL DEFAULT NULL COMMENT '影片文件id',
                               `codec`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `LANGUAGE`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `CHANNELS`      int(11) NULL DEFAULT NULL,
                               `BIT_RATE`      int(11) NULL DEFAULT NULL,
                               `INDEX`         int(11) NULL DEFAULT NULL,
                               `create_time`   datetime NULL DEFAULT NULL,
                               `update_time`   datetime NULL DEFAULT NULL,
                               PRIMARY KEY (`ID`) USING BTREE,
                               INDEX           `idx_movieid`(`movie_id`) USING BTREE,
                               INDEX           `idx_moviefileid`(`movie_file_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 33778 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for author
-- ----------------------------
DROP TABLE IF EXISTS `author`;
CREATE TABLE `author`  (
                           `id`            int(11) NOT NULL AUTO_INCREMENT,
                           `scraper_type`  int(11) NULL DEFAULT NULL COMMENT '类型',
                           `parent_id`     int(11) NULL DEFAULT 0,
                           `original_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原名',
                           `name`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '姓名',
                           PRIMARY KEY (`id`) USING BTREE,
                           UNIQUE INDEX `idx_name`(`name`) USING BTREE,
                           INDEX           `idx_parentid`(`parent_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2332 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for baidu_delete_file_task
-- ----------------------------
DROP TABLE IF EXISTS `baidu_delete_file_task`;
CREATE TABLE `baidu_delete_file_task`  (
                                           `id`                 int(11) NOT NULL AUTO_INCREMENT,
                                           `library_id`         int(11) NULL DEFAULT NULL COMMENT '库i',
                                           `type`               int(11) NULL DEFAULT NULL COMMENT '类型 1 影片文件 2 pdf漫画 3 漫画图片',
                                           `file_path`          varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件路径',
                                           `baiduyun_file_path` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                           `uuid`               varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                           `file_type`          int(11) NULL DEFAULT NULL,
                                           `baiduyun_fs_id`     bigint(20) NULL DEFAULT NULL,
                                           `create_time`        datetime NULL DEFAULT NULL COMMENT '创建时间',
                                           `update_time`        datetime NULL DEFAULT NULL COMMENT '修改时间',
                                           PRIMARY KEY (`id`) USING BTREE,
                                           INDEX                `idx_library_id`(`library_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 242 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for baiduyun_log
-- ----------------------------
DROP TABLE IF EXISTS `baiduyun_log`;
CREATE TABLE `baiduyun_log`  (
                                 `id`              int(11) NOT NULL AUTO_INCREMENT,
                                 `library_id`      int(11) NULL DEFAULT NULL COMMENT '库i',
                                 `entity_id`       int(11) NULL DEFAULT NULL COMMENT '对象id',
                                 `type`            int(11) NULL DEFAULT NULL COMMENT '操作类型 1 上传 2 移动 3 删除 ',
                                 `local_path`      varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本地地址',
                                 `file_size`       bigint(20) NULL DEFAULT NULL COMMENT '文件大小',
                                 `remote_path`     varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '远程地址',
                                 `old_remote_path` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '旧的远程地址',
                                 `create_time`     datetime NULL DEFAULT NULL COMMENT '创建时间',
                                 `update_time`     datetime NULL DEFAULT NULL COMMENT '修改时间',
                                 PRIMARY KEY (`id`) USING BTREE,
                                 INDEX             `idx_library_id`(`library_id`) USING BTREE,
                                 INDEX             `idx_entity_id`(`entity_id`) USING BTREE,
                                 INDEX             `idx_createtime`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 636117 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cartoon
-- ----------------------------
DROP TABLE IF EXISTS `cartoon`;
CREATE TABLE `cartoon`  (
                            `ID`                       int(11) NOT NULL AUTO_INCREMENT,
                            `type`                     int(11) NULL DEFAULT 1 COMMENT '1 普通漫画 2 父级漫画（虚拟） 3 子漫画 ',
                            `file_type`                int(11) NULL DEFAULT 1 COMMENT '漫画文件类型 1 图片 2 pdf',
                            `spider_id`                int(11) NULL DEFAULT NULL COMMENT '爬虫id',
                            `title`                    varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题',
                            `desc`                     varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
                            `source`                   int(11) NULL DEFAULT NULL COMMENT '来源',
                            `downloaded`               int(11) NULL DEFAULT NULL COMMENT '是否已下载',
                            `episode_name`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '章节名',
                            `episode`                  int(11) NULL DEFAULT NULL COMMENT '第几集 ',
                            `library_id`               int(11) NULL DEFAULT NULL COMMENT '库',
                            `parent_id`                int(11) NULL DEFAULT NULL COMMENT '父级',
                            `parent_file_path`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                            `file_path`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址',
                            `old_file_path`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原地址',
                            `origin_file_path`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始地址',
                            `file_size`                bigint(20) NULL DEFAULT 0 COMMENT '文件大小',
                            `new_parent_file_path`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新地址',
                            `author`                   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '作者',
                            `jmtt_id`                  int(11) NULL DEFAULT NULL COMMENT '禁漫天堂id',
                            `not_jmtt_compose`         int(11) NULL DEFAULT 0 COMMENT '不需要禁漫天堂页面重组',
                            `nhentai_id`               int(11) NULL DEFAULT NULL COMMENT 'nhentai id',
                            `matched`                  int(11) NULL DEFAULT 0 COMMENT '是否已匹配',
                            `source_url`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                            `rate`                     decimal(11, 5) NULL DEFAULT NULL COMMENT '评分（平均）',
                            `url`                      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                            `SHARED_RESOURCE_USER`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                            `SHARED_RESOURCE_ID`       int(11) NULL DEFAULT NULL,
                            `info_file_path`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '信息文件地址',
                            `need_analysis_similarity` int(11) NULL DEFAULT 1,
                            `similarity_feature_data`  varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                            `cover_version`            int(11) NULL DEFAULT 1 COMMENT '封面版本',
                            `need_upload_bd`           int(11) NULL DEFAULT 1 COMMENT '是否需要上传百度云',
                            `last_upload_path`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一次上传位置',
                            `bd_upload_id`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '百度云上传id',
                            `bd_fs_id`                 bigint(20) NULL DEFAULT NULL COMMENT '百度云文件唯一id',
                            `create_time`              datetime NULL DEFAULT NULL,
                            `update_time`              datetime NULL DEFAULT NULL,
                            PRIMARY KEY (`ID`) USING BTREE,
                            INDEX                      `CARTOON_SPIDER_ID_INDEX`(`spider_id`) USING BTREE,
                            INDEX                      `idx_type`(`type`) USING BTREE,
                            INDEX                      `idx_file_path`(`file_path`) USING BTREE,
                            INDEX                      `idx_parent_file_path`(`new_parent_file_path`) USING BTREE,
                            INDEX                      `idx_infofilepath`(`info_file_path`) USING BTREE,
                            INDEX                      `idx_libraryid`(`library_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8597 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cartoon_author
-- ----------------------------
DROP TABLE IF EXISTS `cartoon_author`;
CREATE TABLE `cartoon_author`  (
                                   `ID`          int(11) NOT NULL AUTO_INCREMENT,
                                   `cartoon_id`  int(11) NULL DEFAULT NULL,
                                   `type`        int(11) NOT NULL,
                                   `source_type` int(11) NULL DEFAULT NULL,
                                   `author_id`   int(11) NULL DEFAULT NULL,
                                   PRIMARY KEY (`ID`) USING BTREE,
                                   UNIQUE INDEX `uni_cartoon_ID_author_id`(`cartoon_id`, `author_id`) USING BTREE,
                                   INDEX         `idx_cartoonid`(`cartoon_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9565 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cartoon_page
-- ----------------------------
DROP TABLE IF EXISTS `cartoon_page`;
CREATE TABLE `cartoon_page`  (
                                 `ID`               int(11) NOT NULL AUTO_INCREMENT,
                                 `uuid`             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                 `cartoon_id`       int(11) NULL DEFAULT NULL,
                                 `library_id`       int(11) NULL DEFAULT NULL,
                                 `file_path`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件全路径',
                                 `file_name`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
                                 `parent_file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父文件夹路径',
                                 `url`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                 `file_size`        bigint(20) NULL DEFAULT NULL,
                                 `old_file_path`    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原位置',
                                 `width`            int(11) NULL DEFAULT NULL,
                                 `source`           int(11) NULL DEFAULT NULL COMMENT '来源',
                                 `source_type`      int(11) NULL DEFAULT NULL COMMENT '来源类型 jmtt等',
                                 `pdf_pos`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'pdf文件中的位置',
                                 `height`           int(11) NULL DEFAULT NULL,
                                 `downloaded`       int(11) NULL DEFAULT NULL,
                                 `is_cover`         int(11) NULL DEFAULT NULL COMMENT '是否是封面',
                                 `need_upload_bd`   int(11) NULL DEFAULT 1,
                                 `last_upload_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                 `bd_upload_id`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '百度云上传id',
                                 `bd_fs_id`         bigint(20) NULL DEFAULT NULL COMMENT '百度云文件唯一id',
                                 `sort`             int(11) NULL DEFAULT NULL,
                                 `create_time`      datetime NULL DEFAULT NULL,
                                 `update_time`      datetime NULL DEFAULT NULL,
                                 PRIMARY KEY (`ID`) USING BTREE,
                                 UNIQUE INDEX `uni_file_path`(`file_path`) USING BTREE,
                                 INDEX              `idx_cartoonid`(`cartoon_id`) USING BTREE,
                                 INDEX              `idx_parent_file_path`(`parent_file_path`) USING BTREE,
                                 INDEX              `idx_downloaded`(`downloaded`) USING BTREE,
                                 INDEX              `idx_uuid`(`uuid`) USING BTREE,
                                 INDEX              `idx_library_id`(`library_id`) USING BTREE,
                                 INDEX              `idx_needupload`(`need_upload_bd`) USING BTREE,
                                 INDEX              `idx_filesize`(`file_size`) USING BTREE,
                                 INDEX              `idx_filepath_library`(`file_path`, `library_id`) USING BTREE,
                                 INDEX              `idxsource`(`source`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 569000 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cartoon_page_hash
-- ----------------------------
DROP TABLE IF EXISTS `cartoon_page_hash`;
CREATE TABLE `cartoon_page_hash`  (
                                      `id`              int(11) NOT NULL AUTO_INCREMENT,
                                      `cartoon_id`      int(11) NULL DEFAULT NULL COMMENT '漫画id',
                                      `cartoon_page_id` int(11) NULL DEFAULT NULL,
                                      `library_id`      int(11) NULL DEFAULT NULL,
                                      `md5`             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件摘要md5',
                                      `perceptual_hash` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '感知哈希算法-指纹',
                                      `histogram`       varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '直方图信息',
                                      `analysed`        int(11) NULL DEFAULT 0 COMMENT '是否分析过相似度',
                                      `create_time`     datetime NULL DEFAULT NULL,
                                      `update_time`     datetime NULL DEFAULT NULL,
                                      PRIMARY KEY (`id`) USING BTREE,
                                      UNIQUE INDEX `idx_cartoonpageid`(`cartoon_page_id`) USING BTREE,
                                      INDEX             `idx_cartoonid`(`cartoon_id`) USING BTREE,
                                      INDEX             `idx_library_id`(`library_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 171467 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cartoon_page_similarity
-- ----------------------------
DROP TABLE IF EXISTS `cartoon_page_similarity`;
CREATE TABLE `cartoon_page_similarity`  (
                                            `id`                   int(11) NOT NULL AUTO_INCREMENT,
                                            `compare_a`            int(11) NULL DEFAULT NULL COMMENT '比较对象a',
                                            `compare_b`            int(11) NULL DEFAULT NULL COMMENT '比较对象B',
                                            `similarity`           decimal(11, 5) NULL DEFAULT NULL COMMENT '相似度',
                                            `ph_similarity`        decimal(11, 5) NULL DEFAULT NULL COMMENT 'ph相似度',
                                            `histogram_similarity` decimal(11, 5) NULL DEFAULT NULL COMMENT '直方图相似度',
                                            `create_time`          datetime NULL DEFAULT NULL,
                                            `update_time`          datetime NULL DEFAULT NULL,
                                            PRIMARY KEY (`id`) USING BTREE,
                                            UNIQUE INDEX `uni_lab`(`compare_b`, `compare_a`) USING BTREE,
                                            INDEX                  `idx_comparea`(`compare_a`) USING BTREE,
                                            INDEX                  `idx_compareb`(`compare_b`) USING BTREE,
                                            INDEX                  `idx_similarity`(`similarity`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2919212 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cartoon_preview_temp
-- ----------------------------
DROP TABLE IF EXISTS `cartoon_preview_temp`;
CREATE TABLE `cartoon_preview_temp`  (
                                         `ID`              int(11) NOT NULL AUTO_INCREMENT,
                                         `CARTOON_ID`      int(11) NULL DEFAULT NULL,
                                         `CARTOON_PAGE_ID` int(11) NULL DEFAULT NULL,
                                         `FILE_PATH`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                         `CREATE_TIME`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                         `FILE_SIZE`       mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
                                         `WIDTH`           int(11) NULL DEFAULT NULL,
                                         `HEIGHT`          int(11) NULL DEFAULT NULL,
                                         `DOWNLOADED`      int(11) NULL DEFAULT NULL,
                                         `SORT`            int(11) NULL DEFAULT NULL,
                                         PRIMARY KEY (`ID`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cartoon_spider
-- ----------------------------
DROP TABLE IF EXISTS `cartoon_spider`;
CREATE TABLE `cartoon_spider`  (
                                   `ID`                    int(11) NOT NULL AUTO_INCREMENT,
                                   `TITLE`                 varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                   `CARTOON_SITE`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                   `ITEM_PATTERN`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                   `NEXT_PATTERN`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                   `IMAGE_CONTENT_PATTERN` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                   `IMAGE_NEXT_PATTERN`    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                   `IMAGE_EXCEPT_PATTERN`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                   `DATA_SAVE_FILE_PATH`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                   `CARTOON_SITE_TYPE`     int(11) NULL DEFAULT NULL,
                                   PRIMARY KEY (`ID`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cartoon_tag
-- ----------------------------
DROP TABLE IF EXISTS `cartoon_tag`;
CREATE TABLE `cartoon_tag`  (
                                `id`          int(11) NOT NULL AUTO_INCREMENT,
                                `cartoon_id`  int(11) NULL DEFAULT NULL COMMENT '漫画id',
                                `type`        int(11) NOT NULL COMMENT '1 系统（刮削自动绑定） 2 用户手动绑定',
                                `source_type` int(11) NULL DEFAULT NULL COMMENT '来源',
                                `tag_id`      int(11) NULL DEFAULT NULL COMMENT '标签id',
                                PRIMARY KEY (`id`) USING BTREE,
                                INDEX         `idx_tagid`(`tag_id`) USING BTREE,
                                INDEX         `idx_cartoonid`(`cartoon_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 55341 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for collections
-- ----------------------------
DROP TABLE IF EXISTS `collections`;
CREATE TABLE `collections`  (
                                `id`                       int(11) NOT NULL AUTO_INCREMENT,
                                `name`                     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
                                `desc`                     varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                `library_id`               int(11) NOT NULL COMMENT '库id',
                                `background_resource_uuid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '背景uuid',
                                `thumb_resource_uuid`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                `poster_version`           int(11) NULL DEFAULT 1 COMMENT '海报版本',
                                `background_version`       int(11) NULL DEFAULT 1 COMMENT '背景版本',
                                `movie_amount`             int(11) NULL DEFAULT 0,
                                `type`                     int(11) NOT NULL DEFAULT 2 COMMENT '1 系统 2 用户自定义 3 文件夹',
                                `is_auto_collect`          int(11) NULL DEFAULT 0 COMMENT '是否自动收集',
                                `need_generate_thumb`      int(11) NULL DEFAULT 1 COMMENT '是否需要生成封面',
                                `create_time`              datetime NULL DEFAULT NULL,
                                `update_time`              datetime NULL DEFAULT NULL,
                                PRIMARY KEY (`id`) USING BTREE,
                                UNIQUE INDEX `uninlt`(`name`, `library_id`, `type`) USING BTREE,
                                INDEX                      `idx_library_type`(`library_id`, `type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3262 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '合集' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for collections_rules
-- ----------------------------
DROP TABLE IF EXISTS `collections_rules`;
CREATE TABLE `collections_rules`
(
    `id`            bigint(20) NOT NULL AUTO_INCREMENT,
    `type`          int(11) NULL DEFAULT NULL COMMENT '类型  1 规则组  2 规则',
    `collection_id` int(11) NOT NULL COMMENT '集合id',
    `parent_id`     bigint(20) NULL DEFAULT NULL COMMENT '父规则id',
    `library_id`    int(11) NOT NULL COMMENT '库id',
    `operator`      varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '逻辑操作符 AND/OR',
    `condition`     varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则条件',
    `create_time`   datetime NULL DEFAULT NULL,
    `update_time`   datetime NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1604 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '集合规则' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for entity_all_cache
-- ----------------------------
DROP TABLE IF EXISTS `entity_all_cache`;
CREATE TABLE `entity_all_cache`
(
    `id`          int(11) NOT NULL AUTO_INCREMENT,
    `type`        int(11) NULL DEFAULT NULL,
    `library_id`  int(11) NULL DEFAULT NULL COMMENT '库id',
    `entity_id`   int(11) NULL DEFAULT 0 COMMENT '实体id',
    `data`        mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据',
    `create_time` datetime NULL DEFAULT NULL,
    `update_time` datetime NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uni_type_entityid`(`type`, `entity_id`) USING BTREE,
    UNIQUE INDEX `uni_library_entityid`(`library_id`, `entity_id`) USING BTREE,
    INDEX         `idx_type`(`type`) USING BTREE,
    INDEX         `idx_libraryid`(`library_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100046 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '实体缓存表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for entity_similarity
-- ----------------------------
DROP TABLE IF EXISTS `entity_similarity`;
CREATE TABLE `entity_similarity`  (
                                      `id`              int(11) NOT NULL AUTO_INCREMENT,
                                      `library_id`      int(11) NULL DEFAULT NULL,
                                      `type`            int(11) NULL DEFAULT NULL,
                                      `compare_a`       int(11) NOT NULL COMMENT '比较对象a',
                                      `compare_b`       int(11) NOT NULL COMMENT '比较对象B',
                                      `similarity_type` int(11) NOT NULL COMMENT '相似度类型 1 标签（类型）相似度 2 名称相似度',
                                      `similarity`      decimal(11, 5) NULL DEFAULT NULL COMMENT '相似度',
                                      `create_time`     datetime NULL DEFAULT NULL,
                                      `update_time`     datetime NULL DEFAULT NULL,
                                      PRIMARY KEY (`id`) USING BTREE,
                                      UNIQUE INDEX `uni_lab`(`compare_b`, `compare_a`, `library_id`, `similarity_type`) USING BTREE,
                                      INDEX             `idx_comparea`(`compare_a`) USING BTREE,
                                      INDEX             `idx_compareb`(`compare_b`) USING BTREE,
                                      INDEX             `idx_library_id`(`library_id`) USING BTREE,
                                      INDEX             `idx_type`(`type`) USING BTREE,
                                      INDEX             `idx_similarity`(`similarity`) USING BTREE,
                                      INDEX             `idx_st`(`similarity_type`) USING BTREE,
                                      INDEX             `idx_slcs`(`library_id`, `compare_a`, `compare_b`, `similarity_type`, `similarity`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12470694 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for entity_similarity_feature
-- ----------------------------
DROP TABLE IF EXISTS `entity_similarity_feature`;
CREATE TABLE `entity_similarity_feature`  (
                                              `id`            int(11) NOT NULL AUTO_INCREMENT,
                                              `library_id`    int(11) NULL DEFAULT NULL COMMENT '库i',
                                              `entity_id`     int(11) NULL DEFAULT NULL COMMENT '对象id',
                                              `title`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '对象名称',
                                              `feature_data`  varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '特征数据',
                                              `title_keyword` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题关键词 ',
                                              `create_time`   datetime NULL DEFAULT NULL COMMENT '创建时间',
                                              `update_time`   datetime NULL DEFAULT NULL COMMENT '修改时间',
                                              PRIMARY KEY (`id`) USING BTREE,
                                              UNIQUE INDEX `uni_le`(`library_id`, `entity_id`) USING BTREE,
                                              INDEX           `idx_library_id`(`library_id`) USING BTREE,
                                              INDEX           `idx_entity_id`(`entity_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 46574 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for genre
-- ----------------------------
DROP TABLE IF EXISTS `genre`;
CREATE TABLE `genre`  (
                          `ID`           int(11) NOT NULL AUTO_INCREMENT,
                          `genre`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `tmdb_id`      int(11) NULL DEFAULT NULL,
                          `scraper_type` int(11) NULL DEFAULT NULL,
                          PRIMARY KEY (`ID`) USING BTREE,
                          UNIQUE INDEX `uni_genre`(`genre`) USING BTREE,
                          INDEX          `MOVIE_GENRE_GENRE_INDEX`(`genre`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1005 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for jav_db
-- ----------------------------
DROP TABLE IF EXISTS `jav_db`;
CREATE TABLE `jav_db`  (
                           `id`          int(11) NOT NULL AUTO_INCREMENT,
                           `source_type` int(11) NULL DEFAULT NULL COMMENT '来源类型',
                           `title`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '影片标题',
                           `year`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '年份',
                           `outline`     varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
                           `source`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '来源',
                           `runtime`     int(11) NULL DEFAULT NULL COMMENT '时长',
                           `video_id`    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '番号',
                           `create_time` datetime NULL DEFAULT NULL,
                           `update_time` datetime NULL DEFAULT NULL,
                           PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for library
-- ----------------------------
DROP TABLE IF EXISTS `library`;
CREATE TABLE `library`  (
                            `id`                   int(11) NOT NULL AUTO_INCREMENT,
                            `name`                 varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库名称',
                            `type`                 int(11) NULL DEFAULT NULL COMMENT '库类型',
                            `file_path`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库位置',
                            `download_file_path`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '下载目录（同样需要位于库位置下面）',
                            `cache_file_path`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '缓存目录',
                            `upload_file_path`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上传目录',
                            `nsfw`                 int(11) NULL DEFAULT 0 COMMENT '是否 nsfw',
                            `sort`                 int(11) NULL DEFAULT 0 COMMENT '排序',
                            `need_upload_bd`       int(11) NULL DEFAULT 0 COMMENT '是否上传百度云',
                            `upload_encrypt`       int(11) NULL DEFAULT 0 COMMENT '上传是否加密',
                            `poster_rate`          int(11) NULL DEFAULT 150 COMMENT '封面宽高比',
                            `data_analyse`         int(11) NULL DEFAULT 1 COMMENT '数据分析',
                            `collection_mode`      int(11) NULL DEFAULT 1 COMMENT '合集显示模式',
                            `default_scraper_type` int(11) NULL DEFAULT NULL COMMENT '默认刮削器',
                            `create_time`          datetime NULL DEFAULT NULL,
                            `update_time`          datetime NULL DEFAULT NULL,
                            PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for library_report
-- ----------------------------
DROP TABLE IF EXISTS `library_report`;
CREATE TABLE `library_report`  (
                                   `id`                int(11) NOT NULL AUTO_INCREMENT,
                                   `library_id`        int(11) NULL DEFAULT NULL,
                                   `report_time`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '报告时间',
                                   `library_used`      bigint(20) NULL DEFAULT NULL COMMENT '库使用大小（数据库统计）',
                                   `library_real_used` bigint(20) NULL DEFAULT NULL COMMENT '库使用大小(真实大小)',
                                   `mount_total`       bigint(20) NULL DEFAULT NULL COMMENT '挂载点大小',
                                   `disk_total`        bigint(20) NULL DEFAULT NULL COMMENT '硬盘大小',
                                   `disk_used`         bigint(20) NULL DEFAULT NULL COMMENT '硬盘已使用',
                                   `create_time`       datetime NULL DEFAULT NULL,
                                   `update_time`       datetime NULL DEFAULT NULL,
                                   PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11642 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movie
-- ----------------------------
DROP TABLE IF EXISTS `movie`;
CREATE TABLE `movie`  (
                          `id`                       int(11) NOT NULL AUTO_INCREMENT,
                          `type`                     int(11) NULL DEFAULT NULL,
                          `library_id`               int(11) NULL DEFAULT NULL COMMENT '库id',
                          `title`                    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '影片标题',
                          `matched`                  int(11) NULL DEFAULT 0 COMMENT '是否已匹配',
                          `matched_id`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '匹配的id，url等',
                          `scraper_type`             int(11) NULL DEFAULT NULL COMMENT '刮削类型',
                          `year`                     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '年份',
                          `rate`                     decimal(11, 5) NULL DEFAULT NULL COMMENT '评分',
                          `fc2_id`                   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `fc2_rate`                 decimal(11, 5) NULL DEFAULT NULL,
                          `tmdb_rate`                decimal(11, 5) NULL DEFAULT NULL,
                          `tmdb_rate_count`          int(11) NULL DEFAULT NULL,
                          `imdb_rate`                decimal(11, 5) NULL DEFAULT NULL,
                          `imdb_rate_count`          int(11) NULL DEFAULT NULL,
                          `douban_rate`              decimal(11, 5) NULL DEFAULT NULL,
                          `douban_rate_count`        int(11) NULL DEFAULT NULL,
                          `rate_refresh_last_time`   datetime NULL DEFAULT NULL,
                          `try_matched`              int(11) NULL DEFAULT 0 COMMENT '是否尝试过自动匹配',
                          `original_title`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始标题',
                          `original_language`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始语言',
                          `sort_title`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '排序标题',
                          `EP_BOOK_MARK`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `user_rating`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户评级',
                          `top250`                   int(11) NULL DEFAULT NULL,
                          `outline`                  varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
                          `plot`                     varchar(3000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
                          `tagline`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `runtime`                  int(11) NULL DEFAULT NULL COMMENT '时长',
                          `mpaa`                     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `CERTIFICATION`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `video_id`                 varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '番号',
                          `imdb_id`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'imdbId',
                          `tmdbid`                   int(11) NULL DEFAULT NULL COMMENT 'tmdbId',
                          `dmm_id`                   varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `dmm_rate`                 decimal(11, 5) NULL DEFAULT NULL,
                          `tmdb_id`                  int(11) NULL DEFAULT NULL,
                          `douban_id`                int(11) NULL DEFAULT NULL COMMENT '豆瓣id',
                          `gechu_id`                 int(11) NULL DEFAULT NULL COMMENT 'gechuid',
                          `status`                   int(11) NULL DEFAULT 1 COMMENT '1 正常 2正在刮削',
                          `code`                     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `premiered`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '首映',
                          `release`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发行',
                          `TRAILER`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `LANGUAGES`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `date_added`               datetime NULL DEFAULT NULL,
                          `source`                   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `EDITION`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `file_path`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件所在文件夹',
                          `file_name`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
                          `file_size`                bigint(20) NULL DEFAULT NULL COMMENT '文件大小',
                          `parent_file_path`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父文件夹',
                          `new_parent_file_path`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新的父文件夹',
                          `POSTER_PATH`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `BACKDROP_PATH`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                          `original_file_name`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件名称',
                          `original_file_path`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件路径',
                          `poster_version`           int(11) NULL DEFAULT 1 COMMENT '海报图片版本',
                          `background_version`       int(11) NULL DEFAULT 1 COMMENT '背景图片版本',
                          `poster_preview_id`        int(11) NULL DEFAULT NULL COMMENT '海报图片预览图id',
                          `background_preview_id`    int(11) NULL DEFAULT NULL COMMENT '背景图片预览图id',
                          `need_analysis_similarity` int(11) NULL DEFAULT 1,
                          `create_time`              datetime NULL DEFAULT NULL,
                          `update_time`              datetime NULL DEFAULT NULL,
                          PRIMARY KEY (`id`) USING BTREE,
                          INDEX                      `MOVIE_ORIGINAL_TITLE_INDEX`(`original_title`) USING BTREE,
                          INDEX                      `MOVIE_TITLE_INDEX`(`title`) USING BTREE,
                          INDEX                      `MOVIE_TYPE_INDEX`(`type`) USING BTREE,
                          INDEX                      `MOVIE_ORIGINAL_FILE_NAME_INDEX`(`original_file_name`) USING BTREE,
                          INDEX                      `idx_year`(`year`) USING BTREE,
                          INDEX                      `idx_libraryid`(`library_id`) USING BTREE,
                          INDEX                      `idx_video`(`video_id`) USING BTREE,
                          INDEX                      `idx_newfilepath`(`new_parent_file_path`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 22409 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movie_actor
-- ----------------------------
DROP TABLE IF EXISTS `movie_actor`;
CREATE TABLE `movie_actor`  (
                                `ID`          int(11) NOT NULL AUTO_INCREMENT,
                                `movie_id`    int(11) NULL DEFAULT NULL,
                                `actor_id`    int(11) NULL DEFAULT NULL COMMENT '演员id',
                                `library_id`  int(11) NULL DEFAULT NULL COMMENT '库id',
                                `role`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色',
                                `sort`        int(11) NULL DEFAULT NULL,
                                `create_time` datetime NULL DEFAULT NULL,
                                `update_time` datetime NULL DEFAULT NULL,
                                PRIMARY KEY (`ID`) USING BTREE,
                                INDEX         `idx_movieid`(`movie_id`) USING BTREE,
                                INDEX         `actor_id`(`actor_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 48544 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movie_collection
-- ----------------------------
DROP TABLE IF EXISTS `movie_collection`;
CREATE TABLE `movie_collection`  (
                                     `id`            int(11) NOT NULL AUTO_INCREMENT,
                                     `collection_id` int(11) NULL DEFAULT NULL COMMENT '集合id',
                                     `library_id`    int(11) NULL DEFAULT NULL COMMENT '库id',
                                     `movie_id`      int(11) NULL DEFAULT NULL COMMENT '影片id',
                                     `entity_id`     int(11) NULL DEFAULT NULL COMMENT 'id',
                                     `type`          int(11) NULL DEFAULT 2 COMMENT '1 系统（刮削自动绑定） 2 用户手动绑定',
                                     `create_time`   datetime NULL DEFAULT NULL,
                                     `update_time`   datetime NULL DEFAULT NULL,
                                     PRIMARY KEY (`id`) USING BTREE,
                                     UNIQUE INDEX `uni_movie_id_collectionidtype`(`collection_id`, `entity_id`, `library_id`) USING BTREE,
                                     INDEX           `idx_libraryid`(`library_id`) USING BTREE,
                                     INDEX           `idx_movieid`(`movie_id`) USING BTREE,
                                     INDEX           `idx_collectionid`(`collection_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 37036 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movie_file
-- ----------------------------
DROP TABLE IF EXISTS `movie_file`;
CREATE TABLE `movie_file`  (
                               `ID`                              int(11) NOT NULL AUTO_INCREMENT,
                               `uuid`                            varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                               `movie_id`                        int(11) NULL DEFAULT NULL COMMENT '影片id',
                               `movie_file_id`                   int(11) NULL DEFAULT NULL COMMENT '影片文件id',
                               `tv_id`                           int(11) NULL DEFAULT NULL COMMENT '电视剧id',
                               `tv_season_id`                    int(11) NULL DEFAULT NULL COMMENT '电视剧季id',
                               `tv_episode_id`                   int(11) NULL DEFAULT NULL COMMENT '电视剧剧集id',
                               `library_id`                      int(11) NOT NULL COMMENT '库',
                               `source`                          int(11) NULL DEFAULT NULL,
                               `url`                             varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '下载地址',
                               `downloaded`                      int(11) NULL DEFAULT 0,
                               `type`                            int(11) NOT NULL COMMENT '类型',
                               `parent_file_path`                varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父文件位置',
                               `file_path`                       varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件位置',
                               `file_name`                       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
                               `old_file_path`                   varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '源文件位置',
                               `baiduyun_preview_set_path`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '百度云预览图压缩包位置',
                               `baiduyun_preview_fs_id`          bigint(20) NULL DEFAULT NULL,
                               `baiduyun_preview_video_set_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '百度云预览视频压缩包位置',
                               `baiduyun_preview_video_fs_id`    bigint(20) NULL DEFAULT NULL,
                               `height`                          int(11) NULL DEFAULT NULL COMMENT '高度',
                               `width`                           int(11) NULL DEFAULT NULL COMMENT '宽度',
                               `resolution`                      bigint(25) NULL DEFAULT NULL COMMENT '分辨率',
                               `sort`                            int(11) NULL DEFAULT 0 COMMENT '优先级',
                               `is_new`                          int(11) NULL DEFAULT 1,
                               `md5`                             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件唯一码',
                               `encode`                          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编码',
                               `runtime`                         bigint(20) NULL DEFAULT NULL COMMENT '播放时长',
                               `file_size`                       bigint(20) NULL DEFAULT NULL COMMENT '是否是新文件',
                               `need_upload_bd`                  int(11) NULL DEFAULT 1 COMMENT '是否需要上传百度云',
                               `last_upload_path`                varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一次上传的位置',
                               `origin_file_path`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件位置',
                               `origin_file_name`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件名',
                               `bd_upload_id`                    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '百度云上传id',
                               `bd_fs_id`                        bigint(20) NULL DEFAULT NULL COMMENT '百度云文件唯一id',
                               `create_time`                     datetime NULL DEFAULT NULL,
                               `update_time`                     datetime NULL DEFAULT NULL,
                               PRIMARY KEY (`ID`) USING BTREE,
                               UNIQUE INDEX `uni_uuid`(`uuid`) USING BTREE,
                               INDEX                             `idx_movie_id`(`movie_id`) USING BTREE,
                               INDEX                             `idx_md5`(`md5`) USING BTREE,
                               INDEX                             `idx_library_id`(`library_id`) USING BTREE,
                               INDEX                             `uni_filepath`(`file_path`) USING BTREE,
                               INDEX                             `idx_tse`(`tv_id`, `tv_season_id`, `tv_episode_id`) USING BTREE,
                               INDEX                             `idx_createtime`(`create_time`) USING BTREE,
                               INDEX                             `idx_tvepisodeid`(`tv_episode_id`) USING BTREE,
                               INDEX                             `idx_tvseasonid`(`tv_season_id`) USING BTREE,
                               INDEX                             `idx_tvid`(`tv_id`) USING BTREE,
                               INDEX                             `idx_url`(`url`) USING BTREE,
                               INDEX                             `idx_type`(`type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100381 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movie_genre
-- ----------------------------
DROP TABLE IF EXISTS `movie_genre`;
CREATE TABLE `movie_genre`  (
                                `ID`          int(11) NOT NULL AUTO_INCREMENT,
                                `movie_id`    int(11) NULL DEFAULT NULL,
                                `genre_id`    int(11) NULL DEFAULT NULL,
                                `type`        int(11) NOT NULL,
                                `source_type` int(11) NULL DEFAULT NULL,
                                PRIMARY KEY (`ID`) USING BTREE,
                                UNIQUE INDEX `uni_movieid_genreid`(`movie_id`, `genre_id`) USING BTREE,
                                INDEX         `MOVIE_GENRE_MOVIE_ID_INDEX`(`movie_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41918 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movie_preview
-- ----------------------------
DROP TABLE IF EXISTS `movie_preview`;
CREATE TABLE `movie_preview`  (
                                  `id`            int(11) NOT NULL AUTO_INCREMENT,
                                  `uuid`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件uuid',
                                  `gif_uuid`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'gif文件uuid',
                                  `movie_id`      int(11) NULL DEFAULT NULL COMMENT '影片id',
                                  `movie_file_id` int(11) NULL DEFAULT NULL COMMENT '影片文件id',
                                  `user_id`       int(11) NULL DEFAULT NULL,
                                  `tv_id`         int(11) NULL DEFAULT NULL COMMENT '电视剧id',
                                  `tv_season_id`  int(11) NULL DEFAULT NULL COMMENT '电视剧季id',
                                  `tv_episode_id` int(11) NULL DEFAULT NULL COMMENT '电视剧剧集id',
                                  `role`          int(11) NULL DEFAULT NULL COMMENT '角色 局部 全局',
                                  `source`        int(11) NULL DEFAULT 1 COMMENT '来源',
                                  `start_time` double NULL DEFAULT NULL COMMENT '开始时间',
                                  `duration` double NULL DEFAULT NULL,
                                  `width`         int(11) NULL DEFAULT NULL COMMENT '宽度',
                                  `height`        int(11) NULL DEFAULT NULL COMMENT '高度',
                                  `create_time`   datetime NULL DEFAULT NULL,
                                  PRIMARY KEY (`id`) USING BTREE,
                                  INDEX           `idx_movie_id`(`movie_id`) USING BTREE,
                                  INDEX           `idx_role`(`role`) USING BTREE,
                                  INDEX           `idx_uuid`(`uuid`) USING BTREE,
                                  INDEX           `idx_gifuuid`(`gif_uuid`) USING BTREE,
                                  INDEX           `idx_moviefileid`(`movie_file_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 250656 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movie_producer
-- ----------------------------
DROP TABLE IF EXISTS `movie_producer`;
CREATE TABLE `movie_producer`  (
                                   `ID`          int(11) NOT NULL AUTO_INCREMENT,
                                   `movie_id`    int(11) NULL DEFAULT NULL,
                                   `producer_id` int(11) NULL DEFAULT NULL,
                                   `library_id`  int(11) NULL DEFAULT NULL,
                                   `role`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                   `type`        int(11) NULL DEFAULT NULL,
                                   `source_type` int(11) NULL DEFAULT NULL,
                                   `sort`        int(11) NULL DEFAULT NULL,
                                   `create_time` datetime NULL DEFAULT NULL,
                                   `update_time` datetime NULL DEFAULT NULL,
                                   PRIMARY KEY (`ID`) USING BTREE,
                                   INDEX         `MOVIE_PRODUCER_MOVIE_ID_INDEX`(`movie_id`) USING BTREE,
                                   INDEX         `idx_producerid`(`producer_id`) USING BTREE,
                                   INDEX         `idx_role`(`role`) USING BTREE,
                                   INDEX         `idx_movieid_role`(`movie_id`, `role`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 47246 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movie_studio
-- ----------------------------
DROP TABLE IF EXISTS `movie_studio`;
CREATE TABLE `movie_studio`  (
                                 `ID`          int(11) NOT NULL AUTO_INCREMENT,
                                 `movie_id`    int(11) NULL DEFAULT NULL,
                                 `studio_id`   int(11) NULL DEFAULT NULL,
                                 `type`        int(11) NULL DEFAULT NULL,
                                 `source_type` int(11) NULL DEFAULT NULL,
                                 PRIMARY KEY (`ID`) USING BTREE,
                                 UNIQUE INDEX `uni_movieid_studioid`(`movie_id`, `studio_id`) USING BTREE,
                                 INDEX         `MOVIE_STUDIO_MOVIE_ID_INDEX`(`movie_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11972 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movie_tag
-- ----------------------------
DROP TABLE IF EXISTS `movie_tag`;
CREATE TABLE `movie_tag`  (
                              `ID`          int(11) NOT NULL AUTO_INCREMENT,
                              `movie_id`    int(11) NULL DEFAULT NULL,
                              `tag_id`      int(11) NULL DEFAULT NULL,
                              `type`        int(11) NOT NULL,
                              `source_type` int(11) NULL DEFAULT NULL,
                              PRIMARY KEY (`ID`) USING BTREE,
                              UNIQUE INDEX `uni_movie_id_tag_id`(`movie_id`, `tag_id`) USING BTREE,
                              INDEX         `MOVIE_TAG_MOVIE_ID_INDEX`(`movie_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 51417 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for music
-- ----------------------------
DROP TABLE IF EXISTS `music`;
CREATE TABLE `music`
(
    `ID`            int(11) NOT NULL AUTO_INCREMENT,
    `uuid`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `title`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '歌名',
    `track_number`  varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '音轨编号',
    `date`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发行时间',
    `genre`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流派',
    `comment`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注释',
    `lyrics`        longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '歌词',
    `artist_id`     int(11) NULL DEFAULT NULL COMMENT '艺术家id',
    `album_id`      int(11) NULL DEFAULT NULL COMMENT '专辑id',
    `music_file_id` int(11) NULL DEFAULT NULL COMMENT '音乐文件id',
    `library_id`    int(11) NOT NULL COMMENT '库',
    `md5`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件唯一码',
    `runtime`       bigint(20) NULL DEFAULT NULL COMMENT '播放时长',
    `file_size`     bigint(20) NULL DEFAULT NULL COMMENT '是否是新文件',
    `create_time`   datetime NULL DEFAULT NULL,
    `update_time`   datetime NULL DEFAULT NULL,
    PRIMARY KEY (`ID`) USING BTREE,
    UNIQUE INDEX `uni_uuid`(`uuid`) USING BTREE,
    INDEX           `idx_artist_id`(`artist_id`) USING BTREE,
    INDEX           `idx_md5`(`md5`) USING BTREE,
    INDEX           `idx_library_id`(`library_id`) USING BTREE,
    INDEX           `idx_createtime`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '音乐' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for music_file
-- ----------------------------
DROP TABLE IF EXISTS `music_file`;
CREATE TABLE `music_file`
(
    `ID`               int(11) NOT NULL AUTO_INCREMENT,
    `uuid`             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `artist_id`        int(11) NULL DEFAULT NULL COMMENT '艺术家id',
    `music_id`         int(11) NULL DEFAULT NULL COMMENT '音乐id',
    `library_id`       int(11) NOT NULL COMMENT '库',
    `source`           int(11) NULL DEFAULT NULL,
    `url`              varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '下载地址',
    `downloaded`       int(11) NULL DEFAULT 0,
    `type`             int(11) NOT NULL COMMENT '类型',
    `parent_file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父文件位置',
    `file_path`        varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件位置',
    `file_name`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
    `old_file_path`    varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '源文件位置',
    `height`           int(11) NULL DEFAULT NULL COMMENT '高度',
    `width`            int(11) NULL DEFAULT NULL COMMENT '宽度',
    `sort`             int(11) NULL DEFAULT 0 COMMENT '优先级',
    `is_new`           int(11) NULL DEFAULT 1,
    `md5`              varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件唯一码',
    `encode`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编码',
    `runtime`          bigint(20) NULL DEFAULT NULL COMMENT '播放时长',
    `file_size`        bigint(20) NULL DEFAULT NULL COMMENT '是否是新文件',
    `need_upload_bd`   int(11) NULL DEFAULT 1 COMMENT '是否需要上传百度云',
    `last_upload_path` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一次上传的位置',
    `origin_file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件位置',
    `origin_file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件名',
    `bd_upload_id`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '百度云上传id',
    `bd_fs_id`         bigint(20) NULL DEFAULT NULL COMMENT '百度云文件唯一id',
    `create_time`      datetime NULL DEFAULT NULL,
    `update_time`      datetime NULL DEFAULT NULL,
    PRIMARY KEY (`ID`) USING BTREE,
    UNIQUE INDEX `uni_uuid`(`uuid`) USING BTREE,
    INDEX              `idx_artist_id`(`artist_id`) USING BTREE,
    INDEX              `idx_md5`(`md5`) USING BTREE,
    INDEX              `idx_library_id`(`library_id`) USING BTREE,
    INDEX              `uni_filepath`(`file_path`) USING BTREE,
    INDEX              `idx_createtime`(`create_time`) USING BTREE,
    INDEX              `idx_url`(`url`) USING BTREE,
    INDEX              `idx_type`(`type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '音乐文件' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for play_list
-- ----------------------------
DROP TABLE IF EXISTS `play_list`;
CREATE TABLE `play_list`
(
    `id`          int(11) NOT NULL,
    `title`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `type`        int(11) NULL DEFAULT NULL COMMENT '1 视频',
    `user_id`     int(11) NULL DEFAULT NULL COMMENT '用户id',
    `entity_list` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '影片集合 json格式{entityId,libraryId}',
    `sum`         bigint(20) NULL DEFAULT NULL COMMENT '总时长等',
    `create_time` datetime NULL DEFAULT NULL,
    `update_time` datetime NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '播放列表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for producer
-- ----------------------------
DROP TABLE IF EXISTS `producer`;
CREATE TABLE `producer`  (
                             `id`                  int(11) NOT NULL AUTO_INCREMENT,
                             `name`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                             `thumb_resource_uuid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                             `thumb_version`       int(11) NULL DEFAULT 1,
                             `need_download_thumb` int(11) NULL DEFAULT 0,
                             `thumb_url`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                             `tmdb_id`             int(11) NULL DEFAULT NULL,
                             `scraper_type`        int(11) NULL DEFAULT NULL,
                             PRIMARY KEY (`id`) USING BTREE,
                             UNIQUE INDEX `uni_tmdbid`(`tmdb_id`) USING BTREE,
                             INDEX                 `MOVIE_PRODUCER_NAME_INDEX`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12142 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for resource
-- ----------------------------
DROP TABLE IF EXISTS `resource`;
CREATE TABLE `resource`  (
                             `id`          int(11) NOT NULL AUTO_INCREMENT,
                             `type`        int(255) NULL DEFAULT 1 COMMENT '1 数据库存储 2 文件系统存储',
                             `uuid`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据',
                             `source_type` int(11) NULL DEFAULT NULL COMMENT '来源类型',
                             `suffix`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                             `file_size`   bigint(20) NULL DEFAULT NULL,
                             `file_path`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '存储位置',
                             `data`        longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '数据',
                             `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                             `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
                             PRIMARY KEY (`id`) USING BTREE,
                             UNIQUE INDEX `uni_uuid`(`uuid`) USING BTREE,
                             INDEX         `idx_source_type`(`source_type`) USING BTREE,
                             INDEX         `idx_type`(`type`) USING BTREE,
                             INDEX         `idx_suffix`(`suffix`) USING BTREE,
                             INDEX         `idx_file_size`(`file_size`) USING BTREE,
                             INDEX         `idx_suffix_type`(`suffix`, `type`) USING BTREE,
                             INDEX         `idx_suffix_type_id`(`id`, `type`, `suffix`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 870198 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for resource_backup
-- ----------------------------
DROP TABLE IF EXISTS `resource_backup`;
CREATE TABLE `resource_backup`
(
    `id`               bigint(20) NOT NULL AUTO_INCREMENT,
    `uuid`             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `file_type`        int(11) NULL DEFAULT NULL COMMENT '文件类型',
    `file_size`        bigint(20) NULL DEFAULT NULL,
    `file_path`        varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件地址',
    `backup_file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备份文件地址',
    `backup_task_id`   varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '第三方备份任务id',
    `backup_file_id`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '第三方备份文件id',
    `backup_data`      longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '备份的结果',
    `backup_detail`    longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '备份的细节',
    `operate_type`     int(11) NULL DEFAULT NULL COMMENT '操作类型 1 添加 2 移动 3 删除',
    `upload_status`    int(11) NULL DEFAULT 0 COMMENT '备份状态 0 无操作 1 正在备份  2 备份成功 3 备份失败',
    `upload_msg`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `move_status`      int(11) NULL DEFAULT 0 COMMENT '备份状态 0 无操作 1 正在备份  2 备份成功 3 备份失败',
    `move_msg`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `delete_status`    int(11) NULL DEFAULT 0 COMMENT '备份状态 0 无操作 1 正在备份  2 备份成功 3 备份失败',
    `delete_msg`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `backup_source`    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备份源 （aliyun',
    `create_time`      datetime NULL DEFAULT NULL,
    `update_time`      datetime NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `idx_uuid`(`uuid`, `file_type`) USING BTREE,
    INDEX              `idx_file_type`(`file_type`) USING BTREE,
    INDEX              `idx_status`(`upload_status`) USING BTREE,
    INDEX              `idx_backup_source`(`backup_source`) USING BTREE,
    INDEX              `idx_movestatus`(`move_status`) USING BTREE,
    INDEX              `idx_deletestatus`(`delete_status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1291719 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '资源备份表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for resource_backup_log
-- ----------------------------
DROP TABLE IF EXISTS `resource_backup_log`;
CREATE TABLE `resource_backup_log`
(
    `id`               bigint(20) NOT NULL AUTO_INCREMENT,
    `uuid`             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `file_type`        int(11) NULL DEFAULT NULL COMMENT '文件类型',
    `file_size`        bigint(20) NULL DEFAULT NULL,
    `file_path`        varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件地址',
    `backup_file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备份文件地址',
    `backup_task_id`   varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '第三方备份任务id',
    `backup_file_id`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '第三方备份文件id',
    `backup_data`      varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备份的结果',
    `backup_detail`    varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备份的细节',
    `operate_type`     int(11) NULL DEFAULT NULL COMMENT '操作类型 1 添加 2 移动 3 删除',
    `status`           int(11) NULL DEFAULT NULL COMMENT '备份状态 0 待备份 1 正在备份  2 备份成功 3 备份失败',
    `backup_source`    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备份源 （aliyun',
    `create_time`      datetime NULL DEFAULT NULL,
    `update_time`      datetime NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `idx_uuid`(`uuid`) USING BTREE,
    INDEX              `idx_file_type`(`file_type`) USING BTREE,
    INDEX              `idx_status`(`status`) USING BTREE,
    INDEX              `idx_backup_source`(`backup_source`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '资源备份日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for studio
-- ----------------------------
DROP TABLE IF EXISTS `studio`;
CREATE TABLE `studio`  (
                           `ID`           int(11) NOT NULL AUTO_INCREMENT,
                           `studio`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                           `scraper_type` int(11) NULL DEFAULT NULL COMMENT '类型',
                           `tmdb_Id`      int(11) NULL DEFAULT NULL COMMENT '第三方id',
                           PRIMARY KEY (`ID`) USING BTREE,
                           UNIQUE INDEX `MOVIE_STUDIO_STUDIO_INDEX`(`studio`, `tmdb_Id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1550 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for subtitle_info
-- ----------------------------
DROP TABLE IF EXISTS `subtitle_info`;
CREATE TABLE `subtitle_info`  (
                                  `id`             int(11) NOT NULL AUTO_INCREMENT,
                                  `index`          int(11) NULL DEFAULT NULL,
                                  `movie_id`       int(11) NULL DEFAULT NULL,
                                  `tv_id`          int(11) NULL DEFAULT NULL,
                                  `tv_episode_id`  int(11) NULL DEFAULT NULL,
                                  `language`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                  `source`         int(11) NULL DEFAULT NULL COMMENT '0 外挂 1 内嵌',
                                  `movie_file_id`  int(11) NULL DEFAULT NULL,
                                  `format`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '格式',
                                  `language_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                  `create_time`    datetime NULL DEFAULT NULL,
                                  `update_time`    datetime NULL DEFAULT NULL,
                                  `remark`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                  PRIMARY KEY (`id`) USING BTREE,
                                  INDEX            `idx_moviefileid`(`movie_file_id`) USING BTREE,
                                  INDEX            `idx_movieid`(`movie_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 28437 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
                               `id`      int(11) NOT NULL AUTO_INCREMENT,
                               `section` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `key`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `value`   varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               PRIMARY KEY (`id`) USING BTREE,
                               UNIQUE INDEX `uni_section_key`(`section`, `key`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 64 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tag
-- ----------------------------
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag`  (
                        `ID`           int(11) NOT NULL AUTO_INCREMENT,
                        `tmdb_id`      int(11) NULL DEFAULT NULL COMMENT 'tmdb平台id',
                        `parent_id`    int(11) NULL DEFAULT 0 COMMENT '父标签',
                        `tag`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                        `scraper_type` int(11) NULL DEFAULT NULL,
                        PRIMARY KEY (`ID`) USING BTREE,
                        UNIQUE INDEX `uni_tag`(`tag`) USING BTREE,
                        INDEX          `idx_parentid`(`parent_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6063 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tartoon_tag
-- ----------------------------
DROP TABLE IF EXISTS `tartoon_tag`;
CREATE TABLE `tartoon_tag`  (
                                `ID`         int(11) NOT NULL AUTO_INCREMENT,
                                `cartoon_ID` int(11) NULL DEFAULT NULL,
                                `tag_id`     int(11) NULL DEFAULT NULL,
                                PRIMARY KEY (`ID`) USING BTREE,
                                UNIQUE INDEX `uni_cartoon_ID_tag_id`(`cartoon_ID`, `tag_id`) USING BTREE,
                                INDEX        `idx_cartoonid`(`cartoon_ID`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tv
-- ----------------------------
DROP TABLE IF EXISTS `tv`;
CREATE TABLE `tv`  (
                       `id`                       int(11) NOT NULL AUTO_INCREMENT,
                       `library_id`               int(11) NULL DEFAULT NULL COMMENT '库id',
                       `title`                    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '影片标题',
                       `original_title`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始标题',
                       `matched`                  int(11) NULL DEFAULT 0 COMMENT '是否已匹配',
                       `matched_id`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '匹配的id，url等',
                       `tmdb_id`                  int(11) NULL DEFAULT NULL COMMENT 'tmdb id',
                       `rate_refresh_last_time`   datetime NULL DEFAULT NULL,
                       `douban_rate_count`        int(11) NULL DEFAULT NULL,
                       `douban_rate`              decimal(11, 5) NULL DEFAULT NULL,
                       `imdb_rate_count`          int(11) NULL DEFAULT NULL,
                       `imdb_rate`                decimal(11, 5) NULL DEFAULT NULL,
                       `tmdb_rate_count`          int(11) NULL DEFAULT NULL,
                       `imdb_id`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                       `tvdb_id`                  int(11) NULL DEFAULT NULL COMMENT 'tvdb id',
                       `douban_id`                int(11) NULL DEFAULT NULL,
                       `scraper_type`             int(11) NULL DEFAULT NULL COMMENT '刮削类型',
                       `year`                     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '年份',
                       `rate`                     decimal(11, 5) NULL DEFAULT NULL COMMENT '评分',
                       `tmdb_rate`                decimal(11, 5) NULL DEFAULT NULL COMMENT 'tmdb评分',
                       `try_matched`              int(11) NULL DEFAULT 0 COMMENT '是否尝试过自动匹配',
                       `sort_title`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '排序标题',
                       `user_rating`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户评级',
                       `top250`                   int(11) NULL DEFAULT NULL,
                       `outline`                  varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
                       `plot`                     varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
                       `tagline`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                       `runtime`                  int(11) NULL DEFAULT NULL COMMENT '时长',
                       `tvdbid`                   int(11) NULL DEFAULT NULL COMMENT 'tvdbid',
                       `status`                   int(11) NULL DEFAULT 1 COMMENT '状态 1 正常 2 正在刮削',
                       `code`                     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                       `premiered`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '首映',
                       `release`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发行',
                       `file_path`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件所在文件夹',
                       `file_name`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
                       `file_size`                bigint(20) NULL DEFAULT NULL COMMENT '文件大小',
                       `poster_version`           int(11) NULL DEFAULT 1 COMMENT '海报版本',
                       `background_version`       int(11) NULL DEFAULT 1 COMMENT '背景版本',
                       `parent_file_path`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父文件夹',
                       `new_parent_file_path`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新的父文件夹',
                       `original_file_name`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件名称',
                       `original_file_path`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件路径',
                       `original_language`        varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始语言',
                       `need_analysis_similarity` int(11) NULL DEFAULT 1,
                       `create_time`              datetime NULL DEFAULT NULL,
                       `update_time`              datetime NULL DEFAULT NULL,
                       PRIMARY KEY (`id`) USING BTREE,
                       INDEX                      `idx_original_title`(`original_title`) USING BTREE,
                       INDEX                      `idx_title`(`title`) USING BTREE,
                       INDEX                      `idx_originfilename`(`original_file_name`) USING BTREE,
                       INDEX                      `idx_year`(`year`) USING BTREE,
                       INDEX                      `idx_libraryid`(`library_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 734 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电视剧' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tv_actor
-- ----------------------------
DROP TABLE IF EXISTS `tv_actor`;
CREATE TABLE `tv_actor`
(
    `ID`            int(11) NOT NULL AUTO_INCREMENT,
    `tv_id`         int(11) NULL DEFAULT NULL COMMENT '电视剧id',
    `tv_season_id`  int(11) NULL DEFAULT NULL COMMENT '电视剧季id',
    `tv_episode_id` int(11) NULL DEFAULT NULL COMMENT '电视剧集id',
    `library_id`    int(11) NULL DEFAULT NULL,
    `actor_id`      int(11) NULL DEFAULT NULL COMMENT '演员id',
    `role`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色',
    `sort`          int(11) NULL DEFAULT NULL,
    `create_time`   datetime NULL DEFAULT NULL,
    `update_time`   datetime NULL DEFAULT NULL,
    PRIMARY KEY (`ID`) USING BTREE,
    INDEX           `idx_tvid`(`tv_id`) USING BTREE,
    INDEX           `idx_tvseason`(`tv_season_id`) USING BTREE,
    INDEX           `idx_tvepisode`(`tv_episode_id`) USING BTREE,
    INDEX           `idx_actorid`(`actor_id`) USING BTREE,
    INDEX           `idx_actoridtvid`(`tv_id`, `actor_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16394 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电视剧演员关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tv_episode
-- ----------------------------
DROP TABLE IF EXISTS `tv_episode`;
CREATE TABLE `tv_episode`  (
                               `id`                   int(11) NOT NULL AUTO_INCREMENT,
                               `library_id`           int(11) NULL DEFAULT NULL COMMENT '库id',
                               `tv_id`                int(11) NULL DEFAULT NULL COMMENT '电视剧id',
                               `season_id`            int(11) NULL DEFAULT NULL COMMENT '电视剧季id',
                               `title`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '影片标题',
                               `original_title`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始标题',
                               `year`                 varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '年份',
                               `rate`                 decimal(11, 5) NULL DEFAULT NULL COMMENT '评分',
                               `outline`              varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
                               `plot`                 varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
                               `tagline`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `runtime`              int(11) NULL DEFAULT NULL COMMENT '时长',
                               `tvdb_season_id`       int(11) NULL DEFAULT NULL COMMENT 'tvdb season id',
                               `premiered`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '首映',
                               `matched_id`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '匹配的id',
                               `number`               int(11) NULL DEFAULT NULL COMMENT '编号',
                               `release`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发行',
                               `file_path`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件所在文件夹',
                               `file_name`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
                               `file_size`            bigint(20) NULL DEFAULT NULL COMMENT '文件大小',
                               `poster_version`       int(11) NULL DEFAULT 1 COMMENT '海报版本',
                               `background_version`   int(11) NULL DEFAULT 1 COMMENT '背景版本',
                               `parent_file_path`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父文件夹',
                               `new_parent_file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新的父文件夹',
                               `original_file_name`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件名称',
                               `original_file_path`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件路径',
                               `create_time`          datetime NULL DEFAULT NULL,
                               `update_time`          datetime NULL DEFAULT NULL,
                               PRIMARY KEY (`id`) USING BTREE,
                               UNIQUE INDEX `uni_season_number`(`season_id`, `number`) USING BTREE,
                               INDEX                  `idx_ot`(`original_title`) USING BTREE,
                               INDEX                  `idx_title`(`title`) USING BTREE,
                               INDEX                  `idx_ofn`(`original_file_name`) USING BTREE,
                               INDEX                  `idx_year`(`year`) USING BTREE,
                               INDEX                  `idx_libraryid`(`library_id`) USING BTREE,
                               INDEX                  `idx_tvseaon`(`library_id`, `tv_id`, `season_id`) USING BTREE,
                               INDEX                  `idx_ts`(`tv_id`, `season_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14793 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电视剧集对象' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tv_genre
-- ----------------------------
DROP TABLE IF EXISTS `tv_genre`;
CREATE TABLE `tv_genre`
(
    `ID`          int(11) NOT NULL AUTO_INCREMENT,
    `tv_id`       int(11) NULL DEFAULT NULL,
    `genre_id`    int(11) NULL DEFAULT NULL,
    `type`        int(11) NOT NULL,
    `source_type` int(11) NULL DEFAULT NULL,
    PRIMARY KEY (`ID`) USING BTREE,
    UNIQUE INDEX `uni_tvid_genreid`(`tv_id`, `genre_id`) USING BTREE,
    INDEX         `idx_tvid`(`tv_id`) USING BTREE,
    INDEX         `idx_genreid`(`genre_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 695 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tv_producer
-- ----------------------------
DROP TABLE IF EXISTS `tv_producer`;
CREATE TABLE `tv_producer`
(
    `ID`            int(11) NOT NULL AUTO_INCREMENT,
    `tv_id`         int(11) NULL DEFAULT NULL COMMENT '电视剧id',
    `tv_season_id`  int(11) NULL DEFAULT NULL COMMENT '电视剧季id',
    `tv_episode_id` int(11) NULL DEFAULT NULL COMMENT '电视剧集id',
    `producer_id`   int(11) NULL DEFAULT NULL,
    `role`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `type`          int(11) NULL DEFAULT NULL,
    `source_type`   int(11) NULL DEFAULT NULL,
    `tmdb_id`       int(11) NULL DEFAULT NULL,
    `sort`          int(11) NULL DEFAULT NULL,
    `create_time`   datetime NULL DEFAULT NULL,
    `update_time`   datetime NULL DEFAULT NULL,
    PRIMARY KEY (`ID`) USING BTREE,
    INDEX           `idx_tvid`(`tv_id`) USING BTREE,
    INDEX           `idx_producerid`(`producer_id`) USING BTREE,
    INDEX           `idx_tvpid`(`tv_id`, `producer_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27703 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电视剧制作人关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tv_season
-- ----------------------------
DROP TABLE IF EXISTS `tv_season`;
CREATE TABLE `tv_season`  (
                              `id`                   int(11) NOT NULL AUTO_INCREMENT,
                              `library_id`           int(11) NULL DEFAULT NULL COMMENT '库id',
                              `tv_id`                int(11) NULL DEFAULT NULL COMMENT '电视剧id',
                              `title`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '影片标题',
                              `original_title`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始标题',
                              `year`                 varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '年份',
                              `rate`                 decimal(11, 5) NULL DEFAULT NULL COMMENT '评分',
                              `outline`              varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
                              `plot`                 varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简介',
                              `tagline`              varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                              `matched_id`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '匹配的id',
                              `runtime`              int(11) NULL DEFAULT NULL COMMENT '时长',
                              `tvdb_season_id`       int(11) NULL DEFAULT NULL COMMENT 'tvdb season id',
                              `premiered`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '首映',
                              `number`               int(11) NULL DEFAULT NULL COMMENT '编号',
                              `release`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发行',
                              `file_path`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件所在文件夹',
                              `file_name`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
                              `file_size`            bigint(20) NULL DEFAULT NULL COMMENT '文件大小',
                              `parent_file_path`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父文件夹',
                              `new_parent_file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新的父文件夹',
                              `ORIGINAL_FILE_NAME`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件名称',
                              `original_file_path`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件路径',
                              `create_time`          datetime NULL DEFAULT NULL,
                              `update_time`          datetime NULL DEFAULT NULL,
                              PRIMARY KEY (`id`) USING BTREE,
                              UNIQUE INDEX `uni_tvid_number`(`tv_id`, `number`) USING BTREE,
                              INDEX                  `MOVIE_ORIGINAL_TITLE_INDEX`(`original_title`) USING BTREE,
                              INDEX                  `MOVIE_TITLE_INDEX`(`title`) USING BTREE,
                              INDEX                  `MOVIE_ORIGINAL_FILE_NAME_INDEX`(`ORIGINAL_FILE_NAME`) USING BTREE,
                              INDEX                  `idx_year`(`year`) USING BTREE,
                              INDEX                  `idx_libraryid`(`library_id`) USING BTREE,
                              INDEX                  `idx_lt`(`library_id`, `tv_id`) USING BTREE,
                              INDEX                  `idx_tvid`(`tv_id`) USING BTREE,
                              INDEX                  `idx_filepath`(`file_path`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1530 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电视剧季对象' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tv_studio
-- ----------------------------
DROP TABLE IF EXISTS `tv_studio`;
CREATE TABLE `tv_studio`
(
    `ID`          int(11) NOT NULL AUTO_INCREMENT,
    `tv_id`       int(11) NULL DEFAULT NULL,
    `studio_id`   int(11) NULL DEFAULT NULL,
    `type`        int(11) NULL DEFAULT NULL,
    `source_type` int(11) NULL DEFAULT NULL,
    PRIMARY KEY (`ID`) USING BTREE,
    UNIQUE INDEX `uni_tvid_studioid`(`tv_id`, `studio_id`) USING BTREE,
    INDEX         `idx_tvid`(`tv_id`) USING BTREE,
    INDEX         `idx_sid`(`studio_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 545 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tv_tag
-- ----------------------------
DROP TABLE IF EXISTS `tv_tag`;
CREATE TABLE `tv_tag`
(
    `ID`          int(11) NOT NULL AUTO_INCREMENT,
    `tv_id`       int(11) NULL DEFAULT NULL,
    `tag_id`      int(11) NULL DEFAULT NULL,
    `type`        int(11) NOT NULL,
    `source_type` int(11) NULL DEFAULT NULL,
    PRIMARY KEY (`ID`) USING BTREE,
    UNIQUE INDEX `uni_tv_id_tag_id`(`tv_id`, `tag_id`) USING BTREE,
    INDEX         `idx_tvid`(`tv_id`) USING BTREE,
    INDEX         `idx_tagid`(`tag_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2028 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
                         `id`             int(11) NOT NULL AUTO_INCREMENT,
                         `username`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
                         `password`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
                         `show_nsfw_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '显示nsfw的密码',
                         `code`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登录code',
                         `email`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
                         `type`           int(11) NULL DEFAULT NULL COMMENT '类型 1 超级管理员',
                         `create_time`    datetime NULL DEFAULT NULL COMMENT '创建时间',
                         `update_time`    datetime NULL DEFAULT NULL COMMENT '修改时间',
                         PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for user_config
-- ----------------------------
DROP TABLE IF EXISTS `user_config`;
CREATE TABLE `user_config`
(
    `id`                  int(11) NOT NULL AUTO_INCREMENT,
    `user_id`             int(11) NULL DEFAULT NULL COMMENT '用户id',
    `library_sort_config` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '库排序',
    `create_time`         datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_time`         datetime NULL DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                 `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_entity
-- ----------------------------
DROP TABLE IF EXISTS `user_entity`;
CREATE TABLE `user_entity`  (
                                `id`               int(11) NOT NULL AUTO_INCREMENT,
                                `library_id`       int(11) NULL DEFAULT NULL COMMENT '库i',
                                `entity_id`        int(11) NULL DEFAULT NULL COMMENT '对象id',
                                `user_id`          int(11) NULL DEFAULT NULL COMMENT '用户id',
                                `view_count`       int(11) NULL DEFAULT 0 COMMENT '观看次数',
                                `type`             int(11) NULL DEFAULT NULL,
                                `viewed`           int(11) NULL DEFAULT 0 COMMENT '是否已阅',
                                `viewed_time`      datetime NULL DEFAULT NULL COMMENT '看完的时间点',
                                `view_config_json` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                `last_view_point`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一次看的点',
                                `viewed_percent`   decimal(11, 5) NULL DEFAULT NULL COMMENT '观看的百分比',
                                `last_view_time`   datetime NULL DEFAULT NULL COMMENT '上一次看的时间',
                                `remark`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
                                `rate`             decimal(11, 5) NULL DEFAULT 0.00000 COMMENT '评分',
                                `create_time`      datetime NULL DEFAULT NULL COMMENT '创建时间',
                                `update_time`      datetime NULL DEFAULT NULL COMMENT '修改时间',
                                PRIMARY KEY (`id`) USING BTREE,
                                UNIQUE INDEX `uni_leu`(`library_id`, `entity_id`, `user_id`, `type`) USING BTREE,
                                INDEX              `idx_library_id`(`library_id`) USING BTREE,
                                INDEX              `idx_entity_id`(`entity_id`) USING BTREE,
                                INDEX              `idx_user_id`(`user_id`) USING BTREE,
                                INDEX              `idx_type`(`type`) USING BTREE,
                                INDEX              `idx_lastview`(`last_view_time`) USING BTREE,
                                INDEX              `idx_userid_type`(`user_id`, `type`) USING BTREE,
                                INDEX              `idx_utu`(`user_id`, `type`, `update_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6911 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_favorite
-- ----------------------------
DROP TABLE IF EXISTS `user_favorite`;
CREATE TABLE `user_favorite`  (
                                  `id`          int(11) NOT NULL AUTO_INCREMENT,
                                  `library_id`  int(11) NULL DEFAULT NULL COMMENT '库i',
                                  `entity_id`   int(11) NULL DEFAULT NULL COMMENT '对象id',
                                  `user_id`     int(11) NULL DEFAULT NULL COMMENT '用户id',
                                  `type`        int(11) NULL DEFAULT 0 COMMENT '1 影片  2 漫画 3 漫画page',
                                  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
                                  PRIMARY KEY (`id`) USING BTREE,
                                  UNIQUE INDEX `uni_leut`(`library_id`, `entity_id`, `user_id`, `type`) USING BTREE,
                                  INDEX         `idx_library_id`(`library_id`) USING BTREE,
                                  INDEX         `idx_entity_id`(`entity_id`) USING BTREE,
                                  INDEX         `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 49 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for video_info
-- ----------------------------
DROP TABLE IF EXISTS `video_info`;
CREATE TABLE `video_info`  (
                               `ID`                  int(11) NOT NULL AUTO_INCREMENT,
                               `movie_id`            int(11) NULL DEFAULT NULL COMMENT '影片id',
                               `movie_file_id`       int(11) NULL DEFAULT NULL COMMENT '影片文件id',
                               `tv_id`               int(11) NULL DEFAULT NULL COMMENT '电视剧id',
                               `tv_season_id`        int(11) NULL DEFAULT NULL COMMENT '电视剧季id',
                               `tv_episode_id`       int(11) NULL DEFAULT NULL COMMENT '电视剧剧集id',
                               `codec`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编码',
                               `aspect`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `width`               int(11) NULL DEFAULT NULL COMMENT '宽度',
                               `height`              int(11) NULL DEFAULT NULL COMMENT '高度',
                               `PIX_FMT`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `DURATION_IN_SECONDS` bigint(20) NULL DEFAULT NULL,
                               `DEFAULT_VALUE`       int(11) NULL DEFAULT NULL,
                               `STEREO_MODE`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `BITS_PER_RAW`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `FRAME_RATE`          float NULL DEFAULT NULL,
                               `BIT_RATE`            int(11) NULL DEFAULT NULL,
                               `ARTIST`              varchar(3000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `GENRE`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `COMMENT`             varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `DATE`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `TITLE`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                               `INDEX`               int(11) NULL DEFAULT NULL,
                               `create_time`         datetime NULL DEFAULT NULL,
                               `update_time`         datetime NULL DEFAULT NULL,
                               PRIMARY KEY (`ID`) USING BTREE,
                               INDEX                 `idx_movieid`(`movie_id`) USING BTREE,
                               INDEX                 `idx_moviefileid`(`movie_file_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32278 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for view_log
-- ----------------------------
DROP TABLE IF EXISTS `view_log`;
CREATE TABLE `view_log`  (
                             `id`            int(11) NOT NULL AUTO_INCREMENT,
                             `library_id`    int(11) NOT NULL COMMENT '库i',
                             `cartoon_id`    int(11) NULL DEFAULT NULL COMMENT '漫画id',
                             `movie_id`      int(11) NULL DEFAULT NULL COMMENT '电影id',
                             `movie_file_id` int(11) NULL DEFAULT NULL COMMENT '影片文件id',
                             `tv_id`         int(11) NULL DEFAULT NULL COMMENT '电视剧id',
                             `tv_season_id`  int(11) NULL DEFAULT NULL COMMENT '电视剧季id',
                             `tv_episode_id` int(11) NULL DEFAULT NULL COMMENT '电视剧集id',
                             `entity_id`     int(11) NULL DEFAULT NULL COMMENT '对象id',
                             `user_id`       int(11) NOT NULL COMMENT '用户id',
                             `start_time`    datetime NOT NULL COMMENT '观看时间',
                             `end_time`      datetime NOT NULL COMMENT '结束时间',
                             `platform`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '平台',
                             `os`            varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '系统',
                             `device_name`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '播放器',
                             `create_time`   datetime NOT NULL COMMENT '创建时间',
                             `update_time`   datetime NULL DEFAULT NULL COMMENT '修改时间',
                             PRIMARY KEY (`id`) USING BTREE,
                             INDEX           `idx_library_id`(`library_id`) USING BTREE,
                             INDEX           `idx_entity_id`(`entity_id`) USING BTREE,
                             INDEX           `idx_user_id`(`user_id`) USING BTREE,
                             INDEX           `uni_leu`(`library_id`, `entity_id`, `user_id`) USING BTREE,
                             INDEX           `uni_moviefileid_userid`(`movie_file_id`, `user_id`) USING BTREE,
                             INDEX           `uni_cartoonid_userid`(`cartoon_id`, `user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2540 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
