package com.qihong.service.api.tvdb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;


@Data
public class TvDbSearchResponseVO {

    private List<TvdbSearchResultItem> results;

    @Data
    public static class TvdbSearchResultItem {

        private List<Hits> hits;
        private Integer nbHits;
        private Integer page;
        private Integer nbPages;
        private Integer hitsPerPage;
        private Facets facets;
        private Facets_stats facets_stats;
        private Boolean exhaustiveFacetsCount;
        private Boolean exhaustiveNbHits;
        private Boolean exhaustiveTypo;
        private Exhaustive exhaustive;
        private String query;
        private String params;
        private String index;
        private RenderingContent renderingContent;
        private Integer processingTimeMS;
        private ProcessingTimingsMS processingTimingsMS;

        public static class RenderingContent {

        }

        @Data
        public static class ProcessingTimingsMS {

            private AfterFetch afterFetch;
            private Fetch fetch;
            private Integer total;

            @Data
            public static class AfterFetch {

                private Integer total;

            }

            @Data
            public static class Fetch {

                private Integer total;


            }


        }

        @Data
        public static class Exhaustive {

            private Boolean facetsCount;
            private Boolean nbHits;
            private Boolean typo;


        }

        @Data
        public static class Facets_stats {

            private Year year;

            @Data
            public static class Year {

                private Integer min;
                private Integer max;
                private Integer avg;
                private long sum;


            }


        }

        @Data
        public static class Facets {

            private Type type;
            private Map<String, Integer> year;
            private Status status;
            private Network network;

            @Data
            public static class Network {

                @JsonProperty("Fuji TV")
                private Integer FujiTV;
                private Integer NHK;
                private Integer TBS;
                @JsonProperty("Nippon TV")
                private Integer NipponTV;
                @JsonProperty("TV Asahi")
                private Integer TVAsahi;
                @JsonProperty("TV Tokyo")
                private Integer TVTokyo;
                @JsonProperty("Tokyo MX")
                private Integer TokyoMX;
                @JsonProperty("AT-X")
                private Integer ATX;
                @JsonProperty("Amazon Prime Video")
                private Integer AmazonPrimeVideo;
                private Integer Animax;


            }

            @Data
            public static class Type {

                private Integer movie;
                private Integer series;

            }

            @Data
            public static class Status {

                private Integer Released;
                private Integer Ended;
                private Integer Continuing;
                private Integer Upcoming;


            }


            @Data
            public static class Year {

                private Integer min;
                private Integer max;
                private Integer avg;
                private long sum;


            }


        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Hits {

            private Integer id;
            private String type;
            private String name;
            private String url;
            private String image;
            private Boolean imageIsFallback;
            private String poster;
            private String banner;
            private String slug;
            private String status;
            private String network;
            private Date first_air_date;
            private String uuid;
            private Integer release_year;
            private Integer follower_count;
            private List<String> aliases;
            private Translations translations;
            private Overviews overviews;
            private Boolean is_tvdb_searchable;
            private Boolean is_tvt_searchable;
            private List<Remote_ids> remote_ids;
            private String thumbnail;
            private String country;
            private String year;
            private String primary_type;
            private String director;
            private String extended_title;
            private List<String> genres;
            private String image_url;
            private String overview;
            private String primary_language;
            private String tvdb_id;
            private Date objectID;


            @Data
            public static class Overviews {
                private String eng;
                private String fra;
                private String kor;
                private String spa;
                private String tur;
                private String zho;
                private String jpn;
            }

            @Data
            public static class Remote_ids {

                private Id id;

            }

            @Data
            public static class Id {

                private String value;
                private String matchLevel;
                private List<String> matchedWords;
            }

            @Data
            public static class Name {

                private String value;
                private String matchLevel;
                private List<String> matchedWords;
            }

            @Data
            public static class Translations {

                private String eng;
                private String fra;
                private String kor;
                private String spa;
                private String tur;
                private String zho;
                private String jpn;
            }


        }
    }

}
