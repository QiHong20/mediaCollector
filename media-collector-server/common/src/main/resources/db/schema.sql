-- auto-generated definition
CREATE TABLE IF NOT EXISTS MOVIE
(
    id                 INT auto_increment,
    type               INT,
    TITLE              VARCHAR,
    ORIGINAL_TITLE     VARCHAR,
    SORT_TITLE         VARCHAR,
    EP_BOOK_MARK       VARCHAR,
    YEAR               VARCHAR default 0,
    USER_RATING        VARCHAR,
    TOP250             INT,
    OUTLINE            VARCHAR,
    PLOT               VARCHAR,
    TAGLINE            VARCHAR,
    RUNTIME            INT,
    MPAA               VARCHAR,
    CERTIFICATION      VARCHAR,
    VIDEO_ID           VARCHAR,
    TMDBID             INT,
    STATUS             VARCHAR,
    CODE               VARCHAR,
    PREMIERED          VARCHAR,
    RELEASE            VARCHAR,
    WATCHED            BOOL,
    PLAY_COUNT         INT,
    LAST_PLAYED        VARCHAR,
    TRAILER            VARCHAR,
    LANGUAGES          VARCHAR,
    DATE_ADDED         VARCHAR,
    SOURCE             VARCHAR,
    EDITION            VARCHAR,
    file_path          varchar,
    file_name          varchar,
    file_size          LONG,
    md5                varchar,
    poster_path        varchar,
    backdrop_path      varchar,
    matched            int,
    original_file_name varchar,
    constraint MOVIE_PK
        primary key (ID)
);

CREATE TABLE IF NOT EXISTS VIDEO_INFO
(
    id                  INT auto_increment,
    movie_id            INT,
    codec               varchar,
    aspect              varchar,
    width               INT,
    height              INT,
    pix_fmt             varchar,
    duration_in_seconds LONG,
    default_value       int,
    stereo_mode         varchar,
    bits_per_raw
    varchar,
    frame_rate
    float,
    bit_rate
    INT,
    index
    INT,
    artist
    varchar,
    genre
    varchar,
    comment
    varchar,
    date
    varchar,
    title
    varchar,
    constraint
    VIDEO_INFO_PK
        primary key (ID)
);

CREATE TABLE IF NOT EXISTS AUDIO_INFO
(
    id
    INT
    auto_increment,
    movie_id
    INT,
    codec
    varchar,
    language
    varchar,
    channels
    INT,
    bit_rate
    INT,
    index
    INT,
    constraint
    AUDIO_INFO_PK
    primary
    key
(
    ID
)
    );
CREATE TABLE IF NOT EXISTS SUBTITLE_INFO
(
    id            INT auto_increment,
    index         INT,
    movie_id      INT,
    language      varchar,
    source        INT,
    movie_file_id INT,
    format        varchar,
    constraint SUBTITLE_INFO_PK
        primary key (ID)
);

CREATE TABLE IF NOT EXISTS MOVIE_ACTOR
(
    id       INT auto_increment,
    movie_id INT,
    name     varchar,
    role     varchar,
    thumb    varchar,
    profile  varchar,
    type     varchar,
    constraint MOVIE_ACTOR_PK
        primary key (ID)
--     ,castId       varchar,
--     character    varchar,
--     creditId     varchar,
--     gender       INT,
--     tmdbCreditId INT,
--     "order"      INT,
--     profilePath  varchar
);

CREATE TABLE IF NOT EXISTS MOVIE_TAG
(
    id       INT auto_increment,
    movie_id INT,
    tag      varchar,
    constraint MOVIE_TAG_PK
        primary key (ID)
);

CREATE TABLE IF NOT EXISTS MOVIE_GENRE
(
    id       INT auto_increment,
    movie_id INT,
    genre    varchar,
    constraint MOVIE_GENRE_PK
        primary key (ID)
);

CREATE TABLE IF NOT EXISTS MOVIE_STUDIO
(
    id       INT auto_increment,
    movie_id INT,
    studio   varchar,
    constraint MOVIE_STUDIO_PK
        primary key (ID)
);
CREATE TABLE IF NOT EXISTS MOVIE_PRODUCER
(
    id       INT auto_increment,
    movie_id INT,
    name     varchar,
    role     varchar,
    thumb    varchar,
    constraint MOVIE_PRODUCER_PK
        primary key (ID)
);
CREATE TABLE IF NOT EXISTS MOVIE_FILE
(
    id         INT auto_increment,
    movie_id   INT,
    type       INT,
    file_path  varchar,
    height     INT,
    width      INT,
    encode     varchar,
    runtime    LONG,
    source     INT, -- 来源 本地或者网络url
    downloaded INT,
    file_size  LONG,
    constraint MOVIE_FILE_PK
        primary key (ID)
);
CREATE TABLE IF NOT EXISTS MOVIE_PREVIEW
(
    id          INT auto_increment,
    movie_id    INT,
    type        INT,
    file_path   varchar,
    create_time VARCHAR,
    file_size   LONG,
    constraint MOVIE_PREVIEW_PK
        primary key (ID)
);

CREATE TABLE IF NOT EXISTS CARTOON
(
    id                   INT auto_increment,
    spider_id            int,
    title                varchar,
    file_path            varchar,
    author               varchar,
    create_time          VARCHAR,
    source               int,
    downloaded           int,
    source_url           varchar,
    url                  varchar,
    shared_resource_user varchar,
    shared_resource_id   int,
    constraint CARTOON_PK
        primary key (ID)
);


CREATE TABLE IF NOT EXISTS CARTOON_PAGE
(
    id         INT auto_increment,
    cartoon_id INT,
    file_path  varchar,
    url        varchar,
    file_size  long,
    width      int,
    height     int,
    downloaded int,
    sort       double,
    constraint CARTOON_PAGE_PK
        primary key (ID)
);
CREATE TABLE IF NOT EXISTS CARTOON_PREVIEW_TEMP
(
    id              INT auto_increment,
    cartoon_id      INT,
    cartoon_page_id INT,
    file_path       varchar,
    create_time     VARCHAR,
    file_size       long,
    width           int,
    height          int,
    downloaded      int,
    double          int,
    constraint CARTOON_PREVIEW_TEMP_PK
        primary key (ID)
);

CREATE TABLE IF NOT EXISTS CARTOON_SPIDER
(
    id                    INT auto_increment,
    title                 varchar,
    cartoon_site          varchar,
    item_pattern          varchar,
    next_pattern          varchar,
    image_content_pattern VARCHAR,
    image_next_pattern    VARCHAR,
    image_except_pattern  VARCHAR,
    data_save_file_path   VARCHAR,
    cartoon_site_type     int,
    constraint CARTOON_SPIDER_PK
        primary key (ID)
);

comment on table MOVIE is '电影主表';

comment on column MOVIE.TITLE is '标题';

comment on column MOVIE.ORIGINAL_TITLE is '原名';

comment on column MOVIE.SORT_TITLE is '排序名';

comment on column MOVIE.YEAR is '发行年份';

comment on column MOVIE.OUTLINE is '简介';

comment on column MOVIE.PLOT is '简介';

comment on column MOVIE.TAGLINE is '标签行;副标题';

comment on column MOVIE.RUNTIME is '影片时长；分钟数';

comment on column MOVIE.MPAA is '分级';

comment on column MOVIE.VIDEO_ID is '视频id';

comment on column MOVIE.TMDBID is 'tmbid';

comment on column MOVIE.STATUS is '播放状态';

comment on column MOVIE.PREMIERED is '首映时间 yyyy-MM-dd';

comment on column MOVIE.RELEASE is '发行日期';

comment on column MOVIE.PLAY_COUNT is '播放次数';

comment on column MOVIE.LAST_PLAYED is '最后一次播放时间';

comment on column MOVIE.TRAILER is '预告片';

comment on column MOVIE.DATE_ADDED is '添加日期';

comment on column MOVIE.MATCHED is '是否匹配过';

comment on column MOVIE.ORIGINAL_FILE_NAME is '原始文件名';

create index IF NOT EXISTS MOVIE_ORIGINAL_TITLE_INDEX
    on MOVIE (ORIGINAL_TITLE);

create index IF NOT EXISTS MOVIE_TITLE_INDEX
    on MOVIE (TITLE);

create index IF NOT EXISTS MOVIE_TYPE_INDEX
    on MOVIE (TYPE);

create index IF NOT EXISTS MOVIE_ORIGINAL_FILE_NAME_INDEX
    on MOVIE (ORIGINAL_FILE_NAME);

create index IF NOT EXISTS MOVIE_ACTOR_NAME_INDEX
    on MOVIE_ACTOR (NAME);

create index IF NOT EXISTS MOVIE_ACTOR_MOVIE_ID_INDEX
    on MOVIE_ACTOR (MOVIE_ID);

create index IF NOT EXISTS MOVIE_PRODUCER_MOVIE_ID_INDEX
    on MOVIE_PRODUCER (MOVIE_ID);

create index IF NOT EXISTS MOVIE_PRODUCER_NAME_INDEX
    on MOVIE_PRODUCER (NAME);

create index IF NOT EXISTS MOVIE_STUDIO_MOVIE_ID_INDEX
    on MOVIE_STUDIO (MOVIE_ID);

create index IF NOT EXISTS MOVIE_STUDIO_STUDIO_INDEX
    on MOVIE_STUDIO (STUDIO);

create index IF NOT EXISTS MOVIE_TAG_TAG_INDEX
    on MOVIE_TAG (TAG);

create index IF NOT EXISTS MOVIE_TAG_MOVIE_ID_INDEX
    on MOVIE_TAG (MOVIE_ID);

create index IF NOT EXISTS MOVIE_GENRE_MOVIE_ID_INDEX
    on MOVIE_GENRE (MOVIE_ID);

create index IF NOT EXISTS MOVIE_GENRE_GENRE_INDEX
    on MOVIE_GENRE (GENRE);

create index IF NOT EXISTS CARTOON_PAGE_CARTOON_ID_INDEX
    on CARTOON_PAGE (CARTOON_ID);

create index IF NOT EXISTS CARTOON_SPIDER_ID_INDEX
    on CARTOON (SPIDER_ID);

