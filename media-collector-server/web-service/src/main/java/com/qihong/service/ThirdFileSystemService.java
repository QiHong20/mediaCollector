package com.qihong.service;

import com.qihong.model.entity.Actor;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.vo.ActorVO;
import com.qihong.model.vo.MovieVO;
import com.qihong.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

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
    private IMovieFileService movieFileService;


    @Autowired
    private IActorService actorService;

    public ThirdFileResource getResource(String filePath) {
        if (StringUtils.equalsIgnoreCase(filePath, "/")) {
            return ThirdFileResource.directory(filePath);
        }


        String[] pathArr = filePath.split("/");

        //库名称
        String libraryName = pathArr[1];
        Library library = libraryService.getByName(libraryName);
        if (library == null) {
            log.error("未找到该库:{}", libraryName);
            throw new RuntimeException("未找到该库");
        }

        if (pathArr.length < 5) {
            return ThirdFileResource.directory(filePath);
        }
        //类别
        String type = pathArr[2];
        //实体名称：演员、影片名称等
        String entityName = pathArr[3];

        switch (library.getTypeEnum()) {

            case MOVIE -> {

                return this.getMovieFile(type, pathArr, library, entityName);
            }
            case CARTOON -> {

//                return this.getCartoonFile(type, pathArr, library, entityName);
                return null;
            }

            default -> {
                log.error("未找到文件:{}", entityName);
                throw new RuntimeException("未找到文件");
            }
        }

    }

    private ThirdFileResource getMovieFile(String type, String[] pathArr, Library library, String entityName) {
        switch (type) {
            case "演员" -> {
                String movieFileName = pathArr[5];
                entityName = pathArr[4];
                return this.getMovieFileFile(library, pathArr, entityName, movieFileName);
            }
            case "全部" -> {
                String movieFileName = pathArr[4];
                return this.getMovieFileFile(library, pathArr, entityName, movieFileName);
            }
            default -> {
                log.error("未找到该类别:{}", type);
                throw new RuntimeException("未找到该类别");
            }
        }
    }


    private ThirdFileResource getMovieFileFile(Library library, String[] pathArr, String entityName, String movieFileName) {
        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);

        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), entityName);
        if (movie == null) {
            log.error("未找到文件:{}", entityName);
            throw new RuntimeException("未找到文件");
        }
        MovieFile movieFile = null;
        if (StringUtils.equalsIgnoreCase(movieFileName, "poster.jpg")) {
            movieFile = movieFileService.getByMovieIdAndType(movie.getId(), MovieFileTypeEnum.POSTER);

        } else if (StringUtils.equalsIgnoreCase(movieFileName, "background.jpg")) {
            movieFile = movieFileService.getByMovieIdAndType(movie.getId(), MovieFileTypeEnum.BACKGROUND);

        } else if (StringUtils.equalsIgnoreCase(movieFileName, "jacketImg.jpg")) {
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

    public List<ThirdFileResource> getChildList(ThirdFileResource thirdFileResource) {
        if (!thirdFileResource.getIsDirectory()) {
            return new ArrayList<>();
        }
        String filePath = thirdFileResource.getFilePath();

        if (StringUtils.equalsIgnoreCase(filePath, "/")) {
            //TODO 返回库列表
            //TODO 按照用户权限返回
            //TODO 判断是否是nsfw
//            List<Library> list = libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0));
            List<Library> list = libraryService.list();
//            List<Library> list = libraryService.list();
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
                List<ThirdFileResource> movieLibraryDirectory = this.getMovieLibraryDirectory(pathArr, library);
                return movieLibraryDirectory;
            }
            case CARTOON -> {
//TODO                return this.getCartoonLibraryDirectory(pathArr, library);
                return new ArrayList<>();

            }
            default -> {
                return new ArrayList<>();
            }

        }
    }


    private List<ThirdFileResource> getMovieLibraryDirectory(String[] pathArr, Library library) {
        List<ThirdFileResource> files = new ArrayList<>();

        int pathLength = pathArr.length;
        if (pathLength == 2) {
            files.add(ThirdFileResource.directory("演员"));
            files.add(ThirdFileResource.directory("年份"));
            files.add(ThirdFileResource.directory("导演"));
            files.add(ThirdFileResource.directory("标签"));
            files.add(ThirdFileResource.directory("年代"));
            files.add(ThirdFileResource.directory("国家"));
            files.add(ThirdFileResource.directory("全部"));
        } else {
            //按照上面的文件目录返回
            String type = pathArr[2];

            switch (type) {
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
                        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
                        MovieVO movieVO = new MovieVO();
//                        movieVO.setUserId(this.getUserId());
                        movieVO.setIsSimpleData(true);
                        movieVO.setQueryProperty2("actor");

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
                        String movieName = pathArr[4];
                        return getMovieFileList(library, pathArr, movieName);

                    }

                }

                case "全部" -> {
                    if (pathLength == 3) {
                        List<ThirdFileResource> list = movieService.selectByLibraryId(library.getId())
                                .stream()
                                .map(v -> ThirdFileResource.directory(v.getTitle()))
                                .toList();
                        files.addAll(list);
                    } else if (pathLength == 4) {
                        String movieName = pathArr[3];
                        return this.getMovieFileList(library, pathArr, movieName);


                    }

                }
            }

        }


        return files;
    }


    private List<ThirdFileResource> getMovieFileList(Library library, String[] pathArr, String movieName) {

        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);
        if (movie == null) {
            return new ArrayList<>();
        }


        //获取影片文件
        List<MovieFile> movieFiles = movieFileService.selectByMovieId(movie.getId());

        return movieFiles
                .stream()
                .map(v -> ThirdFileResource.from(pathArr, v))
                .toList();
    }

    public InputStream getInputStream(ThirdFileResource thirdFileResource) {
        InputStream is = resourceService.getResourceInputStream(thirdFileResource.getMovieFile().getUuid());
        return is;
    }


    public InputStream getInputStream(ThirdFileResource thirdFileResource, long offset) {
        InputStream is = resourceService.getResourceInputStream(thirdFileResource.getMovieFile().getUuid());
        try {
            is.skip(offset);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return is;
    }

    public InputStream getInputStream(ThirdFileResource thirdFileResource, long start, long end) {
        InputStream is = resourceService.getResourceInputStream(thirdFileResource.getMovieFile().getUuid());
        return is;
    }
}
