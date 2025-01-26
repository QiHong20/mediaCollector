//package com.qihong.service.api;
//
//import com.qihong.common.Handler;
//import com.qihong.model.enums.MovieScraperTypeEnum;
//import com.qihong.model.vo.search.javlibrary.JavLibrarySearchVo;
//import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
//import com.qihong.utils.HttpClientUtil;
//import lombok.extern.slf4j.Slf4j;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
//public class JavLibraryApi {
//
//    /**
//     * 通过关键字搜索影片
//     *
//     * @param id 识别码
//     * @return
//     */
//    public static XXXSearchVo searchMovie(String id) {
//        XXXSearchVo XXXSearchVo = new JavLibrarySearchVo();
//        XXXSearchVo.setQuery(id);
//        String videoDetailPage = JavLibraryVideoMetaUtils.getVideoDetailPage(id);
//        List<String> actors = JavLibraryVideoMetaUtils.getActors(videoDetailPage);
//        XXXSearchVo.setActors(actors);
//        String director = JavLibraryVideoMetaUtils.getDirector(videoDetailPage);
//        XXXSearchVo.setDirector(director);
//        //TODO 演员和导演
//        String premiered = JavLibraryVideoMetaUtils.getPremiered(videoDetailPage);
//        XXXSearchVo.setReleaseDate(premiered);
//        String runtime = JavLibraryVideoMetaUtils.getRuntime(videoDetailPage);
//        XXXSearchVo.setRuntime(runtime);
//        String studio = JavLibraryVideoMetaUtils.getStudio(videoDetailPage);
//        XXXSearchVo.setStudio(studio);
//        List<String> tags = JavLibraryVideoMetaUtils.getTags(videoDetailPage);
//        XXXSearchVo.setTags(tags);
//        List<String> thumbs = JavLibraryVideoMetaUtils.getThumbs(videoDetailPage);
//        XXXSearchVo.setThumbs(thumbs);
//        String videoId = JavLibraryVideoMetaUtils.getVideoId(videoDetailPage);
//        XXXSearchVo.setId(videoId);
//        String videoTitle = JavLibraryVideoMetaUtils.getVideoTitle(videoDetailPage);
//        XXXSearchVo.setTitle(videoTitle);
//        XXXSearchVo.setOriginalTitle(videoTitle);
//        String jacketImg = JavLibraryVideoMetaUtils.getJacketImg(videoDetailPage);
//        XXXSearchVo.setJacketImgPath(jacketImg);
//        XXXSearchVo.setScraperType(MovieScraperTypeEnum.JAVLIBRARY);
//        return XXXSearchVo;
//    }
//
//    /**
//     * @param id
//     * @param handler 回调函数
//     * @return
//     */
//    public static void searchMovie(String id, Handler handler) {
//        XXXSearchVo XXXSearchVo = searchMovie(id);
//        handler.handle(XXXSearchVo);
//    }
//
//
//    @Slf4j
//    public static class JavLibraryVideoMetaUtils {
//        private static final Pattern getJacketImgPattern = Pattern.compile("<img id=\"video_jacket_img\" src=\"(.*?)\".*?>", Pattern.DOTALL);
//        private static final Pattern getThumbsPattern = Pattern.compile("<div class=\"previewthumbs\".*?</a>.*?(<img .*?)</div>", Pattern.DOTALL);
//        private static final Pattern thumbPatter = Pattern.compile("<img src=\"(.*?)\".*?>", Pattern.DOTALL);
//        private static final Pattern getActorPatter = Pattern.compile("<span class=\"star\">.*?<a.+?tag.+?>(.+?)</a>.*?</span>", Pattern.DOTALL);
//        private static final Pattern getStudioPatter = Pattern.compile("<div id=\"video_maker\" class=\"item\">.+?<a.*?>(.+?)</a>.*?</div>", Pattern.DOTALL);
//        private static final Pattern getRuntimePattern = Pattern.compile("<div id=\"video_length\" class=\"item\">.+?<span.*?>(\\d+?)(分钟)?</span>.*?</div>", Pattern.DOTALL);
//        private static final Pattern getVideoTitlePattern = Pattern.compile("<div id=\"video_title\">.+?>.+?>(.+?)</a>", Pattern.DOTALL);
//        private static final Pattern getDirectorPattern = Pattern.compile("<div id=\"video_director\" class=\"item\">.+?<a.*?>(.+?)</a>.*?</div>", Pattern.DOTALL);
//        private static final Pattern getvideoIdPattern = Pattern.compile("<div id=\"video_id\" class=\"item\">.+?<td class=\"text\">(.+?)</td>.*?</div>", Pattern.DOTALL);
//        private static final Pattern getPremieredPattern = Pattern.compile("<div id=\"video_date\" class=\"item\">.+?<td class=\"text\">(.+?)</td>.*?</div>", Pattern.DOTALL);
//        private static final Pattern getTagsPattern = Pattern.compile("<.*?category tag.*?>(.+?)</a>");
//
//        public static List<String> getThumbs(String page) {
//
//            Matcher matcher = getThumbsPattern.matcher(page);
//            List<String> thumbs = new ArrayList<>();
//            while (matcher.find()) {
//                String thumbCollection = matcher.group(1);
//                Matcher thumbMatcher = thumbPatter.matcher(thumbCollection);
//                while (thumbMatcher.find()) {
//                    String thumb = thumbMatcher.group(1);
//                    thumbs.add(thumb);
//                    log.info("发现一个thumb:{}", thumb);
//                }
//
//            }
//            return thumbs;
//        }
//
//        /**
//         * 获取护套封面地址
//         *
//         * @param page
//         * @return
//         */
//        public static String getJacketImg(String page) {
//
//            Matcher matcher = getJacketImgPattern.matcher(page);
//            String jacketImg = "";
//            while (matcher.find()) {
//                jacketImg = matcher.group(1);
//                log.info("护套图片:{}", jacketImg);
//            }
//            if (jacketImg.startsWith("//")) {
//                jacketImg = "http:" + jacketImg;
//            }
//            return jacketImg;
//        }
//
//        public static List<String> getActors(String page) {
//
////        Pattern compile = Pattern.compile("<span class=\"star\">(.+?)</span>",Pattern.DOTALL);
//            Matcher matcher = getActorPatter.matcher(page);
//            List<String> actors = new ArrayList<>();
//            while (matcher.find()) {
//                String actor = matcher.group(1);
//                actors.add(actor);
//                log.info("发现一个actor:{}", actor);
//            }
//            return actors;
//        }
//
//        public static String getRuntime(String page) {
//
//            Matcher matcher = getRuntimePattern.matcher(page);
//            String runtime = "";
//            while (matcher.find()) {
//                runtime = matcher.group(1);
//                log.info("时长:{}", runtime);
//            }
//            return runtime;
//        }
//
//        public static String getVideoTitle(String page) {
//
//            Matcher matcher = getVideoTitlePattern.matcher(page);
//            String title = "";
//            while (matcher.find()) {
//                title = matcher.group(1);
//                log.info("title:{}", title);
//            }
//            title = title.replaceAll("[\\\\|\\*|\\/|\\:|\\?|\"|<|>]", "");
//            return title.trim();
//        }
//
//        public static String getStudio(String page) {
//
//            Matcher matcher = getStudioPatter.matcher(page);
//            String studio = "";
//            while (matcher.find()) {
//                studio = matcher.group(1);
//                log.info("制作商:{}", studio);
//            }
//            return studio;
//        }
//
//        public static String getDirector(String page) {
//
//            Matcher matcher = getDirectorPattern.matcher(page);
//            String director = "";
//            while (matcher.find()) {
//                director = matcher.group(1);
//                log.info("导演:{}", director);
//            }
//            return director;
//        }
//
//        public static String getVideoId(String page) {
//
//            Matcher matcher = getvideoIdPattern.matcher(page);
//            String videoId = "";
//            while (matcher.find()) {
//                videoId = matcher.group(1);
//                log.info("番号:{}", videoId);
//            }
//            return videoId;
//        }
//
//        public static String getPremiered(String page) {
//
//            Matcher matcher = getPremieredPattern.matcher(page);
//            String videoDate = "";
//            while (matcher.find()) {
//                videoDate = matcher.group(1);
//                log.info("发布时间:{}", videoDate);
//            }
//            return videoDate;
//        }
//
//        public static List<String> getTags(String page) {
//
//            Matcher matcher = getTagsPattern.matcher(page);
//            List<String> tags = new ArrayList<>();
//            while (matcher.find()) {
//                String tag = matcher.group(1);
//                tags.add(tag);
//                log.info("发现一个tag:{}", tag);
//            }
//            return tags;
//        }
//
//        public static String getVideoDetailPage(String videoId) {
//            String page = HttpClientUtil.get("http://www.javlibrary.com/cn/vl_searchbyid.php?keyword=" + videoId);
//            return page;
//        }
//    }
//}
