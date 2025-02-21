package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Collections;
import com.qihong.model.entity.*;
import com.qihong.model.enums.CollectionTypeEnum;
import com.qihong.model.enums.ResolutionEnum;
import com.qihong.model.enums.orderType.*;
import com.qihong.model.vo.*;
import com.qihong.model.vo.enums.SearchItemTypeEnum;
import com.qihong.service.*;
import com.qihong.utils.*;
import com.qihong.websocket.WebsocketService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/library")
@Slf4j
public class LibraryController extends BaseController {

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private WebsocketService websocketService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private IStudioService studioService;

    @Autowired
    private IGenreService genreService;

    @Autowired
    private IActorService actorService;

    @Autowired
    private IAuthorService authorService;

    @Autowired
    private ICartoonService cartoonService;


    @Autowired
    private ITagService tagService;

    @Autowired
    private ICollectionsService collectionService;

    @Autowired
    private IUserConfigService userConfigService;

    @GetMapping("list")
    public Result<List<LibraryListResponseVO>> list() {
        List<Library> list;
        if (!isShowNsfw()) {
            list = libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0).orderByAsc("sort").orderByAsc("create_time"));
        } else {
            list = libraryService.list();
        }

        UserConfig.LibrarySortConfig librarySortConfigEntity = userConfigService.getLibrarySortConfig(this.getUserId());


        for (UserConfig.LibrarySortConfig.SortVO sortVO : librarySortConfigEntity.getSortList()) {
            for (Library library : list) {
                if (Objects.equals(library.getId(), sortVO.getId())) {
                    library.setSort(sortVO.getSort());
                }
            }
        }


        List<LibraryListResponseVO> collect = list.stream()
                .peek(v -> {
                    v.setSort(0);
                    for (UserConfig.LibrarySortConfig.SortVO sortVO : librarySortConfigEntity.getSortList()) {
                        if (Objects.equals(v.getId(), sortVO.getId())) {
                            v.setSort(sortVO.getSort());
                            break;
                        }
                    }
                })
                .sorted(Comparator.comparing(Library::getSort))
                .map(LibraryListResponseVO::from).collect(Collectors.toList());
        return Result.success(collect);
    }


    @PostMapping("sort")
    public Result<Void> sort(@RequestBody @Validated LibrarySortRequestVO librarySortRequestVO) {

        List<Library> libraryList = libraryService.list(new QueryWrapper<Library>()
                .ne("id", librarySortRequestVO.getLibraryId()));
        UserConfig config = userConfigService.getConfig(this.getUserId());

        UserConfig.LibrarySortConfig librarySortConfigEntity = config.getLibrarySortConfigEntity();
        libraryList = libraryList.stream()
                .peek(v -> {
                    v.setSort(0);
                    for (UserConfig.LibrarySortConfig.SortVO sortVO : librarySortConfigEntity.getSortList()) {
                        if (Objects.equals(v.getId(), sortVO.getId())) {
                            v.setSort(sortVO.getSort());
                            break;
                        }
                    }
                }).sorted(Comparator.comparing(Library::getSort)).toList();

        int index = 0;


        List<UserConfig.LibrarySortConfig.SortVO> sortVOList = new ArrayList<>();

        for (Library library : libraryList) {
            UserConfig.LibrarySortConfig.SortVO sortVO = new UserConfig.LibrarySortConfig.SortVO();
            sortVO.setSort(index);
            sortVO.setId(library.getId());
            index += 10;
            sortVOList.add(sortVO);
        }

        UserConfig.LibrarySortConfig.SortVO nowSortVO = new UserConfig.LibrarySortConfig.SortVO();
        nowSortVO.setId(librarySortRequestVO.getLibraryId());
        if (librarySortRequestVO.getPreId() != null) {
            for (UserConfig.LibrarySortConfig.SortVO sortVO : sortVOList) {
                if (Objects.equals(sortVO.getId(), librarySortRequestVO.getPreId())) {
                    nowSortVO.setSort(sortVO.getSort() + 1);
                    break;
                }
            }
        } else {
            for (UserConfig.LibrarySortConfig.SortVO sortVO : sortVOList) {
                if (Objects.equals(sortVO.getId(), librarySortRequestVO.getNextId())) {
                    nowSortVO.setSort(sortVO.getSort() - 1);
                    break;
                }
            }
        }
        sortVOList.add(nowSortVO);

        librarySortConfigEntity.setSortList(sortVOList);
        config.setLibrarySortConfig(JsonUtils.toJson(librarySortConfigEntity));
        userConfigService.updateById(config);
        return success();
    }

    @GetMapping("info/{id}")
    public Result<LibraryInfoResponseVO> list(@PathVariable Integer id) {
        Library library = libraryService.getById(id);

        return Result.success(LibraryInfoResponseVO.from(library));
    }


    /**
     * 搜索流派(genre) 电影名 电视剧 电视剧集 漫画名 合集名
     */
    @PostMapping("searchAll")
    public Result<List<ItemVO>> search(@RequestBody @Validated SearchAllRequestVO searchAllRequestVO, HttpServletResponse response) {
        if (StringUtils.isEmpty(searchAllRequestVO.getKeyword())) {
            return success(new ArrayList<>());
        }


        searchAllRequestVO.setKeyword(StringUtils.trim(searchAllRequestVO.getKeyword()));

        List<ItemVO> results = java.util.Collections.synchronizedList(new ArrayList<>());

        User userDb = userService.getById(this.getUserId());
        if (StringUtils.equals(searchAllRequestVO.getKeyword(), userDb.getShowNsfwCode())) {
            User tokenUser = JWTUtils.parse(SubjectUtils.getToken());
            tokenUser.setShowNsfw(true);

            String jwt = JWTUtils.createJWT(tokenUser);

            User websocketUser = websocketService.getUser(tokenUser.getId(), tokenUser.getUuid());
            if (websocketUser != null) {
                websocketUser.setShowNsfw(true);
            }


            response.setHeader("authorization", jwt);
            asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyRefreshInfo("userInfo", tokenUser.getId()), 2000);
        }
        Map<Integer, Library> libraryMap = new ConcurrentHashMap<>();
        Map<Integer, Tv> tvMap = new ConcurrentHashMap<>();
        Map<Integer, TvSeason> tvSeasonMap = new ConcurrentHashMap<>();
        List<Runnable> tasks =
                Lists.newArrayList(
                        //获取分类
                        this.getGenreData(searchAllRequestVO, libraryMap, results),
                        //获取标签
                        this.getTagData(searchAllRequestVO, libraryMap, results),
                        //获取演员
                        this.getActorData(searchAllRequestVO, libraryMap, results),
                        //获取作者
                        this.getAuthorData(searchAllRequestVO, libraryMap, results),
                        //获取集合
                        this.getCollectionData(searchAllRequestVO, libraryMap, results),
                        //获取影片
                        this.getMovieData(searchAllRequestVO, libraryMap, results),
                        //获取电视剧
                        this.getTvData(searchAllRequestVO, libraryMap, results),
                        //获取电视剧集
                        this.getTvEpisodeData(searchAllRequestVO, libraryMap, tvMap, tvSeasonMap, results),
                        //获取漫画
                        this.getCartoonData(searchAllRequestVO, libraryMap, results)

                );
        asyncHandleService.runSameWebTaskSync(tasks);
        //排序

        //筛除NFSW
        if (!isShowNsfw()) {
            List<Library> nsfwLibrary = libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0));
            List<Integer> nsfwLibraryIdList = nsfwLibrary
                    .stream()
                    .map(Library::getId)
                    .toList();
            List<ItemVO> resultFinal = results
                    .stream()
                    .peek(v -> v.setSourceList(v.getSourceList()
                            .stream()
                            .filter(vv -> nsfwLibraryIdList.contains(vv.getLibraryId()))
                            .toList()))
                    .filter(v -> CollectionUtils.isNotEmpty(v.getSourceList()))
                    .toList();
            return success(resultFinal);
        }
        return success(results);

    }

    private @NotNull Runnable getTvEpisodeData(SearchAllRequestVO searchAllRequestVO, Map<Integer, Library> libraryMap, Map<Integer, Tv> tvMap, Map<Integer, TvSeason> tvSeasonMap, List<ItemVO> results) {
        return () -> {
            if (searchAllRequestVO.getType() != null
                    && !Objects.equals(searchAllRequestVO.getType(), SearchItemTypeEnum.TV_EPISODE.getType())) {
                return;
            }
            TvEpisodeVO tvVO = new TvEpisodeVO();
            tvVO.setTitle(searchAllRequestVO.getKeyword());
            tvVO.setLibraryId(searchAllRequestVO.getLibraryId());
            Page<TvEpisode> tvEpisodePage = tvEpisodeService.selectPage(new Page<>(1, searchAllRequestVO.getType() == null ? 10 : 99999), tvVO);
            List<TvEpisode> tvEpisodeList = tvEpisodePage.getRecords();
            log.info("tvEpisodeList:{}", tvEpisodeList);
            List<ItemVO> list = tvEpisodeList
                    .stream()
                    .map(v -> {
                        ItemVO itemVO = new ItemVO();
                        itemVO.setId(v.getId());
                        itemVO.setTitle(v.getTitle());
                        itemVO.setType(SearchItemTypeEnum.TV_EPISODE.getType());
                        itemVO.setPosterVersion(v.getPosterVersion());
                        Library library = libraryMap.computeIfAbsent(v.getLibraryId(), libraryService::getById);
                        ItemVO.SourceVO sourceVO = ItemVO.SourceVO.from(library);
                        Tv tv = tvMap.computeIfAbsent(v.getTvId(), tvService::getById);
                        //电视剧名称
                        itemVO.setRemark(String.join("·", List.of(library.getName(), tv.getTitle())));
                        TvSeason tvSeason = tvSeasonMap.computeIfAbsent(v.getSeasonId(), tvSeasonService::getById);
                        //电视剧集数据
                        itemVO.setRemark2(String.join("·", List.of("第" + tvSeason.getNumber() + "季", "第" + v.getNumber() + "集")));
                        itemVO.setSourceList(List.of(sourceVO));
                        return itemVO;
                    })
                    .toList();
            results.addAll(list);
        };
    }

    private @NotNull Runnable getCartoonData(SearchAllRequestVO searchAllRequestVO, Map<Integer, Library> libraryMap, List<ItemVO> results) {
        return () -> {
            if (searchAllRequestVO.getType() != null
                    && !Objects.equals(searchAllRequestVO.getType(), SearchItemTypeEnum.CARTOON.getType())) {
                return;
            }
            CartoonVO cartoonVO = new CartoonVO();
            cartoonVO.setKeyword(searchAllRequestVO.getKeyword());
            cartoonVO.setIsSimpleData(true);
            cartoonVO.setLibraryId(searchAllRequestVO.getLibraryId());
            Page<Cartoon> cartoonPage = cartoonService.selectCartoonPage(new Page<>(1, searchAllRequestVO.getType() == null ? 10 : 99999), cartoonVO);
            List<Cartoon> cartoonList = cartoonPage.getRecords();
            log.info("cartoonList:{}", cartoonList);
            List<ItemVO> list = cartoonList
                    .stream()
                    .map(v -> {
                        ItemVO itemVO = new ItemVO();
                        itemVO.setId(v.getId());
                        itemVO.setTitle(v.getTitle());
                        itemVO.setType(SearchItemTypeEnum.CARTOON.getType());
                        itemVO.setPosterVersion(v.getCoverVersion());
                        Library library = libraryMap.computeIfAbsent(v.getLibraryId(), libraryService::getById);
                        ItemVO.SourceVO sourceVO = ItemVO.SourceVO.from(library);
                        itemVO.setRemark(library.getName());
                        itemVO.setSourceList(List.of(sourceVO));
                        return itemVO;
                    })
                    .toList();
            results.addAll(list);
        };
    }

    private @NotNull Runnable getTvData(SearchAllRequestVO searchAllRequestVO, Map<Integer, Library> libraryMap, List<ItemVO> results) {
        return () -> {
            if (searchAllRequestVO.getType() != null
                    && !Objects.equals(searchAllRequestVO.getType(), SearchItemTypeEnum.TV.getType())) {
                return;
            }
            TvVO tvVO = new TvVO();
            tvVO.setKeyword(searchAllRequestVO.getKeyword());
            tvVO.setIsSimpleData(true);
            tvVO.setLibraryId(searchAllRequestVO.getLibraryId());
            Page<Tv> tvPage = tvService.selectTvPage(new Page<>(1, searchAllRequestVO.getType() == null ? 10 : 99999), tvVO);
            List<Tv> tvList = tvPage.getRecords();
            log.info("tvList:{}", tvList);
            List<ItemVO> list = tvList
                    .stream()
                    .map(v -> {
                        ItemVO itemVO = new ItemVO();
                        itemVO.setId(v.getId());
                        itemVO.setTitle(v.getTitle());
                        itemVO.setType(SearchItemTypeEnum.TV.getType());
                        itemVO.setPosterVersion(v.getPosterVersion());
                        Library library = libraryMap.computeIfAbsent(v.getLibraryId(), libraryService::getById);
                        ItemVO.SourceVO sourceVO = ItemVO.SourceVO.from(library);
                        itemVO.setRemark(library.getName());
                        itemVO.setSourceList(List.of(sourceVO));
                        return itemVO;
                    })
                    .toList();
            results.addAll(list);
        };
    }

    private @NotNull Runnable getMovieData(SearchAllRequestVO searchAllRequestVO, Map<Integer, Library> libraryMap, List<ItemVO> results) {
        return () -> {
            if (searchAllRequestVO.getType() != null
                    && !Objects.equals(searchAllRequestVO.getType(), SearchItemTypeEnum.MOVIE.getType())) {
                return;
            }
            MovieVO movieVO = new MovieVO();
            movieVO.setKeyword(searchAllRequestVO.getKeyword());
            movieVO.setIsSimpleData(true);
            movieVO.setLibraryId(searchAllRequestVO.getLibraryId());
            Page<Movie> moviePage = movieService.selectMoviePage(new Page<>(1, searchAllRequestVO.getType() == null ? 10 : 99999), movieVO);
            List<Movie> movieList = moviePage.getRecords();
            log.info("movieList:{}", movieList);
            List<ItemVO> list = movieList
                    .stream()
                    .map(v -> {
                        ItemVO itemVO = new ItemVO();
                        itemVO.setId(v.getId());
                        itemVO.setTitle(v.getTitle());
                        itemVO.setType(SearchItemTypeEnum.MOVIE.getType());
                        itemVO.setPosterVersion(v.getPosterVersion());
                        Library library = libraryMap.computeIfAbsent(v.getLibraryId(), libraryService::getById);
                        ItemVO.SourceVO sourceVO = ItemVO.SourceVO.from(library);
                        itemVO.setRemark(library.getName());
                        itemVO.setSourceList(List.of(sourceVO));
                        return itemVO;
                    })
                    .toList();
            results.addAll(list);
        };
    }

    private @NotNull Runnable getCollectionData(SearchAllRequestVO searchAllRequestVO, Map<Integer, Library> libraryMap, List<ItemVO> results) {
        return () -> {
            if (searchAllRequestVO.getType() != null
                    && !Objects.equals(searchAllRequestVO.getType(), SearchItemTypeEnum.COLLECTION.getType())) {
                return;
            }
            List<Collections> collectionsList = collectionService.search(searchAllRequestVO.getKeyword(), searchAllRequestVO.getLibraryId(), searchAllRequestVO.getType() == null ? 5 : 99999);
            log.info("collectionsList:{}", collectionsList);
            List<ItemVO> list = collectionsList
                    .stream()
                    .map(v -> {
                        ItemVO itemVO = new ItemVO();
                        itemVO.setRemark("合集");
                        itemVO.setId(v.getId());
                        itemVO.setTitle(v.getName());
                        itemVO.setType(SearchItemTypeEnum.COLLECTION.getType());
                        itemVO.setPosterVersion(v.getPosterVersion());
                        itemVO.setQueryProperty2("collection");
                        itemVO.setQueryProperty2Value(v.getItemId());
                        itemVO.setQueryProperty2ValueName(v.getItemLabel());
                        Library library = libraryMap.computeIfAbsent(v.getLibraryId(), libraryService::getById);
                        ItemVO.SourceVO sourceVO = ItemVO.SourceVO.from(library);
                        itemVO.setSourceList(List.of(sourceVO));
                        return itemVO;
                    })
                    .toList();
            results.addAll(list);
        };
    }

    private @NotNull Runnable getAuthorData(SearchAllRequestVO searchAllRequestVO, Map<Integer, Library> libraryMap, List<ItemVO> results) {
        return () -> {
            if (searchAllRequestVO.getType() != null
                    && !Objects.equals(searchAllRequestVO.getType(), SearchItemTypeEnum.AUTHOR.getType())) {
                return;
            }
            List<Author> authors = authorService.search(searchAllRequestVO.getKeyword(), searchAllRequestVO.getLibraryId(), searchAllRequestVO.getType() == null ? 5 : 99999);
            log.info("authors:{}", authors);
            List<ItemVO> list = authors
                    .stream()
                    .map(v -> {
                        ItemVO itemVO = new ItemVO();
                        String[] libraryIdArr = StringUtils.split(v.getLibraryIds(), ",");
                        if (libraryIdArr == null) {
                            log.error("异常的数据:{}", JsonUtils.toJson(v));
                            return null;
                        }
                        itemVO.setRemark("作者");
                        itemVO.setTitle(v.getName());
                        itemVO.setType(SearchItemTypeEnum.AUTHOR.getType());
                        itemVO.setQueryProperty2("author");
                        itemVO.setQueryProperty2Value(v.getItemId());
                        itemVO.setQueryProperty2ValueName(v.getItemLabel());
                        List<ItemVO.SourceVO> sourceList = Arrays
                                .stream(libraryIdArr)
                                .map(Integer::parseInt)
                                .map(libraryId -> {
                                    Library library = libraryMap.computeIfAbsent(libraryId, libraryService::getById);
                                    return ItemVO.SourceVO.from(library);
                                })
                                .toList();

                        itemVO.setSourceList(sourceList);

                        return itemVO;
                    })
                    .filter(Objects::nonNull)
                    .toList();
            results.addAll(list);
        };
    }

    private @NotNull Runnable getActorData(SearchAllRequestVO searchAllRequestVO, Map<Integer, Library> libraryMap, List<ItemVO> results) {
        return () -> {
            if (searchAllRequestVO.getType() != null
                    && !Objects.equals(searchAllRequestVO.getType(), SearchItemTypeEnum.ACTOR.getType())) {
                return;
            }
            List<Actor> actors = actorService.search(searchAllRequestVO.getKeyword(), searchAllRequestVO.getLibraryId(), searchAllRequestVO.getType() == null ? 5 : 99999);
            log.info("actors:{}", actors);
            List<ItemVO> list = actors
                    .stream()
                    .map(v -> {
                        ItemVO itemVO = new ItemVO();
                        String[] libraryIdArr = StringUtils.split(v.getLibraryIds(), ",");
                        if (libraryIdArr == null) {
                            log.error("异常的数据:{}", JsonUtils.toJson(v));
                            return null;
                        }
                        itemVO.setRemark("演员");
                        itemVO.setTitle(v.getName());
                        itemVO.setType(SearchItemTypeEnum.ACTOR.getType());
                        itemVO.setId(v.getId());
                        itemVO.setQueryProperty2("actor");
                        itemVO.setQueryProperty2Value(v.getItemId());
                        itemVO.setQueryProperty2ValueName(v.getItemLabel());
                        itemVO.setPosterVersion(v.getThumbVersion());
                        List<ItemVO.SourceVO> sourceList = Arrays
                                .stream(libraryIdArr)
                                .map(Integer::parseInt)
                                .map(libraryId -> {
                                    Library library = libraryMap.computeIfAbsent(libraryId, libraryService::getById);
                                    return ItemVO.SourceVO.from(library);
                                })
                                .toList();

                        itemVO.setSourceList(sourceList);

                        return itemVO;
                    })
                    .filter(Objects::nonNull)
                    .toList();
            results.addAll(list);
        };
    }

    private @NotNull Runnable getTagData(SearchAllRequestVO searchAllRequestVO, Map<Integer, Library> libraryMap, List<ItemVO> results) {
        return () -> {
            if (searchAllRequestVO.getType() != null
                    && !Objects.equals(searchAllRequestVO.getType(), SearchItemTypeEnum.TAG.getType())) {
                return;
            }
            List<Tag> tags = tagService.search(searchAllRequestVO.getKeyword(), searchAllRequestVO.getLibraryId(), searchAllRequestVO.getType() == null ? 5 : 99999);
            log.info("tags:{}", tags);
            List<ItemVO> list = tags
                    .stream()
                    .map(v -> {
                        ItemVO itemVO = new ItemVO();
                        String[] libraryIdArr = StringUtils.split(v.getLibraryIds(), ",");
                        if (libraryIdArr == null) {
                            log.error("异常的数据:{}", JsonUtils.toJson(v));
                            return null;
                        }
                        itemVO.setRemark("标签");
                        itemVO.setTitle(v.getTag());
                        itemVO.setType(SearchItemTypeEnum.TAG.getType());
                        itemVO.setQueryProperty2("tag");
                        itemVO.setQueryProperty2Value(v.getItemId());
                        itemVO.setQueryProperty2ValueName(v.getItemLabel());
                        List<ItemVO.SourceVO> sourceList = Arrays
                                .stream(libraryIdArr)
                                .map(Integer::parseInt)
                                .map(libraryId -> {
                                    Library library = libraryMap.computeIfAbsent(libraryId, libraryService::getById);
                                    return ItemVO.SourceVO.from(library);
                                })
                                .toList();

                        itemVO.setSourceList(sourceList);

                        return itemVO;
                    })
                    .filter(Objects::nonNull)
                    .toList();
            results.addAll(list);
        };
    }

    private @NotNull Runnable getGenreData(SearchAllRequestVO searchAllRequestVO, Map<Integer, Library> libraryMap, List<ItemVO> results) {
        return () -> {
            if (searchAllRequestVO.getType() != null && !Objects.equals(searchAllRequestVO.getType(), SearchItemTypeEnum.GENRE.getType())) {
                return;
            }
            List<Genre> genres = genreService.search(searchAllRequestVO.getKeyword(), searchAllRequestVO.getLibraryId(), searchAllRequestVO.getType() == null ? 5 : 99999);
            log.info("genres:{}", genres);
            List<ItemVO> list = genres
                    .stream()
                    .filter(Objects::nonNull)
                    .map(v -> {
                        ItemVO itemVO = new ItemVO();
                        String[] libraryIdArr = StringUtils.split(v.getLibraryIds(), ",");
                        if (libraryIdArr == null) {
                            log.error("异常的数据:{}", JsonUtils.toJson(v));
                            return null;
                        }
                        itemVO.setRemark("分类");
                        itemVO.setTitle(v.getGenre());
                        itemVO.setType(SearchItemTypeEnum.GENRE.getType());
                        itemVO.setQueryProperty2("genre");
                        itemVO.setQueryProperty2Value(v.getItemId());
                        itemVO.setQueryProperty2ValueName(v.getItemLabel());
                        List<ItemVO.SourceVO> sourceList = Arrays
                                .stream(libraryIdArr)
                                .map(Integer::parseInt)
                                .map(libraryId -> {
                                    Library library = libraryMap.computeIfAbsent(libraryId, libraryService::getById);
                                    return ItemVO.SourceVO.from(library);
                                })
                                .toList();

                        itemVO.setSourceList(sourceList);

                        return itemVO;
                    })
                    .filter(Objects::nonNull)
                    .toList();
            results.addAll(list);
        };
    }


    /**
     * 生成文件夹略缩图相关集合
     */
    @ModifyData
    @PostMapping("generateDirectoryThumb")
    public Result<String> generateDirectoryThumb(@RequestBody @Validated GenerateDirectoryThumbVO generateDirectoryThumbVO) {
        List<Collections> collections = collectionService.selectByLibraryIdAndTypeAndInName(generateDirectoryThumbVO.getLibraryId(), CollectionTypeEnum.DIRECTORY, java.util.Collections.singletonList(generateDirectoryThumbVO.getFilePath()));
        if (!CollectionUtils.isEmpty(collections)) {
            return success(collections.get(0).getThumbResourceUuid());
        }

        Collections collection = collectionService.newDirectoryCollection(generateDirectoryThumbVO.getLibraryId(), generateDirectoryThumbVO.getFilePath());

        return success(collection.getThumbResourceUuid());

    }


    @PostMapping("directoryAndEntity")
    public Result<LibraryDirectoryAndEntityResponseVO> directoryAndEntity(@RequestBody @Validated DirectoryAndEntityRequestVO directoryAndEntityRequestVO) {
        Library library = libraryService.getById(directoryAndEntityRequestVO.getLibraryId());
        LibraryDirectoryAndEntityResponseVO libraryDirectoryAndEntityResponseVO = new LibraryDirectoryAndEntityResponseVO();


        //当前目录下的文件夹
        List<String> filePathList;
        List<String> currentFilePathList;

        if (StringUtils.isEmpty(directoryAndEntityRequestVO.getFilePath())) {

            Set<String> filePathSet = new HashSet<>();
            List<List<String>> collect = library.getFilePathList()
                    .stream().map(v -> Arrays.stream(Objects.requireNonNull(new File(v).listFiles(File::isDirectory))).map(File::getAbsolutePath).distinct().toList())
                    .toList();


            collect.forEach(filePathSet::addAll);
            filePathList = filePathSet.stream().toList();

            currentFilePathList = library.getFilePathList();

        } else {
            currentFilePathList = java.util.Collections.singletonList(directoryAndEntityRequestVO.getFilePath());
            filePathList = Arrays.stream(Objects.requireNonNull(new File(directoryAndEntityRequestVO.getFilePath()).listFiles(File::isDirectory))).map(File::getAbsolutePath).toList();
        }

        List<Collections> collectionsList = collectionService.selectByLibraryIdAndTypeAndInName(directoryAndEntityRequestVO.getLibraryId(), CollectionTypeEnum.DIRECTORY, filePathList);

        switch (library.getTypeEnum()) {
            case MOVIE -> {
                MovieVO movieVO = new MovieVO();
                movieVO.setParentFilePathList(currentFilePathList);
                movieVO.setLibraryId(library.getId());
                List<Movie> moviePage = movieService.selectMovieList(movieVO);


                libraryDirectoryAndEntityResponseVO.setMovieList(moviePage.stream().map(MovieListResponseVO::from).collect(Collectors.toList()));
                libraryDirectoryAndEntityResponseVO.setFilePathList(filePathList
                        .stream()
                        .sorted()
                        .map(FilePathListResponseVO::from)
                        .peek(v -> collectionsList.stream().filter(vv -> StringUtils.equalsIgnoreCase(vv.getName(), v.getFilePath())).findAny().ifPresent(vv -> v.setUuid(vv.getThumbResourceUuid())))
                        .toList());

            }
            case CARTOON -> {
                CartoonVO cartoonVO = new CartoonVO();
                cartoonVO.setParentFilePathList(currentFilePathList);
                cartoonVO.setLibraryId(library.getId());

                List<Cartoon> cartoonList = cartoonService.selectCartoonList(cartoonVO);
                libraryDirectoryAndEntityResponseVO.setCartoonList(cartoonList.stream().map(CartoonListResponseVO::from).collect(Collectors.toList()));
                libraryDirectoryAndEntityResponseVO.setFilePathList(filePathList
                        .stream()
                        .sorted()
                        .map(FilePathListResponseVO::from)
                        .peek(v -> collectionsList.stream().filter(vv -> StringUtils.equalsIgnoreCase(vv.getName(), v.getFilePath())).findAny().ifPresent(vv -> v.setUuid(vv.getThumbResourceUuid())))
                        .toList());

            }
        }


        return success(libraryDirectoryAndEntityResponseVO);
    }


    @PostMapping("update")
    @ModifyData
    public Result<Void> update(@RequestBody @Validated LibraryUpdateRequestVO libraryUpdateRequestVO) {
        Library library = BeanUtils.copy(libraryUpdateRequestVO, Library.class);
        if (libraryUpdateRequestVO.getFilePathList() != null) {
            library.setFilePath(StringUtils.join(libraryUpdateRequestVO.getFilePathList(), ","));
        }
        libraryService.updateById(library);
        return success();
    }

    @PostMapping("add")
    @ModifyData
    public Result<Void> add(@RequestBody @Validated LibraryAddRequestVO libraryAddRequestVO) {
        Library library = BeanUtils.copy(libraryAddRequestVO, Library.class);
        library.setFilePath(StringUtils.join(libraryAddRequestVO.getFilePathList(), ","));
        libraryService.save(library);
        libraryService.scan(library.getId());
        return success();
    }


    @PostMapping("scan/{id}")
    @ModifyData
    public Result<Void> scan(@PathVariable Integer id) {
        libraryService.scan(id);
        return success();
    }

    @PostMapping("file/upload")
    @ModifyData
    public Result<Void> upload(@RequestParam("file") MultipartFile file, Integer libraryId, String fileName) throws IOException {
        log.info("fileName is {},", fileName);
        Library library = libraryService.getById(libraryId);
        File destFile = new File(library.getDestUploadFilePath(), fileName);

        if (destFile.exists()) {
            destFile = new File(library.getDestUploadFilePath(), "upload-" + fileName);
        }
        log.info("dest file is {}", destFile.getAbsolutePath());
        FileUtils.mkdirDirectory(destFile.getParentFile());
        try {
            file.transferTo(destFile);
            if (!destFile.exists()) {
                throw new RuntimeException("文件上传失败");
            }
            switch (library.getTypeEnum()) {
                case MOVIE -> {
                    if (FileUtils.isVideo(destFile)) {
                        asyncHandleService.newMovie(libraryId, destFile);
                    } else {
                        asyncHandleService.newMovieFile(libraryId, destFile);
                    }
                }
                case CARTOON -> {

                }

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return success();
    }

    /**
     * 获取所有tag
     */
    @PostMapping("tag/list")
    public Result<List<Tag>> tagList(@RequestBody TagVO tagVO) {

        if (!this.isShowNsfw()) {
            tagVO.setLibraryIdList(libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0)).stream().map(Library::getId).toList());
        }
        return success(tagService.list(tagVO));
    }

    /**
     * 获取所有genre
     */
    @PostMapping("genre/list")
    public Result<List<Genre>> list(@RequestBody GenreVO genreVO) {
        if (!this.isShowNsfw()) {
            genreVO.setLibraryIdList(libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0)).stream().map(Library::getId).toList());
        }
        return success(genreService.list(genreVO));
    }


    /**
     * 获取所有studio
     */
    @PostMapping("studio/list")
    public Result<List<Studio>> list(@RequestBody StudioVO studioVO) {

        return success(studioService.list(studioVO));
    }

    @PostMapping({"actor/list", "producer/list"})
    public Result<List<Actor>> actorList(@RequestBody ActorVO producerVO) {
        producerVO.setUserId(this.getUserId());
        return success(actorService.list(producerVO));
    }

    @PostMapping({"actor/page"})
    public Result<PageResultVO<ActorListResponseVO>> actorPage(@RequestBody @Validated ActorPageRequestVO actorPageRequestVO) {
        Page<Actor> actorPage = new Page<>(actorPageRequestVO.getPage(), actorPageRequestVO.getPageSize());
        ActorVO actorVO = BeanUtils.copy(actorPageRequestVO, ActorVO.class);
        actorVO.setIsCast(true);
        actorVO.setUserId(this.getUserId());
        Page<Actor> actorPageRes = actorService.selectPage(actorPage, actorVO);
        return success(new PageResultVO<>(actorPageRes.getRecords().stream()
                .peek(v -> this.setExtendProperty(v, actorPageRequestVO))
                .map(ActorListResponseVO::from).toList(), actorPageRes.getTotal()));
    }

    private void setExtendProperty(Actor actor, ActorPageRequestVO actorPageRequestVO) {
        ActorOrderTypeEnum parse = ActorOrderTypeEnum.parse(actorPageRequestVO.getOrderType());
        if (parse == null) {
            return;
        }
        actor.setExtendPropertyType(parse.type);
        switch (parse) {
            case CreateTime -> actor.setExtendProperty(DateUtils.formatSince(actor.getCreateTime()));
            case UpdateTime -> actor.setExtendProperty(DateUtils.formatSince(actor.getUpdateTime()));
            case UserAvgRate -> actor.setExtendProperty(actor.getUserAvgRate());
            case Year -> {
                if (StringUtils.isNotEmpty(actor.getBirthday())) {
                    try {
                        actor.setExtendProperty(DateUtils.yearsBetween(new Date(), DateUtils.parse(actor.getBirthday())) + "岁");
                    } catch (Exception e) {
//                        log.error("error is ", e);
                    }
                }
//                actor.setExtendProperty(actor.getBirthday());

            }
            case Cup -> {
                if (StringUtils.isNotEmpty(actor.getCup())) {
                    actor.setExtendProperty(actor.getCup() + "罩杯");
                }

            }
            case Waist -> {
                if (actor.getWaist() != null) {
                    actor.setExtendProperty(actor.getWaist() + "cm");
                }

            }
            case PlaceOfBirth -> {
                actor.setExtendProperty(actor.getPlaceOfBirth());

            }
            case Bust -> {
                if (actor.getBust() != null) {
                    actor.setExtendProperty(actor.getBust() + "cm");
                }

            }
            case Hips -> {
                if (actor.getHips() != null) {

                    actor.setExtendProperty(actor.getHips() + "cm");
                }

            }
            case MovieAmount -> {
                if (actor.getMovieAmount() != null) {
                    actor.setExtendProperty(actor.getMovieAmount() + "部");
                }
            }
        }
    }


    /**
     * 获取所有分辨率
     */
    @PostMapping("resolution/list")
    public Result<List<ResolutionItemVO>> resolutionList(@RequestBody ResolutionItemRequestVO resolutionItemRequestVO) {

        List<ResolutionItemVO> list = Arrays.stream(ResolutionEnum.values())
                .map(ResolutionItemVO::from)
                .sorted((a, b) -> Math.toIntExact(b.getResolution() - a.getResolution())).toList();

        return success(list);
    }

    /**
     * 获取所有filePath
     */
    @PostMapping("filePath/list")
    public Result<List<StringStringSelectItem>> list(@RequestBody FilePathRequestVO filePathRequestVO) {
        Library library = libraryService.getById(filePathRequestVO.getLibraryId());
        switch (library.getTypeEnum()) {
            case MOVIE -> {
                List<Movie> list = movieService.list(new QueryWrapper<Movie>()
                        .select("parent_file_path")
                        .eq("library_id", filePathRequestVO.getLibraryId())
                        .like("parent_file_path", filePathRequestVO.getKeyword())
                        .groupBy("parent_file_path")
                        .orderByDesc("count(1)"));
                Result<List<StringStringSelectItem>> success = success(list.stream().filter(Objects::nonNull).map(Movie::getParentFilePath).map(StringStringSelectItem::new).toList());
                return success;
            }
            case CARTOON -> {
                List<Cartoon> list = cartoonService.list(new QueryWrapper<Cartoon>()
                        .select("parent_file_path")
                        .eq("library_id", filePathRequestVO.getLibraryId())
                        .like("parent_file_path", filePathRequestVO.getKeyword())
                        .groupBy("parent_file_path")
                        .orderByDesc("count(1)"));
                Result<List<StringStringSelectItem>> success = success(list.stream().filter(Objects::nonNull).map(Cartoon::getParentFilePath).map(StringStringSelectItem::new).toList());
                return success;
            }
            default -> throw new RuntimeException("暂未实现");
        }

    }

    /**
     * 高级查询选项
     */
    @PostMapping("optionalQuery/options/list/{libraryId}")
    public Result<List<OptionalQueryOptions>> optionalQueryOptionsList(@PathVariable Integer libraryId) throws IOException {
        Library library = libraryService.getById(libraryId);
        String filePath;
        switch (library.getTypeEnum()) {
            case MOVIE -> filePath = "movie_optional_query_option.json";
            case CARTOON -> filePath = "cartoon_optional_query_option.json";
            case TV -> filePath = "tv_optional_query_option.json";
            default -> throw new RuntimeException("未知的类型");
        }
        ClassPathResource classPathResource = new ClassPathResource(filePath);
        try (InputStream inputStream = classPathResource.getInputStream()) {
            String optionsJson = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
            return success(JsonUtils.parse(optionsJson, new TypeReference<List<OptionalQueryOptions>>() {
            }));
        }
    }

    /**
     * 属性列表
     */
    @PostMapping("property/{property}")
    public Result<List<? extends SelectItem<?>>> propertyOptional(@PathVariable String property, @RequestBody @Validated PropertyRequestVO propertyRequestVO) {
        Library library = libraryService.getById(propertyRequestVO.getLibraryId());
        switch (property) {
            case "genre" -> {
                return success(genreService.list(BeanUtils.copy(propertyRequestVO, GenreVO.class)));
            }
            case "year" -> {
                switch (library.getTypeEnum()) {
                    case MOVIE -> {
                        return success(movieService.getYearList(propertyRequestVO.getLibraryId()).stream().map(StringSelectItem::new).toList());
                    }
                    case TV -> {
                        return success(tvService.getYearList(propertyRequestVO.getLibraryId()).stream().map(StringSelectItem::new).toList());

                    }
                    default -> throw new RuntimeException("未知的类型");
                }
            }
            case "years" -> {
                switch (library.getTypeEnum()) {
                    case MOVIE -> {
                        return success(movieService.getYearsList(propertyRequestVO.getLibraryId()).stream()
                                .filter(v -> !StringUtils.equalsIgnoreCase(v, "unk"))
                                .map(v -> v + "0s").map(StringSelectItem::new).toList());
                    }
                    case TV -> {
                        return success(tvService.getYearsList(propertyRequestVO.getLibraryId()).stream().filter(v -> !StringUtils.equalsIgnoreCase(v, "unk")).map(v -> v + "0s").map(StringSelectItem::new).toList());

                    }
                    default -> throw new RuntimeException("未知的类型");
                }
            }
            //TODO
            case "mpaa" -> {
                switch (library.getTypeEnum()) {
                    case MOVIE -> {
                        return success(movieService.getMpaaList(propertyRequestVO.getLibraryId()).stream().map(StringSelectItem::new).toList());

                    }
                    case TV -> {
                        return success(tvService.getMpaaList(propertyRequestVO.getLibraryId()).stream().map(StringSelectItem::new).toList());
                    }
                    default -> throw new RuntimeException("未知的类型");
                }
            }
            case "collection" -> {
                return success(collectionService.selectByLibraryId(propertyRequestVO.getLibraryId()));
            }
            case "director" -> {
                ActorVO copy = BeanUtils.copy(propertyRequestVO, ActorVO.class);
                copy.setIsDirector(true);
                return success(actorService.list(copy).stream().map(WrapSelectItem::new).toList());
            }

            case "writer" -> {
                ActorVO copy = BeanUtils.copy(propertyRequestVO, ActorVO.class);
                copy.setIsWriter(true);
                return success(actorService.list(copy).stream().map(WrapSelectItem::new).toList());
            }
            case "actor" -> {
                ActorVO copy = BeanUtils.copy(propertyRequestVO, ActorVO.class);
                copy.setIsCast(true);
                List<WrapSelectItem<Integer>> list = actorService.list(copy).stream().map(WrapSelectItem::new).toList();
                return success(list);
            }

            case "producer" -> {
                ActorVO copy = BeanUtils.copy(propertyRequestVO, ActorVO.class);
                copy.setIsProducer(true);
                return success(actorService.list(copy).stream().map(WrapSelectItem::new).toList());
            }
            case "author" -> {
                AuthorVO copy = BeanUtils.copy(propertyRequestVO, AuthorVO.class);
                return success(authorService.list(copy).stream().map(WrapSelectItem::new).toList());
            }

            case "country" -> {
                return success(movieService.getCountryList(propertyRequestVO.getLibraryId())
                        .stream()
                        .map(v -> new SelectItem<String>() {
                            @Override
                            public String getItemLabel() {
                                return BaseDataService.getChinese(v);
                            }

                            @Override
                            public String getItemId() {
                                return v;
                            }
                        })
                        .map(WrapSelectItem::new)
                        .toList());
            }
            case "studio" -> {
                return success(studioService.list(BeanUtils.copy(propertyRequestVO, StudioVO.class)).stream().map(WrapSelectItem::new).toList());
            }
            case "tag" -> {
                return success(tagService.list(BeanUtils.copy(propertyRequestVO, TagVO.class)).stream().map(WrapSelectItem::new).toList());
            }
            //目录
            case "filePath" -> {
                switch (library.getTypeEnum()) {
                    case MOVIE -> {
                        List<Movie> list = movieService.list(new QueryWrapper<Movie>()
                                .select("parent_file_path")
                                .eq("library_id", propertyRequestVO.getLibraryId())
                                .groupBy("parent_file_path")
                                .orderByDesc("count(1)"));
                        return success(list.stream().filter(Objects::nonNull).map(Movie::getParentFilePath).map(StringStringSelectItem::new).toList());
                    }
                    case CARTOON -> {
                        List<Cartoon> list = cartoonService.list(new QueryWrapper<Cartoon>()
                                .select("parent_file_path")
                                .eq("library_id", propertyRequestVO.getLibraryId())
                                .groupBy("parent_file_path")
                                .orderByDesc("count(1)"));
                        return success(list.stream().filter(Objects::nonNull).map(Cartoon::getParentFilePath).map(StringStringSelectItem::new).toList());
                    }
                    default -> throw new RuntimeException("未知的类型");
                }

            }
            //TODO 分辨率
            case "resolution" -> {
                return success(movieService.getResolutionList(propertyRequestVO.getLibraryId())
                        .stream()
                        .map(v -> ResolutionEnum.getResolutionPretty(v.getWidth(), v.getHeight()))
                        .distinct()
                        .map(v -> new SelectItem<String>() {
                            @Override
                            public String getItemLabel() {
                                return v;
                            }

                            @Override
                            public String getItemId() {
                                return v;
                            }
                        })
                        .toList());
            }
            default -> throw new RuntimeException("未知的类型");
        }


    }

    @PostMapping("queryMeta")
    public Result<QueryMetaResponseVO> queryMeta(@RequestBody @Validated QueryMetaRequestVO queryMetaRequestVO) throws IOException {
        QueryMetaResponseVO queryMetaResponseVO = new QueryMetaResponseVO();
        Library library = libraryService.getById(queryMetaRequestVO.getLibraryId());
        Boolean isNsfw = Objects.equals(library.getNsfw(), 1);
        String fileName;
        switch (queryMetaRequestVO.getType()) {
            case "tv" -> {
                List<QueryOrderSelectVO> list = Arrays.stream(TvOrderTypeEnum.values())
                        .filter(v -> !v.nsfw || isNsfw)
                        .map(QueryOrderSelectVO::from).toList();
                queryMetaResponseVO.setOrderList(list);
                fileName = "tv_query_option.json";

            }
            case "movie" -> {
                List<QueryOrderSelectVO> list = Arrays.stream(MovieOrderTypeEnum.values())
                        .filter(v -> !v.nsfw || isNsfw)
                        .map(QueryOrderSelectVO::from).toList();
                queryMetaResponseVO.setOrderList(list);
                fileName = "movie_query_option.json";

            }
            case "cartoon" -> {
                List<QueryOrderSelectVO> list = Arrays.stream(CartoonOrderTypeEnum.values())
                        .filter(v -> !v.nsfw || isNsfw)
                        .map(QueryOrderSelectVO::from).toList();
                queryMetaResponseVO.setOrderList(list);
                fileName = "cartoon_query_option.json";
            }
            case "collection" -> {
                List<QueryOrderSelectVO> list = Arrays.stream(CollectionOrderTypeEnum.values()).map(QueryOrderSelectVO::from).toList();
                queryMetaResponseVO.setOrderList(list);

                fileName = "collection_query_option.json";
            }
            case "actor" -> {
                List<QueryOrderSelectVO> list = Arrays.stream(ActorOrderTypeEnum.values())
                        .filter(v -> !v.nsfw || isNsfw)
                        .map(QueryOrderSelectVO::from).toList();
                queryMetaResponseVO.setOrderList(list);
                fileName = "actor_query_option.json";
            }
            case "favoriteCartoonPage" -> fileName = "favorite_cartoon_page_query_option.json";
            case "favoritePreview" -> fileName = "favorite_preview_query_option.json";
            case "repeatMovie" -> fileName = "repeat_movie_query_option.json";
            default -> throw new RuntimeException("未知的类型");
        }

        ClassPathResource classPathResource = new ClassPathResource(fileName);
        try (InputStream inputStream = classPathResource.getInputStream()) {
            String optionsJson = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
            QueryMetaResponseVO.PropertyQueryVO parse = JsonUtils.parse(optionsJson, QueryMetaResponseVO.PropertyQueryVO.class);
            queryMetaResponseVO.setPropertyQuery(parse);
            return success(queryMetaResponseVO);
        }

    }


}
