package com.qihong.common.task;

import com.qihong.common.task.executor.BaseTask;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.List;

/**
 * 下载任务
 */
@Slf4j
public class DownloadTask extends BaseTask<Void> {

    private final List<String> urlList;
    private final Boolean needProxy;
    private final OutputStream outputStream;
    private HttpClientUtil.ResponseMetaInfo responseMetaInfo;

    /**
     * @param url          链接
     * @param outputStream 输出流
     */
    public DownloadTask(String url, OutputStream outputStream) {
        this(Collections.singletonList(url), outputStream, true);
    }

    public DownloadTask(String url, OutputStream outputStream, Boolean needProxy) {
        this(Collections.singletonList(url), outputStream, needProxy);
    }

    public DownloadTask(List<String> urlList, OutputStream outputStream, Boolean needProxy) {
        this.urlList = urlList;
        this.outputStream = outputStream;
        this.needProxy = needProxy;
        this.desc(urlList.get(0));
    }


    @Override
    public String getTaskName() {
        return "下载文件";
    }

    @Override
    public void defaultStartProgress() {
        this.setProgress(0.0d, null);
    }

    @Override
    public Void task() {
        try {
            if (this.taskManager != null) {
                log.info("正在运行下载任务,当前剩余任务数量为：{}，url:{}", this.getTaskLength(), urlList.get(0));
            }
            checkState();
            if (!needProxy) {
                HttpClientUtil.notNeedProxy();
            }
            for (String url : urlList) {
                try {
                    responseMetaInfo = HttpClientUtil.getResponseMetaInfo(url);
                    break;
                } catch (Exception e) {
                    log.info("正在尝试备用url:{}", url);
                }
            }
            if (responseMetaInfo == null) {
                log.error("下载失败：{}", JsonUtils.toJson(urlList));
                throw new RuntimeException("下载失败");
            }

            Response response = responseMetaInfo.getResponse();
            String length = response.header("content-length");
            int contentLength = -1;
            if (!StringUtils.isEmpty(length)) {
                contentLength = Integer.parseInt(length);
            }
            checkState();
            try (InputStream inputStream = response.body().byteStream()) {
                long count = 0;
                int n;
                byte[] buffer = new byte[1024 * 4];
                while (true) {
                    if (-1 == (n = inputStream.read(buffer))) {
                        break;
                    }
                    outputStream.write(buffer, 0, n);
                    count += n;
                    if (contentLength != -1) {
                        this.setProgress((double) count / contentLength, null);
                    }
                }
                if (count < contentLength) {
                    log.error("下载长度异常");
                    throw new RuntimeException("下载长度异常");
                }
            }

            try {
                response.close();
            } catch (Exception e) {
                log.error("error is ", e);
            }
        } catch (Exception e) {
            log.error("运行下载任务时发生错误:url:{}", urlList.get(0), e);
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public void kill() {
        try {
            if (responseMetaInfo != null && !responseMetaInfo.getCall().isCanceled()) {
                responseMetaInfo.getCall().cancel();
            }
        } catch (Exception e) {
            log.error("error is ", e);
        }
        super.kill();
    }
}
