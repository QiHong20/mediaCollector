package com.qihong.ftp;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.*;
import com.qihong.model.enums.BackupFileTypeEnum;
import com.qihong.model.enums.CartoonFileTypeEnum;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.vo.ActorVO;
import com.qihong.model.vo.CartoonVO;
import com.qihong.model.vo.MovieVO;
import com.qihong.service.*;
import com.qihong.service.impl.ResourceServiceImpl;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.ftpserver.ftplet.FtpFile;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class VirtualFtpFile implements FtpFile {

    private Boolean isDirectory = false;
    private Boolean isPdfCartoon = false;

    private String fileName;

    private Long fileSize = 0L;

    private String uuid;


    private Boolean isCartoonPage = false;

//    public VirtualFtpFile(String fileName, Boolean isDirectory) {
//        this.fileName = fileName;
//        this.isDirectory = isDirectory;
//    }


    private static VirtualFtpFile from(Cartoon cartoon) {
        VirtualFtpFile virtualFtpFile = new VirtualFtpFile();
        virtualFtpFile.isPdfCartoon = true;
        virtualFtpFile.fileName = cartoon.getTitle() + ".pdf";
        if (cartoon.getFileSize() != null) {
            virtualFtpFile.fileSize = cartoon.getFileSize();
        } else {
            virtualFtpFile.fileSize = 1L;
        }
        virtualFtpFile.uuid = cartoon.getId().toString();
        return virtualFtpFile;
    }

    public static VirtualFtpFile from(CartoonPage cartoonPage) {

        VirtualFtpFile virtualFtpFile = new VirtualFtpFile();
        virtualFtpFile.isCartoonPage = true;
        virtualFtpFile.fileName = cartoonPage.getFileName();
        if (cartoonPage.getFileSize() != null) {
            virtualFtpFile.fileSize = cartoonPage.getFileSize();
        } else {
            virtualFtpFile.fileSize = 1L;
        }
        virtualFtpFile.uuid = cartoonPage.getUuid();
        return virtualFtpFile;
    }

    public static VirtualFtpFile from(MovieFile movieFile) {
        VirtualFtpFile virtualFtpFile = new VirtualFtpFile();
        switch (movieFile.getMovieFileType()) {
            case POSTER -> {
                virtualFtpFile.fileName = "poster.jpg";
            }
            case BACKGROUND -> {
                virtualFtpFile.fileName = "background.jpg";
            }
            case JACKET_IMG -> {
                virtualFtpFile.fileName = "jacketImg.jpg";
            }
            default -> {
                virtualFtpFile.fileName = movieFile.getFileName();
            }
        }
        if (movieFile.getFileSize() != null) {
            virtualFtpFile.fileSize = movieFile.getFileSize();
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            Resource byUuid = resourceService.getByUuid(movieFile.getUuid());
            if (byUuid != null) {
                virtualFtpFile.fileSize = byUuid.getFileSize();
            } else {
                virtualFtpFile.fileSize = 0L;
            }


        }
        virtualFtpFile.uuid = movieFile.getUuid();
        return virtualFtpFile;
    }

    public static VirtualFtpFile directory(String directory) {


        VirtualFtpFile virtualFtpFile = new VirtualFtpFile();
        try {
            virtualFtpFile.fileName = URLDecoder.decode(directory, StandardCharsets.UTF_8);
        } catch (Exception e) {
            virtualFtpFile.fileName = URLDecoder.decode(directory, StandardCharsets.UTF_8);
        }
        virtualFtpFile.isDirectory = true;
        return virtualFtpFile;
    }

    @Override
    public String getAbsolutePath() {
        String fullName = fileName;
        int filelen = fullName.length();
        if ((filelen != 1) && (fullName.charAt(filelen - 1) == '/')) {
            fullName = fullName.substring(0, filelen - 1);
        }

        return fullName;
    }

    @Override
    public String getName() {
        return fileName;
    }

    @Override
    public boolean isHidden() {
        return false;
    }

    @Override
    public boolean isDirectory() {
        return isDirectory;
    }

    @Override
    public boolean isFile() {
        return !isDirectory;
    }

    @Override
    public boolean doesExist() {
        return true;
    }

    @Override
    public boolean isReadable() {
        return true;
    }

    @Override
    public boolean isWritable() {
        return false;
    }

    @Override
    public boolean isRemovable() {
        return false;
    }

    @Override
    public String getOwnerName() {
        return "user";
    }

    @Override
    public String getGroupName() {
        return "group";
    }

    @Override
    public int getLinkCount() {
        return isDirectory() ? 3 : 1;
    }

    @Override
    public long getLastModified() {
        return new Date().getTime();
    }

    @Override
    public boolean setLastModified(long time) {
        return false;
    }

    @Override
    public long getSize() {
        return fileSize;
    }

    @Override
    public Object getPhysicalFile() {
        return null;
    }

    @Override
    public boolean mkdir() {
        return false;
    }

    @Override
    public boolean delete() {
        return false;
    }

    @Override
    public boolean move(FtpFile destination) {
        return false;
    }

    /**
     * 获取文件夹内列表
     *
     * @return
     */
    @Override
    public List<? extends FtpFile> listFiles() {
        ILibraryService libraryService = SpringContextUtils.getBean(ILibraryService.class);

        if (StringUtils.equalsAnyIgnoreCase(this.fileName, "/") || StringUtils.equalsAnyIgnoreCase(this.fileName, "./")) {
            //TODO 返回库列表
            //TODO 按照用户权限返回


            //TODO 判断是否是nsfw

//            List<Library> list = libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0));
            List<Library> list = libraryService.list();
//            List<Library> list = libraryService.list();
            return list.stream().map(v -> VirtualFtpFile.directory(v.getName())).toList();
        } else {
            //按照库
            //文件夹 演员、年份、导演、标签、年代、国家、文件夹（存储的文件）、
            //文件 电影、字幕、海报
            log.info("返回文件夹:{} 文件", this.fileName);
            String[] pathArr = this.fileName.split("\\/");
            Library library = libraryService.getByName(pathArr[1]);

            switch (library.getTypeEnum()) {
                case MOVIE -> {
                    return this.getMovieLibraryDirectory(pathArr, library);
                }
                case CARTOON -> {
                    return this.getCartoonLibraryDirectory(pathArr, library);

                }
                default -> {
                    return new ArrayList<>();
                }

            }


        }


    }


    private List<VirtualFtpFile> getCartoonLibraryDirectory(String[] pathArr, Library library) {

        int pathLength = pathArr.length;
        if (pathLength == 2) {
            List<VirtualFtpFile> files = new ArrayList<>();

            files.add(VirtualFtpFile.directory("作者"));
            files.add(VirtualFtpFile.directory("标签"));
            files.add(VirtualFtpFile.directory("全部"));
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
                    ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
                    CartoonVO cartoonVO = new CartoonVO();
                    cartoonVO.setLibraryId(library.getId());
                    cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
//TODO                    cartoonVO.setUserId(this.getUserId());
                    cartoonVO.setIsSimpleData(true);
                    return cartoonService.selectCartoonList(cartoonVO)
                            .stream()
                            .map(v -> VirtualFtpFile.directory(v.getTitle()))
                            .toList();
                } else if (pathLength == 4 || pathLength == 5) {

                    //TODO 判断是不是主漫画


                    String cartoonName = pathArr[3];
                    ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);

                    Cartoon cartoon = cartoonService.getByLibraryIdAndTitle(library.getId(), cartoonName);
                    if (cartoon == null) {
                        return new ArrayList<>();
                    }
                    if (cartoon.getTypeEnum() == CartoonTypeEnum.EPISODE
                            || cartoon.getTypeEnum() == CartoonTypeEnum.NORMAL
                            || pathLength == 5) {
                        ICartoonPageService cartoonPageService = SpringContextUtils.getBean(ICartoonPageService.class);
                        if (pathLength == 5) {
                            cartoon = cartoonService.getByLibraryIdAndTitle(library.getId(), pathArr[4]);
                        }
                        if (cartoon == null) {
                            return new ArrayList<>();
                        }

                        if (cartoon.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
                            return List.of(VirtualFtpFile.from(cartoon));
                        } else {
                            //获取影片文件
                            List<CartoonPage> cartoonPageList = cartoonPageService.selectByCartoonId(cartoon.getId());

                            return cartoonPageList
                                    .stream()
                                    .map(VirtualFtpFile::from)
                                    .toList();
                        }


                    } else {
                        //主漫画
                        return cartoonService.selectByParentId(cartoon.getId())
                                .stream()
                                .map(v -> {
                                    if (v.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
                                        return VirtualFtpFile.from(v);
                                    }
                                    return VirtualFtpFile.directory(v.getTitle());
                                })
                                .toList();
                    }


                }

            }
        }
        return new ArrayList<>();

    }


    private List<VirtualFtpFile> getMovieLibraryDirectory(String[] pathArr, Library library) {
        List<VirtualFtpFile> files = new ArrayList<>();

        int pathLength = pathArr.length;
        if (pathLength == 2) {
            files.add(VirtualFtpFile.directory("演员"));
            files.add(VirtualFtpFile.directory("年份"));
            files.add(VirtualFtpFile.directory("导演"));
            files.add(VirtualFtpFile.directory("标签"));
            files.add(VirtualFtpFile.directory("年代"));
            files.add(VirtualFtpFile.directory("国家"));
            files.add(VirtualFtpFile.directory("全部"));
        } else {
            //按照上面的文件目录返回
            String type = pathArr[2];

            switch (type) {
                case "演员" -> {
                    IActorService actorService = SpringContextUtils.getBean(IActorService.class);

                    if (pathLength == 3) {
                        // 获取所有的演员

                        ActorVO actorVO = new ActorVO();
                        actorVO.setIsCast(true);
//                    actorVO.setUserId(this.getUserId());
                        actorVO.setLibraryId(library.getId());
                        return actorService.list(actorVO).stream()
//                             .collect(Collectors.toUnmodifiableList())
                                .map(v -> VirtualFtpFile.directory(v.getName())).toList();
                    } else if (pathLength == 4)
                    {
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

                        List<VirtualFtpFile> list = movieService.selectMovieList(movieVO)
                                .stream()
                                .map(v -> VirtualFtpFile.directory(v.getTitle()))
                                .toList();
                        files.addAll(list);
                    }else if (pathLength == 5) {
                        String movieName = pathArr[4];
                        return getMovieFileList(library, movieName);

                    }

                }

                case "全部" -> {
                    if (pathLength == 3) {
                        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
                        List<VirtualFtpFile> list = movieService.selectByLibraryId(library.getId())
                                .stream()
                                .map(v -> VirtualFtpFile.directory(v.getTitle()))
                                .toList();
                        files.addAll(list);
                    } else if (pathLength == 4) {

                        String movieName = pathArr[3];
                        return getMovieFileList(library, movieName);


                    }

                }
            }

        }


        return files;
    }

    private List<VirtualFtpFile> getMovieFileList(Library library, String movieName) {
        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);

        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);
        if (movie == null) {
            return new ArrayList<>();
        }


        //获取影片文件
        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);
        List<MovieFile> movieFiles = movieFileService.selectByMovieId(movie.getId());

        return movieFiles
                .stream()
                .map(VirtualFtpFile::from)

                .toList();
    }

    @Override
    public OutputStream createOutputStream(long offset) throws IOException {
        return null;
    }

    @Override
    public InputStream createInputStream(long offset) throws IOException {

//
//        // 动态inputstream

        if (isCartoonPage) {
            ICartoonPageService cartoonPageService = SpringContextUtils.getBean(ICartoonPageService.class);

            byte[] byteByUuid = cartoonPageService.getByteByUuid(uuid);

            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(byteByUuid);
            byteArrayInputStream.skip(offset);
            return byteArrayInputStream;
        } else if (isPdfCartoon) {
            ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
            InputStream is = cartoonService.getPdfInputStream(Integer.parseInt(this.uuid));
            is.skip(offset);
            return is;
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            InputStream is = resourceService.getResourceInputStream(this.uuid);
            is.skip(offset);
            return is;
        }


    }
}
