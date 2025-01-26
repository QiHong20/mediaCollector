package com.qihong;


import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class FileWatchTest {


    public static void main(String[] args) throws IOException, InterruptedException {

        List<String> paths = new ArrayList<>();

        paths.add("F:\\temp\\少林足球\\testFileWatch");
        paths.add("F:\\temp\\少林足球\\testFileWatch2");
        paths.add("F:\\temp\\少林足球\\testFileWatch3");
        paths.add("F:\\temp\\少林足球\\testFileWatch4");
        FileUtils.watchPaths(paths, FileSystems.getDefault().newWatchService(),
                file -> {

                },
                file -> {

                },
                file -> {

                });
    }
}
