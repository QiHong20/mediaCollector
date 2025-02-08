package com.qihong.ftp;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Resource;
import com.qihong.model.enums.BackupFileTypeEnum;
import com.qihong.service.*;
import com.qihong.service.impl.ResourceServiceImpl;
import com.qihong.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.ftpserver.ftplet.FtpFile;

import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
public class VirtualFtpFile implements FtpFile {

    private Boolean isDirectory = false;

    private String fileName;

    private Long fileSize=0L;

    private String uuid;


//    public VirtualFtpFile(String fileName, Boolean isDirectory) {
//        this.fileName = fileName;
//        this.isDirectory = isDirectory;
//    }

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
        }else{
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            Resource byUuid = resourceService.getByUuid(movieFile.getUuid());
            if(byUuid != null){
                virtualFtpFile.fileSize = byUuid.getFileSize();
            }else{
                virtualFtpFile.fileSize = 0L;
            }


        }
        virtualFtpFile.uuid = movieFile.getUuid();
        return virtualFtpFile;
    }

    public static VirtualFtpFile directory(String directory) {
        VirtualFtpFile virtualFtpFile = new VirtualFtpFile();
        virtualFtpFile.fileName = directory;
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

            List<Library> list = libraryService.list(new QueryWrapper<Library>().eq("nsfw", 0));
//            List<Library> list = libraryService.list();
            return list.stream().map(v -> VirtualFtpFile.directory(v.getName())).toList();
        } else {
            //按照库
            //文件夹 演员、年份、导演、标签、年代、国家、文件夹（存储的文件）、
            //文件 电影、字幕、海报
            log.info("返回文件夹:{} 文件", this.fileName);
            String[] split = this.fileName.split("\\/");
            Library library = libraryService.getByName(split[1]);

            List<VirtualFtpFile> files = new ArrayList<>();

            int pathLength = split.length;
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
                String type = split[2];

                switch (type) {
                    case "演员" -> {
                        //TODO 获取所有的演员
                    }

                    case "全部" -> {
                        if (pathLength == 3) {
                            switch (library.getTypeEnum()) {
                                case MOVIE -> {
                                    IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
                                    List<VirtualFtpFile> list = movieService.selectByLibraryId(library.getId())
                                            .stream()
                                            .map(v ->  VirtualFtpFile.directory(v.getTitle()))
                                            .toList();
                                    files.addAll(list);
                                }
                            }
                        } else if (pathLength == 4) {

                            String movieName = split[3];
                            IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);

                            Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);
                            if (movie == null) {
                                return files;
                            }


                            //获取影片文件
                            IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);
                            List<MovieFile> movieFiles = movieFileService.selectByMovieId(movie.getId());

                            List<VirtualFtpFile> list = movieFiles
                                    .stream()
                                    .map(VirtualFtpFile::from)

                                    .toList();
                            files.addAll(list);


                        }

                    }
                }

            }


            return files;
        }


    }

    @Override
    public OutputStream createOutputStream(long offset) throws IOException {
        return null;
    }

    @Override
    public InputStream createInputStream(long offset) throws IOException {

        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);



        IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
        BaiDuYunService baiDuYunService = SpringContextUtils.getBean(BaiDuYunService.class);
        // 创建管道输入流和输出流
//        PipedInputStream pipedInputStream = new PipedInputStream();
//        PipedOutputStream pipedOutputStream = new PipedOutputStream();
//        // 将输入流和输出流连接
//        pipedInputStream.connect(pipedOutputStream);
//        new Thread(() -> {
//            baiDuYunService.getFileInputStreamWriteOutputStream(this.uuid, BackupFileTypeEnum.MOVIE_FILE.getType(), offset, fileSize, pipedOutputStream);
//        }).start();
//        return pipedInputStream;

        Resource byUuid = resourceService.getByUuid(this.uuid);
        String data = byUuid.getData();
        ByteArrayInputStream bais = new ByteArrayInputStream(Base64.decodeBase64(data));
        //TODO 动态inputstream


        return bais;
    }
}
