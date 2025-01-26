package com.qihong.model.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class LibraryDirectoryAndEntityResponseVO {


    private List<FilePathListResponseVO> filePathList = new ArrayList<>();


    private List<CartoonListResponseVO> cartoonList = new ArrayList<>();

    private List<MovieListResponseVO> movieList = new ArrayList<>();


}
