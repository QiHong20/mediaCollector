package com.qihong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.*;
import com.qihong.model.enums.CartoonFileTypeEnum;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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

            case MOVIE -> {
                return this.getMovieFile(type, pathArr, library);
            }
            case CARTOON -> {
                return this.getCartoonFile(type, pathArr, library);
            }
            case TV -> {
                return this.getTvFile(type, pathArr, library);
            }

            default -> {
                log.error("未找到文件:{}", filePath);
                throw new RuntimeException("未找到文件");
            }
        }

    }

    private boolean isNotLegal(String libraryName) {
        return StringUtils.equalsIgnoreCase(libraryName, ".git")
                || StringUtils.equalsIgnoreCase(libraryName, "HEAD")
                || StringUtils.equalsIgnoreCase(libraryName, "Desktop.ini")
                || StringUtils.equalsIgnoreCase(libraryName, "AutoRun.inf");
    }

    private ThirdFileResource getCartoonFile(String type, String[] pathArr, Library library) {
        switch (type) {
            case "全部" -> {
                if (pathArr.length < 5) {
                    return ThirdFileResource.directory(StringUtils.join(pathArr, "/"));
                }
                String cartoonFileName = pathArr[pathArr.length - 1];
                String entityName = pathArr[pathArr.length - 2];
                return this.getCartoonFileWithAll(pathArr, library, entityName, cartoonFileName);
            }
            default -> {
                log.error("未找到该类别:{}", type);
                return null;
            }
        }
    }

    @Nullable
    private ThirdFileResource getCartoonFileWithAll(String[] pathArr, Library library, String entityName, String cartoonFileName) {
        Cartoon cartoon = cartoonService.getByLibraryIdAndTitle(library.getId(), entityName);
        if (cartoon == null) {
            log.error("未找到文件:{}", entityName);
            throw new RuntimeException("未找到文件");
        }
        if (cartoon.getTypeEnum() == CartoonTypeEnum.MAIN) {
            Cartoon childCartoon = cartoonService.getByParentIdAndTitle(cartoon.getId(), StringUtils.remove(cartoonFileName, FileUtils.getSuffixName(cartoonFileName)));
            if (childCartoon == null) {
                return null;
            }
            if (childCartoon.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
                return ThirdFileResource.from(pathArr, childCartoon);
            } else {
                return ThirdFileResource.directory(StringUtils.join(pathArr, '/'));
            }
        } else {
            CartoonPage cartoonPage = cartoonPageService.getByCartoonIdAndFileName(cartoon.getId(), cartoonFileName);
            if (cartoonPage == null) {
                return null;
            }
            return ThirdFileResource.from(pathArr, cartoonPage);
        }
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
        if (pathArr.length < movieNameBaseIndex + 2) {
            return ThirdFileResource.directory(StringUtils.join(pathArr, '/'));
        }
        String movieFileName = pathArr[movieNameBaseIndex + 1];
        String entityName = pathArr[movieNameBaseIndex];
        switch (movieFileName) {
            case "actor" -> {
                //文件夹内
                if (pathArr.length >= movieNameBaseIndex + 3) {
                    //获取演员
                    String actorName = StringUtils.remove(pathArr[movieNameBaseIndex + 2], ".webp");
                    actorName = StringUtils.remove(actorName, ".jpg");

                    MovieActorVO movieActorVO = new MovieActorVO();
                    movieActorVO.setName(actorName);
                    Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), pathArr[movieNameBaseIndex]);

                    movieActorVO.setMovieId(movie.getId());

                    List<MovieActor> movieActors = movieActorService.selectAllList(movieActorVO);

                    if(CollectionUtils.isEmpty(movieActors)) {
                        return null;
                    }
                    return ThirdFileResource.from(pathArr, movieActors.get(0));
                } else {


                    return ThirdFileResource.directory(StringUtils.join(pathArr, '/'));
                }

            }
            default -> {
                return this.getMovieFileFile(library, pathArr, entityName, movieFileName);

            }
        }

    }

    private ThirdFileResource getTvFile(String type, String[] pathArr, Library library) {
        switch (type) {
            case "演员", "标签", "导演", "国家", "年代", "年份", "类型" -> {
                if (pathArr.length < 7) {
                    return ThirdFileResource.directory(StringUtils.join(pathArr, '/'));
                }
                String movieFileName = pathArr[pathArr.length - 1];
                String entityName = pathArr[pathArr.length - 2];
                String tvName = pathArr[pathArr.length - 3];
                return this.getTvMovieFile(library, pathArr, tvName, entityName, movieFileName);
            }
            case "全部" -> {
                if (pathArr.length < 6) {
                    return ThirdFileResource.directory(StringUtils.join(pathArr, '/'));
                }
                String movieFileName = pathArr[pathArr.length - 1];
                String seasonName = pathArr[pathArr.length - 2];
                String tvName = pathArr[pathArr.length - 3];
                return this.getTvMovieFile(library, pathArr, tvName, seasonName, movieFileName);
            }
            default -> {
                log.error("未找到该类别:{}", type);
                return null;
            }
        }
    }


    private ThirdFileResource getMovieFileFile(Library library, String[] pathArr, String entityName, String movieFileName) {

        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), entityName);
        if (movie == null) {
            log.error("未找到文件:{}", entityName);
            return null;
        }
        MovieFile movieFile = null;

        if ( FileUtils.isPoster( movieFileName)) {
            movieFile = movieFileService.getByMovieIdAndType(movie.getId(), MovieFileTypeEnum.POSTER);

        } else if (FileUtils.isBackground( movieFileName)) {
            movieFile = movieFileService.getByMovieIdAndType(movie.getId(), MovieFileTypeEnum.BACKGROUND);

        } else if (FileUtils.isJacketImg( movieFileName)) {
            movieFile = movieFileService.getByMovieIdAndType(movie.getId(), MovieFileTypeEnum.JACKET_IMG);
        } else {
            movieFile = movieFileService.getByMovieIdAndFileName(movie.getId(), movieFileName);
        }

        if (movieFile == null) {
            log.error("未找到文件:{}:{}", entityName, movieFileName);
//            throw new RuntimeException("未找到文件");
            return null;
        }
        return ThirdFileResource.from(pathArr, movieFile);
    }

    private ThirdFileResource getTvMovieFile(Library library, String[] pathArr, String tvName, String seasonName, String movieFileName) {

        Tv tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        if (tv == null) {
            log.error("未找到文件:{}", tvName);
            return null;
        }

        TvSeason tvSeason = tvSeasonService.getByTvIdAndNumber(tv.getId(), FileUtils.getSeasonNumber(seasonName));
        if (tvSeason == null) {
            log.error("未找到文件:{}", seasonName);
            return null;
        }

        MovieFile movieFile = null;
        if (StringUtils.equalsIgnoreCase(movieFileName, "poster.jpg")) {
            movieFile = movieFileService.getByTvSeasonIdAndType(tvSeason.getId(), MovieFileTypeEnum.POSTER);

        } else {
            TvEpisode tvEpisode = tvEpisodeService.getBySeasonIdAndNumber(tvSeason.getId(), FileUtils.getEpisodeNumberFromEpisodeFileName(movieFileName));
            if (tvEpisode == null) {
                log.error("未找到文件:{}", movieFileName);
                return null;
            }
            movieFile = movieFileService.getByTvEpisodeIdAndType(tvEpisode.getId(), FileUtils.isImage(movieFileName) ? MovieFileTypeEnum.MOVIE_IMAGE :
                    MovieFileTypeEnum.VIDEO
            );
        }
        if (movieFile == null) {
            log.error("未找到文件:{}:{}", tvName, movieFileName);
//            throw new RuntimeException("未找到文件");
            return null;
        }
        return ThirdFileResource.from(pathArr, movieFile);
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
                //TODO 获取所有的演员
            }
            case "标签" -> {
                //TODO 获取所有的演员
            }
            case "全部" -> {
                if (pathLength == 3) {
                    CartoonVO cartoonVO = new CartoonVO();
                    cartoonVO.setLibraryId(library.getId());
                    cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
//TODO                    cartoonVO.setUserId(this.getUserId());
                    cartoonVO.setIsSimpleData(true);
                    return cartoonService.selectCartoonList(cartoonVO)
                            .stream()
                            .map(v -> ThirdFileResource.directory(v.getTitle()))
                            .toList();
                } else if (pathLength == 4 || pathLength == 5) {

                    //TODO 判断是不是主漫画


                    String cartoonName = pathArr[pathArr.length - 1];

                    Cartoon cartoon = cartoonService.getByLibraryIdAndTitle(library.getId(), cartoonName);
                    if (cartoon == null) {
                        return new ArrayList<>();
                    }
                    if (cartoon.getTypeEnum() == CartoonTypeEnum.EPISODE
                            || cartoon.getTypeEnum() == CartoonTypeEnum.NORMAL) {


                        if (cartoon.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
                            return List.of(ThirdFileResource.from(pathArr, cartoon));
                        } else {
                            //获取影片文件
                            List<CartoonPage> cartoonPageList = cartoonPageService.selectByCartoonId(cartoon.getId());

                            return cartoonPageList
                                    .stream()
                                    .map(v -> ThirdFileResource.from(pathArr, v))
                                    .toList();
                        }
                    } else {
                        //主漫画
                        return cartoonService.selectByParentId(cartoon.getId())
                                .stream()
                                .map(v -> {
                                    if (v.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
                                        return ThirdFileResource.from(pathArr, v);
                                    }
                                    return ThirdFileResource.directory(v.getTitle());
                                })
                                .toList();
                    }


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
        int movieNameBaseIndex = 3;
        switch (type) {
            case "全部" -> {
                if (pathLength == movieNameBaseIndex) {
                    List<ThirdFileResource> list = movieService.selectByLibraryId(library.getId())
                            .stream()
                            .map(v -> ThirdFileResource.directory(v.getTitle()))
                            .toList();
                    files.addAll(list);
                } else if (pathLength == movieNameBaseIndex + 1) {
                    String movieName = pathArr[movieNameBaseIndex];
                    return this.getMovieFileList(library, pathArr, movieName);
                }
                //影片文件夹下的内容
                else if (pathLength == movieNameBaseIndex + 2) {
                    String movieName = pathArr[movieNameBaseIndex];
                    // 子文件夹
                    String childDirectory = pathArr[movieNameBaseIndex + 1];
                    return this.getMovieChildFileList(library, pathArr, movieName, childDirectory);
                }

            }
            case "类型" -> {
                movieNameBaseIndex = movieNameBaseIndex + 1;
                if (pathLength == 3) {
                    // 获取所有的演员
                    GenreVO genreVO = new GenreVO();
                    genreVO.setLibraryId(library.getId());
                    return genreService.list(genreVO).stream()
                            .map(v -> ThirdFileResource.directory(v.getGenre())).toList();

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

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO)
                            .stream()
                            .map(v -> ThirdFileResource.directory(v.getTitle()))
                            .toList();
                    files.addAll(list);
                } else if (pathLength == 5) {
                    String movieName = pathArr[movieNameBaseIndex];
                    return this.getMovieFileList(library, pathArr, movieName);

                }
                //影片文件夹下的内容
                else if (pathLength == 6) {
                    String movieName = pathArr[movieNameBaseIndex];
                    // 子文件夹
                    String childDirectory = pathArr[movieNameBaseIndex + 1];
                    return this.getMovieChildFileList(library, pathArr, movieName, childDirectory);
                }
            }
            case "标签" -> {
                movieNameBaseIndex = movieNameBaseIndex + 1;
                if (pathLength == 3) {
                    // 获取所有的演员
                    TagVO tagVO = new TagVO();
                    tagVO.setLibraryId(library.getId());
                    return tagService.list(tagVO).stream()
                            .map(v -> ThirdFileResource.directory(v.getTag())).toList();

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

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO)
                            .stream()
                            .map(v -> ThirdFileResource.directory(v.getTitle()))
                            .toList();
                    files.addAll(list);
                } else if (pathLength == 5) {
                    String movieName = pathArr[movieNameBaseIndex];
                    return this.getMovieFileList(library, pathArr, movieName);

                }
                //影片文件夹下的内容
                else if (pathLength == 6) {
                    String movieName = pathArr[movieNameBaseIndex];
                    // 子文件夹
                    String childDirectory = pathArr[movieNameBaseIndex + 1];
                    return this.getMovieChildFileList(library, pathArr, movieName, childDirectory);
                }

            }
            case "导演" -> {
                movieNameBaseIndex = movieNameBaseIndex + 1;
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

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO)
                            .stream()
                            .map(v -> ThirdFileResource.directory(v.getTitle()))
                            .toList();
                    files.addAll(list);
                } else if (pathLength == 5) {
                    String movieName = pathArr[movieNameBaseIndex];
                    return this.getMovieFileList(library, pathArr, movieName);

                }
                //影片文件夹下的内容
                else if (pathLength == 6) {
                    String movieName = pathArr[movieNameBaseIndex];
                    // 子文件夹
                    String childDirectory = pathArr[movieNameBaseIndex + 1];
                    return this.getMovieChildFileList(library, pathArr, movieName, childDirectory);
                }
            }
            case "国家" -> {
                movieNameBaseIndex = movieNameBaseIndex + 1;
                if (pathLength == 3) {
                    return movieService.getCountryList(library.getId()).stream()
                            .map(BaseDataService::getChinese)
                            .map(ThirdFileResource::directory).toList();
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
                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO)
                            .stream()
                            .map(v -> ThirdFileResource.directory(v.getTitle()))
                            .toList();
                    files.addAll(list);
                } else if (pathLength == 5) {
                    String movieName = pathArr[movieNameBaseIndex];
                    return getMovieFileList(library, pathArr, movieName);
                }
                //影片文件夹下的内容
                else if (pathLength == 6) {
                    String movieName = pathArr[movieNameBaseIndex];
                    // 子文件夹
                    String childDirectory = pathArr[movieNameBaseIndex + 1];
                    return this.getMovieChildFileList(library, pathArr, movieName, childDirectory);
                }
            }
            case "年代" -> {
                movieNameBaseIndex = movieNameBaseIndex + 1;
                if (pathLength == 3) {
                    return movieService.getYearsList(library.getId()).stream()
                            .filter(v -> !StringUtils.equalsIgnoreCase(v, "unk"))
                            .map(v -> v + "0s")
                            .map(ThirdFileResource::directory).toList();
                } else if (pathLength == 4) {
                    MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                    movieVO.setIsSimpleData(true);
                    movieVO.setLibraryId(library.getId());
                    movieVO.setQueryProperty2("years");
                    movieVO.setQueryProperty2Value(pathArr[3]);

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO)
                            .stream()
                            .map(v -> ThirdFileResource.directory(v.getTitle()))
                            .toList();
                    files.addAll(list);
                } else if (pathLength == 5) {
                    String movieName = pathArr[movieNameBaseIndex];
                    return getMovieFileList(library, pathArr, movieName);
                }
                //影片文件夹下的内容
                else if (pathLength == 6) {
                    String movieName = pathArr[movieNameBaseIndex];
                    // 子文件夹
                    String childDirectory = pathArr[movieNameBaseIndex + 1];
                    return this.getMovieChildFileList(library, pathArr, movieName, childDirectory);
                }
            }
            case "年份" -> {
                movieNameBaseIndex = movieNameBaseIndex + 1;
                if (pathLength == 3) {
                    return movieService.getYearList(library.getId()).stream()
                            .map(ThirdFileResource::directory).toList();
                } else if (pathLength == 4) {
                    MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                    movieVO.setIsSimpleData(true);
                    movieVO.setLibraryId(library.getId());
                    movieVO.setQueryProperty2("year");
                    movieVO.setQueryProperty2Value(pathArr[3]);

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO)
                            .stream()
                            .map(v -> ThirdFileResource.directory(v.getTitle()))
                            .toList();
                    files.addAll(list);
                } else if (pathLength == 5) {
                    String movieName = pathArr[movieNameBaseIndex];
                    return getMovieFileList(library, pathArr, movieName);
                }
                //影片文件夹下的内容
                else if (pathLength == 6) {
                    String movieName = pathArr[movieNameBaseIndex];
                    // 子文件夹
                    String childDirectory = pathArr[movieNameBaseIndex + 1];
                    return this.getMovieChildFileList(library, pathArr, movieName, childDirectory);
                }
            }
            case "演员" -> {
                movieNameBaseIndex = movieNameBaseIndex + 1;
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

                    List<ThirdFileResource> list = movieService.selectMovieList(movieVO)
                            .stream()
                            .map(v -> ThirdFileResource.directory(v.getTitle()))
                            .toList();
                    files.addAll(list);
                } else if (pathLength == 5) {
                    String movieName = pathArr[movieNameBaseIndex];
                    return this.getMovieFileList(library, pathArr, movieName);

                }
                //影片文件夹下的内容
                else if (pathLength == 6) {
                    String movieName = pathArr[movieNameBaseIndex];
                    // 子文件夹
                    String childDirectory = pathArr[movieNameBaseIndex + 1];
                    return this.getMovieChildFileList(library, pathArr, movieName, childDirectory);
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

            switch (type) {
                case "类型" -> {
                    if (pathLength == 3) {
                        // 获取所有的演员
                        GenreVO genreVO = new GenreVO();
                        genreVO.setLibraryId(library.getId());
                        return genreService.list(genreVO).stream()
                                .map(v -> ThirdFileResource.directory(v.getGenre())).toList();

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

                        List<ThirdFileResource> list = tvService.selectTvList(tvVO)
                                .stream()
                                .map(v -> ThirdFileResource.directory(v.getTitle()))
                                .toList();
                        files.addAll(list);
                    } else if (pathLength == 5) {
                        String tvName = pathArr[4];
                        return getTvSeasonDirectoryList(library, pathArr, tvName);

                    } else if (pathLength == 6) {
                        //剧集数据
                        String seasonName = pathArr[5];
                        String tvName = pathArr[4];
                        return this.getTvSeasonFileList(library, pathArr, tvName, seasonName);

                    }
                }
                case "标签" -> {
                    if (pathLength == 3) {
                        // 获取所有的演员
                        TagVO tagVO = new TagVO();
                        tagVO.setLibraryId(library.getId());
                        return tagService.list(tagVO).stream()
                                .map(v -> ThirdFileResource.directory(v.getTag())).toList();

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

                        List<ThirdFileResource> list = tvService.selectTvList(tvVO)
                                .stream()
                                .map(v -> ThirdFileResource.directory(v.getTitle()))
                                .toList();
                        files.addAll(list);
                    } else if (pathLength == 5) {
                        String tvName = pathArr[4];
                        return getTvSeasonDirectoryList(library, pathArr, tvName);

                    } else if (pathLength == 6) {
                        //剧集数据
                        String seasonName = pathArr[5];
                        String tvName = pathArr[4];
                        return this.getTvSeasonFileList(library, pathArr, tvName, seasonName);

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

                        List<ThirdFileResource> list = tvService.selectTvList(tvVO)
                                .stream()
                                .map(v -> ThirdFileResource.directory(v.getTitle()))
                                .toList();
                        files.addAll(list);
                    } else if (pathLength == 5) {
                        String tvName = pathArr[4];
                        return this.getTvSeasonDirectoryList(library, pathArr, tvName);

                    } else if (pathLength == 6) {
                        //剧集数据
                        String seasonName = pathArr[5];
                        String tvName = pathArr[4];
                        return this.getTvSeasonFileList(library, pathArr, tvName, seasonName);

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

                        List<ThirdFileResource> list = tvService.selectTvList(tvVO)
                                .stream()
                                .map(v -> ThirdFileResource.directory(v.getTitle()))
                                .toList();
                        files.addAll(list);
                    } else if (pathLength == 5) {
                        String tvName = pathArr[4];
                        return getTvSeasonDirectoryList(library, pathArr, tvName);

                    } else if (pathLength == 6) {
                        //剧集数据
                        String seasonName = pathArr[5];
                        String tvName = pathArr[4];
                        return this.getTvSeasonFileList(library, pathArr, tvName, seasonName);

                    }

                }
                case "全部" -> {
                    if (pathLength == 3) {
                        List<ThirdFileResource> list = tvService.selectByLibraryId(library.getId())
                                .stream()
                                .map(v -> ThirdFileResource.directory(v.getTitle()))
                                .toList();
                        files.addAll(list);
                    } else if (pathLength == 4) {
                        //季度列表
                        String tvName = pathArr[3];
                        return this.getTvSeasonDirectoryList(library, pathArr, tvName);
                    } else if (pathLength == 5) {
                        //剧集数据
                        String tvName = pathArr[3];
                        String seasonName = pathArr[4];
                        return this.getTvSeasonFileList(library, pathArr, tvName, seasonName);

                    }

                }
            }

        }


        return files;
    }

    /**
     * 获取影片文件夹中的子文件夹，比如actor等
     *
     * @param library        资料库
     * @param pathArr        路径
     * @param movieName      影片名称
     * @param childDirectory 子文件夹名称
     */
    private List<ThirdFileResource> getMovieChildFileList(Library library, String[] pathArr, String movieName, String childDirectory) {
        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);

        switch (childDirectory) {
            case "actor" -> {
                //获取影片演员相关信息
                List<MovieActor> movieActors = movieActorService.selectAllByMovieId(movie.getId());
                List<ThirdFileResource> list = movieActors.stream()
                        .filter(v -> StringUtils.isNotEmpty(v.getThumbUrl()))
                        .map(v -> ThirdFileResource.from(pathArr, v)).toList();
                return list;


            }
        }
        return new ArrayList<>();

    }

    /**
     * 获取影片文件夹下的文件
     *
     * @param library   资料库
     * @param pathArr   路径
     * @param movieName 影片名称
     */
    private List<ThirdFileResource> getMovieFileList(Library library, String[] pathArr, String movieName) {

        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);
        if (movie == null) {
            return new ArrayList<>();
        }
        //获取影片文件
        List<MovieFile> movieFiles = movieFileService.selectByMovieId(movie.getId());
        List<ThirdFileResource> list = movieFiles
                .stream()
//                .filter(v -> !Objects.equals(v.getType(), MovieFileTypeEnum.NFO.getType()))
                .map(v -> ThirdFileResource.from(pathArr, v))
                .collect(Collectors.toList());
        list.add(ThirdFileResource.directory("actor"));


        return list;
    }

    /**
     * 返回季的文件夹
     */
    private List<ThirdFileResource> getTvSeasonDirectoryList(Library library, String[] pathArr, String tvName) {

        Tv tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        if (tv == null) {
            return new ArrayList<>();
        }
        List<TvSeason> tvSeasons = tvSeasonService.selectByTvId(tv.getId());


        return tvSeasons
                .stream()
                .map(v -> ThirdFileResource.directory("Season %02d".formatted(v.getNumber())))
                .toList();
    }


    /**
     * 返回季的文件（剧集数据）
     */
    private List<ThirdFileResource> getTvSeasonFileList(Library library, String[] pathArr, String tvName, String seasonName) {

        Tv tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        if (tv == null) {
            return new ArrayList<>();
        }

        Integer seasonNumber = FileUtils.getSeasonNumber(seasonName);
        TvSeason tvSeason = tvSeasonService.getByTvIdAndNumber(tv.getId(), seasonNumber);
        if (tvSeason == null) {
            return new ArrayList<>();
        }

        List<TvEpisode> tvEpisodeList = tvEpisodeService.getBySeasonId(tvSeason.getId());

        //获取影片文件
        List<MovieFile> movieFiles = movieFileService.selectByTvSeasonId(tvSeason.getId());

        return movieFiles
                .stream()
                .map(v -> ThirdFileResource.from(pathArr, v, tv, tvSeason, tvEpisodeList))
                .filter(v -> v.getFilePath() != null)
                .sorted(Comparator.comparing(ThirdFileResource::getFilePath))
                .toList();
    }


    public InputStream getInputStream(ThirdFileResource thirdFileResource) {

        if (thirdFileResource.getMovieFile() != null) {
            if (thirdFileResource.getMovieFile().getMovieFileType() == MovieFileTypeEnum.NFO) {

                IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
                String nfoText = movieService.generateNfoText(thirdFileResource.getMovieFile().getMovieId());
                return new ByteArrayInputStream(nfoText.getBytes());
            } else {
                return resourceService.getResourceInputStream(thirdFileResource.getMovieFile().getUuid());
            }


        } else if (thirdFileResource.getCartoonPage() != null) {
            byte[] byteByUuid = cartoonPageService.getByteByUuid(thirdFileResource.getCartoonPage().getUuid());
            return new ByteArrayInputStream(byteByUuid);
        } else if (thirdFileResource.getCartoon() != null) {
            return cartoonService.getPdfInputStream(thirdFileResource.getCartoon().getId());

        } else if (thirdFileResource.getActor() != null) {
            return resourceService.getResourceInputStream(thirdFileResource.getActor().getThumbResourceUuid());

        } else {
            throw new RuntimeException("未知的类型");
        }


    }


}
