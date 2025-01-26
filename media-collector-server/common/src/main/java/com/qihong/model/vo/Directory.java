package com.qihong.model.vo;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Data
@Slf4j
@NoArgsConstructor
public class Directory {
    private File directory;
    private List<File> fileList = Lists.newArrayList();
    private List<Directory> directoryList = Lists.newArrayList();

    private CountDownLatch countDownLatch = new CountDownLatch(1);

    public Directory(File file) {
        if (file.isDirectory()) {
            directory = file;
        } else {
            log.error("{}不是文件夹", file.getAbsolutePath());
            throw new RuntimeException("错误的文件类型");
        }
    }

    public void fileAddEnd() {
        countDownLatch.countDown();

    }

    /**
     * 等待同级目录收录完成
     */
    public void waitFileAddEnd() {
        try {
            boolean await = countDownLatch.await(5, TimeUnit.MINUTES);
            if (!await) {
                log.error("异常 超出时限");
                throw new RuntimeException("超出实现");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void addFile(File file) {
        fileList.add(file);
    }

    public void addDirectory(Directory directory) {
        directoryList.add(directory);
    }

    public List<FileDomain> getAllFile() {
        List<FileDomain> fileDomainList = Lists.newArrayList();
        fileDomainList.addAll(this.fileList.stream().map(v -> new FileDomain(v, Directory.this)).collect(Collectors.toList()));
        for (Directory childDirectory : directoryList) {
            fileDomainList.addAll(childDirectory.getAllFile());
        }
        return fileDomainList;
    }

    @NoArgsConstructor
    @Data
    @AllArgsConstructor
    public static class FileDomain {
        private File file;
        private Directory directory;

        public String getAbsolutePath() {
            return file.getAbsolutePath();
        }

        public boolean exists() {
            return file.exists();
        }

        public String getName() {
            return file.getName();
        }

        public Long length() {
            return file.length();
        }

        public File getParentFile() {
            return file.getParentFile();
        }
    }
}
