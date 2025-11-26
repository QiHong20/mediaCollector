package com.qihong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.*;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 第三方文件系统服务类
 * /
 * ----库名称
 * --------资源名称
 * ------------资源文件
 * <p>
 * movie类型
 * /库名称
 * ----全部
 * --------影片名称
 * ------------资源文件
 * ----演员
 * --------演员名称
 * ------------影片名称
 * ----------------资源文件
 */
@Slf4j
@Service
public class ThirdFileSystemService {

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private IMovieFileService movieFileService;


    @Autowired
    private ICartoonService cartoonService;


    @Autowired
    private ICartoonPageService cartoonPageService;


    @Autowired
    private IActorService actorService;

    @Autowired
    private IMovieActorService movieActorService;

    @Autowired
    private ITagService tagService;
    @Autowired
    private IGenreService genreService;

    @Autowired
    private IAuthorService authorService;

    public ThirdFileResource getResource(String filePath) {
        if (StringUtils.equalsIgnoreCase(filePath, "/")) {
            return ThirdFileResource.directory(filePath);
        }

        String[] pathArr = filePath.split("/");
        //库名称
        String libraryName = pathArr[1];
        if (this.isNotLegal(libraryName) || this.isNotLegal(pathArr[pathArr.length - 1])) {
            return null;
        }
        Library library = libraryService.getByName(libraryName);
        if (library == null) {
            log.error("未找到该库:{}", libraryName);
            return null;
        }

        if (pathArr.length < 3) {
            return ThirdFileResource.directory(filePath);
        }

        //类别
        String type = pathArr[2];
        //实体名称：演员、影片名称等

        switch (library.getTypeEnum()) {
            case TV -> {
                return this.getTvFile(type, pathArr, library);
            }
            case MOVIE -> {
                return this.getMovieFile(type, pathArr, library);
            }
            case CARTOON -> {
                return this.getCartoonFile(type, pathArr, library);
            }


            default -> {
                log.error("未找到文件:{}", filePath);
                throw new RuntimeException("未找到文件");
            }
        }

    }

    private boolean isNotLegal(String libraryName) {
        return StringUtils.equalsIgnoreCase(libraryName, ".git") || StringUtils.equalsIgnoreCase(libraryName, "HEAD") || StringUtils.equalsIgnoreCase(libraryName, "Desktop.ini") || StringUtils.equalsIgnoreCase(libraryName, "AutoRun.inf");
    }

    private ThirdFileResource getCartoonFile(String type, String[] pathArr, Library library) {

        //基准
        int cartoonNameBaseIndex = 3;

        switch (type) {
            case "全部" -> {
            }
            case "标签", "作者" -> {
                cartoonNameBaseIndex += 1;
            }
            default -> {
                log.error("未找到该类别:{}", type);
            }
        }
        if (pathArr.length - 1 < cartoonNameBaseIndex) {
            return ThirdFileResource.directory(StringUtils.join(pathArr, "/"));
        }
        String lastResourceName = pathArr[pathArr.length - 1];
        //漫画目录
        if (cartoonNameBaseIndex == pathArr.length - 1) {
            return CartoonDirectoryResource.directory(StringUtils.join(pathArr, "/"), lastResourceName, library);
        }

        String cartoonName = pathArr[cartoonNameBaseIndex];
        Cartoon cartoon = cartoonService.getByLibraryIdAndTitle(library.getId(), cartoonName);


        if (cartoon == null) {
            log.error("未找到文件:{}", cartoonName);
            throw new RuntimeException("未找到文件");
        }
        if (cartoon.getTypeEnum() == CartoonTypeEnum.MAIN) {
            //子漫画目录
            if (pathArr.length - 1 == cartoonNameBaseIndex + 1) {
                return SubCartoonDirectoryResource.directory(StringUtils.join(pathArr, "/"), cartoonName, lastResourceName, library);
            }
            //子漫画页面
            else if (pathArr.length - 1 == cartoonNameBaseIndex + 2) {

                String subCartoonName = pathArr[cartoonNameBaseIndex + 1];
                Cartoon childCartoon = cartoonService.getByParentIdAndEpisodeName(cartoon.getId(), StringUtils.remove(subCartoonName, FileUtils.getSuffixName(subCartoonName)));
                CartoonPage cartoonPage = cartoonPageService.getByCartoonIdAndFileName(childCartoon.getId(), lastResourceName);

                return CartoonPageResource.from(cartoonPage);
            }
//            if (childCartoon.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
//                return ThirdFileResource.from(pathArr, childCartoon);
//            }
        } else {
            //漫画页面
            if (pathArr.length - 1 == cartoonNameBaseIndex + 1) {
                CartoonPage cartoonPage = cartoonPageService.getByCartoonIdAndFileName(cartoon.getId(), lastResourceName);
                if (cartoonPage == null) {
                    return null;
                }
                return CartoonPageResource.from(cartoonPage);
            }
        }
        return null;
    }


    private ThirdFileResource getMovieFile(String type, String[] pathArr, Library library) {
        //基准
        int movieNameBaseIndex = 3;
        switch (type) {
            case "演员", "标签", "导演", "国家", "年代", "年份", "类型" -> {
                //全部前面的。所以路径长度加1
                movieNameBaseIndex += 1;
            }
            case "全部" -> {
            }
            default -> {
                log.error("未找到该类别:{}", type);
                return null;
            }
        }
        if (pathArr.length - 1 < movieNameBaseIndex) {
            return ThirdFileResource.directory(StringUtils.join(pathArr, '/'));
        }
        String movieName = pathArr[movieNameBaseIndex];

        String lastPathName = pathArr[pathArr.length - 1];

        //电影根目录
        if (pathArr.length - 1 == movieNameBaseIndex) {
            return MovieDirectoryResource.directory(StringUtils.join(pathArr, '/'), movieName, library);
        }
        //演员文件夹
        if (pathArr.length - 1 == movieNameBaseIndex + 1 && StringUtils.equalsIgnoreCase(lastPathName, ".actors")) {
            return MovieActorDirectoryResource.directory(StringUtils.join(pathArr, '/'), library, movieName);
        }
        String movieFileName = pathArr[movieNameBaseIndex + 1];

        //演员文件
        if (StringUtils.equalsIgnoreCase(movieFileName, ".actors")) {
            //获取演员
            String actorName = StringUtils.remove(pathArr[movieNameBaseIndex + 2], ".webp");
            actorName = StringUtils.remove(actorName, ".jpg");
            return MovieActorPosterResource.from(lastPathName, library, movieName, actorName);
        }
        //演员文件
        if (StringUtils.equalsIgnoreCase(movieFileName, "Extras")) {
            if ((pathArr.length - 1 == (movieNameBaseIndex + 1))) {
                return MovieExtrasDirectoryResource.directory(StringUtils.join(pathArr, '/'), library, movieName);
            } else {
                return MovieExtraFileResource.from(library, movieName, lastPathName);
            }
        }
        return this.getMovieFileFile(library, pathArr, movieName, movieFileName);

    }

    private ThirdFileResource getTvFile(String type, String[] pathArr, Library library) {
        int tvNameBaseIndex = 3;
        switch (type) {
            case "演员", "标签", "导演", "国家", "年代", "年份", "类型" -> {
                tvNameBaseIndex += 1;
            }
            case "全部" -> {

            }
            default -> {
                log.error("未找到该类别:{}", type);
                return null;
            }

        }
        //类别
        if (pathArr.length - 1 < tvNameBaseIndex) {
            return ThirdFileResource.directory(StringUtils.join(pathArr, '/'));
        }

        String tvName = pathArr[tvNameBaseIndex];
        //电视剧根目录
        if (pathArr.length - 1 == tvNameBaseIndex) {
            return TvDirectoryResource.directory(StringUtils.join(pathArr, '/'), tvName, library);
        }
        String lastResourceName = pathArr[pathArr.length - 1];
        //根目录下一级，季文件夹、海报、NFO、演员文件夹
        if (pathArr.length - 1 == tvNameBaseIndex + 1) {
            //判断是在演员文件夹中
            if (StringUtils.equalsIgnoreCase(lastResourceName, ".actors")) {
                return TvActorDirectoryResource.directory(StringUtils.join(pathArr, '/'), library, tvName);
            }
            //判断是在季度文件夹中
            else if (StringUtils.contains(lastResourceName, "Season") && (tvNameBaseIndex + 1) == pathArr.length - 1) {
                return TvSeasonDirectoryResource.directory(StringUtils.join(pathArr, '/'), library, tvName, lastResourceName);
            } else {
                //返回电视剧文件
                return this.getTvMovieFile(tvNameBaseIndex, library, pathArr, tvName, lastResourceName);

            }
        }


        String seasonName = pathArr[tvNameBaseIndex + 1];
        Integer seasonNumber = FileUtils.getSeasonNumber(seasonName);
        //判断是在演员文件夹中
        if (StringUtils.equalsIgnoreCase(lastResourceName, ".actors")) {
            return TvActorDirectoryResource.directory(StringUtils.join(pathArr, '/'), library, tvName, seasonNumber);
        }
        String last2 = pathArr[pathArr.length - 2];
        if (StringUtils.equalsIgnoreCase(last2, ".actors")) {
            String actorName = StringUtils.remove(lastResourceName, ".webp");
            actorName = StringUtils.remove(actorName, ".jpg");
            return TvActorPosterResource.from(StringUtils.join(pathArr, '/'), library, tvName, seasonNumber, actorName);
        }
        return this.getTvSeasonMovieFile(tvNameBaseIndex, library, pathArr, tvName, seasonName, lastResourceName);
    }


    private ThirdFileResource getMovieFileFile(Library library, String[] pathArr, String entityName, String movieFileName) {

        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), entityName);
        if (movie == null) {
            log.error("未找到文件:{}", entityName);
            return null;
        }
        MovieFile movieFile = null;
        int index = 0;
        if (FileUtils.isVideo(movieFileName)) {
            //TODO 判断是不是预告片
            List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movie.getId(), MovieFileTypeEnum.VIDEO);
            movieFile = movieFiles.get(0);
        } else if (FileUtils.isPoster(movieFileName)) {
            index = FileUtils.getPosterIndex(movieFileName);
            List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movie.getId(), MovieFileTypeEnum.POSTER);
            movieFile = movieFiles.get(index);
        } else if (FileUtils.isBackground(movieFileName)) {
            index = FileUtils.getBackgroundIndex(movieFileName);
            List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movie.getId(), MovieFileTypeEnum.BACKGROUND);
            movieFile = movieFiles.get(index);
        } else if (FileUtils.isJacketImg(movieFileName)) {
            index = FileUtils.getJacketImgIndex(movieFileName);
            List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movie.getId(), MovieFileTypeEnum.JACKET_IMG);
            movieFile = movieFiles.get(index);
        } else if (FileUtils.isSubtitle(movieFileName)) {
            //TODO
            movieFile = movieFileService.getByMovieIdAndType(movie.getId(), MovieFileTypeEnum.SUBTITLE);
        } else if (FileUtils.isNfo(movieFileName)) {
            return MovieFileResource.nfoFrom(movie);
        } else {
            movieFile = movieFileService.getByMovieIdAndFileName(movie.getId(), movieFileName);
        }

        if (movieFile == null) {
            log.error("未找到文件:{}:{}", entityName, movieFileName);
//            throw new RuntimeException("未找到文件");
            return null;
        }


        return MovieFileResource.from(movieFile, index);
    }

    private ThirdFileResource getTvMovieFile(int tvNameBaseIndex, Library library, String[] pathArr, String tvName, String movieFileName) {

        Tv tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        if (tv == null) {
            log.error("未找到文件:{}", tvName);
            return null;
        }

        if (FileUtils.isNfo(movieFileName)) {
            //tv的nfo
            if ((pathArr.length - 1) == tvNameBaseIndex + 1) {
                return MovieFileResource.nfoFrom(tv);
            }
        }


        MovieFile movieFile = null;
        int index = 0;
        if (FileUtils.isPoster(movieFileName)) {
            index = FileUtils.getPosterIndex(movieFileName);
            if (movieFileName.contains("season")) {
                Integer seasonNumber = FileUtils.getPosterSeasonNumber(movieFileName);

                TvSeason tvSeason = tvSeasonService.getByTvIdAndNumber(tv.getId(), seasonNumber);

                List<MovieFile> movieFiles = movieFileService.selectByOnlyTvIdAndSeasonIdAndType(tv.getId(), tvSeason.getId(), MovieFileTypeEnum.POSTER);
                movieFile = movieFiles.get(index);
                //获取季
            } else {
                List<MovieFile> movieFiles = movieFileService.selectByOnlyTvIdAndType(tv.getId(), MovieFileTypeEnum.POSTER);
                movieFile = movieFiles.get(index);
            }

        } else if (FileUtils.isBackground(movieFileName)) {
            index = FileUtils.getBackgroundIndex(movieFileName);
            List<MovieFile> movieFiles = movieFileService.selectByOnlyTvIdAndType(tv.getId(), MovieFileTypeEnum.BACKGROUND);
            movieFile = movieFiles.get(index);
        } else if (FileUtils.isJacketImg(movieFileName)) {
            index = FileUtils.getJacketImgIndex(movieFileName);
            List<MovieFile> movieFiles = movieFileService.selectByOnlyTvIdAndType(tv.getId(), MovieFileTypeEnum.JACKET_IMG);
            movieFile = movieFiles.get(index);
        } else if (FileUtils.isNfo(movieFileName)) {
            return MovieFileResource.nfoFrom(tv);
        }

        if (movieFile == null) {
            log.error("未找到文件:{}:{}", tvName, movieFileName);
//            throw new RuntimeException("未找到文件");
            return null;
        }
        return MovieFileResource.from(movieFile, index);
    }


    private ThirdFileResource getTvSeasonMovieFile(int tvNameBaseIndex, Library library, String[] pathArr, String tvName, String seasonName, String movieFileName) {

        Tv tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        if (tv == null) {
            log.error("未找到文件:{}", tvName);
            return null;
        }

        if (FileUtils.isNfo(movieFileName)) {
            //tv的nfo
            if ((pathArr.length - 1) == tvNameBaseIndex + 1) {
                return MovieFileResource.nfoFrom(tv);
            }
        }
        TvSeason tvSeason = tvSeasonService.getByTvIdAndNumber(tv.getId(), FileUtils.getSeasonNumber(seasonName));
        if (tvSeason == null) {
            log.error("未找到文件:{}", seasonName);
            return null;
        }

        MovieFile movieFile = null;
        TvEpisode tvEpisode = tvEpisodeService.getBySeasonIdAndNumber(tvSeason.getId(), FileUtils.getEpisodeNumberFromEpisodeFileName(movieFileName));
        if (tvEpisode == null) {
            log.error("未找到文件:{}", movieFileName);
            return null;
        }
        int index = 0;
        if (FileUtils.isVideo(movieFileName)) {
            List<MovieFile> movieFiles = movieFileService.selectByTvEpisodeIdAndType(tvEpisode.getId(), MovieFileTypeEnum.VIDEO);
            movieFile = movieFiles.get(0);
        } else if (FileUtils.isPoster(movieFileName)) {
            index = FileUtils.getPosterIndex(movieFileName);
            List<MovieFile> movieFiles = movieFileService.selectByTvEpisodeIdAndType(tvEpisode.getId(), MovieFileTypeEnum.POSTER);
            movieFile = movieFiles.get(index);
        } else if (FileUtils.isBackground(movieFileName)) {
            index = FileUtils.getBackgroundIndex(movieFileName);
            List<MovieFile> movieFiles = movieFileService.selectByTvEpisodeIdAndType(tvEpisode.getId(), MovieFileTypeEnum.BACKGROUND);
            movieFile = movieFiles.get(index);
        } else if (FileUtils.isJacketImg(movieFileName)) {
            index = FileUtils.getJacketImgIndex(movieFileName);
            List<MovieFile> movieFiles = movieFileService.selectByTvEpisodeIdAndType(tvEpisode.getId(), MovieFileTypeEnum.JACKET_IMG);
            movieFile = movieFiles.get(index);
        } else if (FileUtils.isSubtitle(movieFileName)) {
            index = FileUtils.getSubtitleIndex(movieFileName);
            List<MovieFile> movieFiles = movieFileService.selectByTvEpisodeIdAndType(tvEpisode.getId(), MovieFileTypeEnum.SUBTITLE);
            movieFile = movieFiles.get(index);
        } else if (FileUtils.isNfo(movieFileName)) {
            return MovieFileResource.nfoFrom(tv, tvSeason, tvEpisode);
        } else {
//TODO                movieFile = movieFileService.getByTvEpisodeIdAndFileName(movie.getId(), movieFileName);
            return null;
        }

        if (movieFile == null) {
            log.error("未找到文件:{}:{}", tv.getTitle(), movieFileName);
//            throw new RuntimeException("未找到文件");
            return null;
        }
        return MovieFileResource.from(movieFile, index);
    }

    public List<ThirdFileResource> getChildList(ThirdFileResource thirdFileResource) {
        if (!thirdFileResource.getIsDirectory()) {
            return new ArrayList<>();
        }

        String filePath = thirdFileResource.getFilePath();

        if (StringUtils.equalsIgnoreCase(filePath, "/")) {
            // 返回库列表
            //TODO 按照用户权限返回
            List<Library> list = libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0));
            return list.stream().map(v -> ThirdFileResource.directory(v.getName())).toList();
        }
        //按照库
        //文件夹 演员、年份、导演、标签、年代、国家、文件夹（存储的文件）、
        //文件 电影、字幕、海报
        log.info("返回文件夹子文件:{} ", filePath);
        String[] pathArr = filePath.split("\\/");
        Library library = libraryService.getByName(pathArr[1]);

        switch (library.getTypeEnum()) {
            case MOVIE -> {
                //TODO 去重
                return this.getMovieLibraryDirectory(pathArr, library);
            }
            case CARTOON -> {
                return this.getCartoonLibraryDirectory(pathArr, library);

            }
            case TV -> {
                return this.getTvLibraryDirectory(pathArr, library);

            }
            default -> {
                return new ArrayList<>();
            }

        }
    }


    private List<ThirdFileResource> getCartoonLibraryDirectory(String[] pathArr, Library library) {

        int pathLength = pathArr.length;
        if (pathLength == 2) {
            List<ThirdFileResource> files = new ArrayList<>();

            files.add(ThirdFileResource.directory("作者"));
            files.add(ThirdFileResource.directory("标签"));
            files.add(ThirdFileResource.directory("全部"));
            return files;
        }
        //按照上面的文件目录返回
        String type = pathArr[2];

        switch (type) {
            case "作者" -> {
                // 获取所有的演员
                if (pathLength == 3) {
                    // 获取所有的标签
                    AuthorVO authorVO = new AuthorVO();
                    authorVO.setLibraryId(library.getId());
                    return authorService.list(authorVO).stream().map(v -> ThirdFileResource.directory(v.getName())).toList();

                } else if (pathLength == 4) {
                    CartoonVO cartoonVO = new CartoonVO();
//                        cartoonVO.setUserId(this.getUserId());
                    cartoonVO.setIsSimpleData(true);
                    cartoonVO.setQueryProperty2("author");
                    cartoonVO.setLibraryId(library.getId());

                    AuthorVO authorVO = new AuthorVO();
//                    authorVO.setUserId(this.getUserId());
                    authorVO.setLibraryId(library.getId());
                    authorVO.setExactName(pathArr[3]);
                    List<Author> tagList = authorService.list(authorVO);
                    cartoonVO.setQueryProperty2Value(tagList.get(0).getId().toString());

                    return cartoonService.selectCartoonList(cartoonVO).stream().map(v -> ThirdFileResource.directory(v.getTitle())).toList();
                }

            }
            case "标签" -> {
                // 获取所有的标签
                if (pathLength == 3) {
                    // 获取所有的标签
                    TagVO tagVO = new TagVO();
                    tagVO.setLibraryId(library.getId());
                    return tagService.list(tagVO).stream().map(v -> ThirdFileResource.directory(v.getTag())).toList();

                } else if (pathLength == 4) {
                    CartoonVO cartoonVO = new CartoonVO();
//                        cartoonVO.setUserId(this.getUserId());
                    cartoonVO.setIsSimpleData(true);
                    cartoonVO.setQueryProperty2("tag");
                    cartoonVO.setLibraryId(library.getId());

                    TagVO tagVO = new TagVO();
//                    tagVO.setUserId(this.getUserId());
                    tagVO.setLibraryId(library.getId());
                    tagVO.setExactTag(pathArr[3]);
                    List<Tag> tagList = tagService.list(tagVO);
                    cartoonVO.setQueryProperty2Value(tagList.get(0).getId().toString());

                    return cartoonService.selectCartoonList(cartoonVO).stream().map(v -> ThirdFileResource.directory(v.getTitle())).toList();
                }
            }
            case "全部" -> {
                if (pathLength == 3) {
                    CartoonVO cartoonVO = new CartoonVO();
                    cartoonVO.setLibraryId(library.getId());
                    cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
//TODO                    cartoonVO.setUserId(this.getUserId());
                    cartoonVO.setIsSimpleData(true);
                    return cartoonService.selectCartoonList(cartoonVO).stream().map(v -> ThirdFileResource.directory(v.getTitle())).toList();
                }

            }
        }
        return new ArrayList<>();
    }

    private List<ThirdFileResource> getMovieLibraryDirectory(String[] pathArr, Library library) {
        List<ThirdFileResource> files = new ArrayList<>();

        int pathLength = pathArr.length;
        if (pathLength == 2) {
            files.add(ThirdFileResource.directory("演员"));
            files.add(ThirdFileResource.directory("年份"));
            files.add(ThirdFileResource.directory("导演"));
            files.add(ThirdFileResource.directory("标签"));
            files.add(ThirdFileResource.directory("类型"));
            files.add(ThirdFileResource.directory("年代"));
            files.add(ThirdFileResource.directory("国家"));
            files.add(ThirdFileResource.directory("全部"));
            return files;
        }
        //按照上面的文件目录返回
        String type = pathArr[2];
        switch (type) {
            case "全部" -> {
                if (pathLength == 3) {
                    List<ThirdFileResource> list = movieService.selectByLibraryId(library.getId()).stream().map(v -> ThirdFileResource.directory(v.get_title())).toList();
                    files.addAll(list);
                }
            }
            case "类型" -> {
                if (pathLength == 3) {
                    // 获取所有的演员
                    GenreVO genreVO = new GenreVO();
                    genreVO.setLibraryId(library.getId());
                    return genreService.list(genreVO).stream().map(v -> ThirdFileResource.directory(v.getGenre())).toList();

                } else if (pathLength == 4) {
                    MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                    movieVO.setIsSimpleData(true);
                    movieVO.setQueryProperty2("genre");
                    movieVO.setLibraryId(library.getId());

                    GenreVO genreVO = new GenreVO();
//                    genreVO.setUserId(this.getUserId());
                    genreVO.setLibraryId(library.getId());
                    genreVO.setExactGenre(pathArr[3]);
                    List<Genre> genreList = genreService.list(genreVO);
                    movieVO.setQueryProperty2Value(genreList.get(0).getId().toString());

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO).stream().map(v -> ThirdFileResource.directory(v.get_title())).toList();
                    files.addAll(list);
                }

            }
            case "标签" -> {
                if (pathLength == 3) {
                    // 获取所有的演员
                    TagVO tagVO = new TagVO();
                    tagVO.setLibraryId(library.getId());
                    return tagService.list(tagVO).stream().map(v -> ThirdFileResource.directory(v.getTag())).toList();

                } else if (pathLength == 4) {
                    //演员
                    MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                    movieVO.setIsSimpleData(true);
                    movieVO.setQueryProperty2("tag");
                    movieVO.setLibraryId(library.getId());

                    TagVO tagVO = new TagVO();
//                    tagVO.setUserId(this.getUserId());
                    tagVO.setLibraryId(library.getId());
                    tagVO.setExactTag(pathArr[3]);
                    List<Tag> actorList = tagService.list(tagVO);
                    movieVO.setQueryProperty2Value(actorList.get(0).getId().toString());

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO).stream().map(v -> ThirdFileResource.directory(v.get_title())).toList();
                    files.addAll(list);
                }


            }
            case "导演" -> {
                if (pathLength == 3) {
                    // 获取所有的演员
                    ActorVO actorVO = new ActorVO();
                    actorVO.setIsDirector(true);
//                    actorVO.setUserId(this.getUserId());
                    actorVO.setLibraryId(library.getId());
                    return actorService.list(actorVO).stream()
//                             .collect(Collectors.toUnmodifiableList())
                            .map(v -> ThirdFileResource.directory(v.getName())).toList();
                } else if (pathLength == 4) {
                    //演员
                    MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                    movieVO.setIsSimpleData(true);
                    movieVO.setQueryProperty2("director");
                    movieVO.setLibraryId(library.getId());

                    ActorVO actorVO = new ActorVO();
                    actorVO.setIsDirector(true);
//                    actorVO.setUserId(this.getUserId());
                    actorVO.setLibraryId(library.getId());
                    actorVO.setKeyword(pathArr[3]);
                    List<Actor> actorList = actorService.list(actorVO);
                    movieVO.setQueryProperty2Value(actorList.get(0).getId().toString());

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO).stream().map(v -> ThirdFileResource.directory(v.get_title())).toList();
                    files.addAll(list);
                }

            }
            case "国家" -> {
                if (pathLength == 3) {
                    return movieService.getCountryList(library.getId()).stream().map(BaseDataService::getChinese).map(ThirdFileResource::directory).toList();
                } else if (pathLength == 4) {
                    MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                    movieVO.setIsSimpleData(true);
                    movieVO.setLibraryId(library.getId());
                    movieVO.setQueryProperty2("country");

                    List<String> countryList = movieService.getCountryList(library.getId());
                    Map<String, String> map = new HashMap<>();
                    for (String country : countryList) {
                        map.put(BaseDataService.getChinese(country), country);
                    }

                    movieVO.setQueryProperty2Value(map.get(pathArr[3]));
                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO).stream().map(v -> ThirdFileResource.directory(v.get_title())).toList();
                    files.addAll(list);
                }

            }
            case "年代" -> {
                if (pathLength == 3) {
                    return movieService.getYearsList(library.getId()).stream().filter(v -> !StringUtils.equalsIgnoreCase(v, "unk")).map(v -> v + "0s").map(ThirdFileResource::directory).toList();
                } else if (pathLength == 4) {
                    MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                    movieVO.setIsSimpleData(true);
                    movieVO.setLibraryId(library.getId());
                    movieVO.setQueryProperty2("years");
                    movieVO.setQueryProperty2Value(pathArr[3]);

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO).stream().map(v -> ThirdFileResource.directory(v.get_title())).toList();
                    files.addAll(list);
                }

            }
            case "年份" -> {
                if (pathLength == 3) {
                    return movieService.getYearList(library.getId()).stream().map(ThirdFileResource::directory).toList();
                } else if (pathLength == 4) {
                    MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                    movieVO.setIsSimpleData(true);
                    movieVO.setLibraryId(library.getId());
                    movieVO.setQueryProperty2("year");
                    movieVO.setQueryProperty2Value(pathArr[3]);

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO).stream().map(v -> ThirdFileResource.directory(v.get_title())).toList();
                    files.addAll(list);
                }

            }
            case "演员" -> {
                if (pathLength == 3) {
                    // 获取所有的演员
                    ActorVO actorVO = new ActorVO();
                    actorVO.setIsCast(true);
//                    actorVO.setUserId(this.getUserId());
                    actorVO.setLibraryId(library.getId());
                    return actorService.list(actorVO).stream()
//                             .collect(Collectors.toUnmodifiableList())
                            .map(v -> ThirdFileResource.directory(v.getName())).toList();
                } else if (pathLength == 4) {
                    //演员
                    MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                    movieVO.setIsSimpleData(true);
                    movieVO.setQueryProperty2("actor");
                    movieVO.setLibraryId(library.getId());

                    ActorVO actorVO = new ActorVO();
                    actorVO.setIsCast(true);
//                    actorVO.setUserId(this.getUserId());
                    actorVO.setLibraryId(library.getId());
                    actorVO.setKeyword(pathArr[3]);
                    List<Actor> actorList = actorService.list(actorVO);
                    movieVO.setQueryProperty2Value(actorList.get(0).getId().toString());

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO).stream().map(v -> ThirdFileResource.directory(v.get_title())).toList();
                    files.addAll(list);
                }


            }


        }

        return files;
    }


    private List<ThirdFileResource> getTvLibraryDirectory(String[] pathArr, Library library) {
        List<ThirdFileResource> files = new ArrayList<>();

        int pathLength = pathArr.length;
        if (pathLength == 2) {
            files.add(ThirdFileResource.directory("演员"));
            files.add(ThirdFileResource.directory("导演"));
            files.add(ThirdFileResource.directory("标签"));
            files.add(ThirdFileResource.directory("类型"));
            files.add(ThirdFileResource.directory("全部"));
        } else {
            //按照上面的文件目录返回
            String type = pathArr[2];
            int tvNameBaseIndex = 3;
            switch (type) {
                case "全部" -> {
                    if (pathLength == tvNameBaseIndex) {
                        List<ThirdFileResource> list = tvService.selectByLibraryId(library.getId()).stream().map(v -> ThirdFileResource.directory(v.getTitle())).toList();
                        files.addAll(list);
                    }

                }
                case "类型" -> {
                    if (pathLength == 3) {
                        // 获取所有的演员
                        GenreVO genreVO = new GenreVO();
                        genreVO.setLibraryId(library.getId());
                        return genreService.list(genreVO).stream().map(v -> ThirdFileResource.directory(v.getGenre())).toList();

                    } else if (pathLength == 4) {
                        //演员
                        TvVO tvVO = new TvVO();
//                        tvVO.setUserId(this.getUserId());
                        tvVO.setIsSimpleData(true);
                        tvVO.setQueryProperty2("genre");
                        tvVO.setLibraryId(library.getId());

                        GenreVO genreVO = new GenreVO();
//                    genreVO.setUserId(this.getUserId());
                        genreVO.setLibraryId(library.getId());
                        genreVO.setExactGenre(pathArr[3]);
                        List<Genre> genreList = genreService.list(genreVO);
                        tvVO.setQueryProperty2Value(genreList.get(0).getId().toString());

                        List<ThirdFileResource> list = tvService.selectTvList(tvVO).stream().map(v -> ThirdFileResource.directory(v.getTitle())).toList();
                        files.addAll(list);
                    }
                }
                case "标签" -> {
                    if (pathLength == 3) {
                        // 获取所有的演员
                        TagVO tagVO = new TagVO();
                        tagVO.setLibraryId(library.getId());
                        return tagService.list(tagVO).stream().map(v -> ThirdFileResource.directory(v.getTag())).toList();

                    } else if (pathLength == 4) {
                        //演员
                        TvVO tvVO = new TvVO();
//                        tvVO.setUserId(this.getUserId());
                        tvVO.setIsSimpleData(true);
                        tvVO.setQueryProperty2("tag");
                        tvVO.setLibraryId(library.getId());

                        TagVO tagVO = new TagVO();
//                    tagVO.setUserId(this.getUserId());
                        tagVO.setLibraryId(library.getId());
                        tagVO.setExactTag(pathArr[3]);
                        List<Tag> actorList = tagService.list(tagVO);
                        tvVO.setQueryProperty2Value(actorList.get(0).getId().toString());

                        List<ThirdFileResource> list = tvService.selectTvList(tvVO).stream().map(v -> ThirdFileResource.directory(v.getTitle())).toList();
                        files.addAll(list);
                    }
                }
                case "导演" -> {

                    if (pathLength == 3) {
                        // 获取所有的演员
                        ActorVO actorVO = new ActorVO();
                        actorVO.setIsDirector(true);
//                    actorVO.setUserId(this.getUserId());
                        actorVO.setLibraryId(library.getId());
                        return actorService.list(actorVO).stream()
//                             .collect(Collectors.toUnmodifiableList())
                                .map(v -> ThirdFileResource.directory(v.getName())).toList();
                    } else if (pathLength == 4) {
                        //演员
                        TvVO tvVO = new TvVO();
//                        tvVO.setUserId(this.getUserId());
                        tvVO.setIsSimpleData(true);
                        tvVO.setQueryProperty2("director");
                        tvVO.setLibraryId(library.getId());

                        ActorVO actorVO = new ActorVO();
                        actorVO.setIsDirector(true);
//                    actorVO.setUserId(this.getUserId());
                        actorVO.setLibraryId(library.getId());
                        actorVO.setKeyword(pathArr[3]);
                        List<Actor> actorList = actorService.list(actorVO);
                        tvVO.setQueryProperty2Value(actorList.get(0).getId().toString());

                        List<ThirdFileResource> list = tvService.selectTvList(tvVO).stream().map(v -> ThirdFileResource.directory(v.getTitle())).toList();
                        files.addAll(list);
                    }
                }
                case "演员" -> {
                    if (pathLength == 3) {
                        // 获取所有的演员
                        ActorVO actorVO = new ActorVO();
                        actorVO.setIsCast(true);
//                    actorVO.setUserId(this.getUserId());
                        actorVO.setLibraryId(library.getId());
                        return actorService.list(actorVO).stream()
//                             .collect(Collectors.toUnmodifiableList())
                                .map(v -> ThirdFileResource.directory(v.getName())).toList();
                    } else if (pathLength == 4) {
                        //演员
                        TvVO tvVO = new TvVO();
//                        tvVO.setUserId(this.getUserId());
                        tvVO.setIsSimpleData(true);
                        tvVO.setQueryProperty2("actor");
                        tvVO.setLibraryId(library.getId());

                        ActorVO actorVO = new ActorVO();
                        actorVO.setIsCast(true);
//                    actorVO.setUserId(this.getUserId());
                        actorVO.setLibraryId(library.getId());
                        actorVO.setKeyword(pathArr[3]);
                        List<Actor> actorList = actorService.list(actorVO);
                        tvVO.setQueryProperty2Value(actorList.get(0).getId().toString());

                        List<ThirdFileResource> list = tvService.selectTvList(tvVO).stream().map(v -> ThirdFileResource.directory(v.getTitle())).toList();
                        files.addAll(list);
                    }

                }

            }

        }


        return files;
    }


}
