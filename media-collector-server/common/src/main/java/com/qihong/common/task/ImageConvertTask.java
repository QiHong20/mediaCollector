package com.qihong.common.task;

import com.qihong.common.task.executor.BaseTask;
import com.qihong.imghandler.ImageFilter;
import com.qihong.imghandler.ImageHandleUtils;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.File;

@Slf4j
public class ImageConvertTask extends BaseTask<Void> {

    private String taskName = "生成图片";

    private File imageFile;
    private File destImageFile;
    private ImageFilter imageFilter;

    public ImageConvertTask(File imageFile, File destImageFile, ImageFilter imageFilter) {
        this.imageFile = imageFile;
        this.destImageFile = destImageFile;
        this.imageFilter = imageFilter;
    }

    @Override
    public String getTaskName() {
        return "正在转换图片";
    }

    @Override
    public Void task() {
        ImageHandleUtils.customerConvert(imageFile, destImageFile, imageFilter);
        FileUtils.openDirectoryAndSelectFile(destImageFile);
        return null;
    }
}
