package com.qihong.common.task;

import com.qihong.common.task.executor.BaseTask;
import com.qihong.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ffmpeg 任务
 */
@Slf4j
public class FfmpegTask extends BaseTask<Void> {

    private String taskName;
    private final ProcessBuilder processBuilder;
    private Double totalTime;

    private Process process = null;

    /**
     * @param taskName       任务名称
     * @param processBuilder cmd对象
     * @param totalTime      总时间（用来显示进度条）
     */
    public FfmpegTask(String taskName, ProcessBuilder processBuilder, Double totalTime) {
        this.taskName = taskName;
        this.processBuilder = processBuilder;
        this.totalTime = totalTime;
    }

    /**
     * @param taskName       任务名称
     * @param processBuilder cmd对象
     */
    public FfmpegTask(String taskName, ProcessBuilder processBuilder) {
        this.taskName = taskName;
        this.processBuilder = processBuilder;
    }

    @Override
    public String getTaskName() {
        return taskName;
    }

    @Override
    public void defaultStartProgress() {
        this.setProgress(0.0d, null);
    }

    @Override
    public Void task() {
        try {

            log.info("正在运行ffmpeg任务：{},当前剩余任务数量为：{}", taskName, this.getTaskLength());
//            Thread.sleep(5000);
            String taskContent = "";
            for (String cmd : processBuilder.command()) {
                taskContent = taskContent + " " + cmd;
            }
            log.info("任务指令为：{}", taskContent);
            process = processBuilder.start();
            InputStream errorStream = process.getErrorStream();
            InputStreamReader isr = new InputStreamReader(errorStream);
            BufferedReader br = new BufferedReader(isr);
            String line;
            StringBuilder handleLog = new StringBuilder();
            while ((line = br.readLine()) != null) {
                if (totalTime == null) {
                    continue;
                }
                handleLog.append(line).append("\\r\\n");
                Pattern pattern = Pattern.compile("time=(.+?) bitrate=.+?speed=(.+?)x", Pattern.DOTALL);
                Matcher matcher = pattern.matcher(line);
                while (matcher.find()) {
                    String time = matcher.group(1).trim();
                    String speed = matcher.group(2).trim();
                    int secondOfDay = DateUtils.getSecondOfDay(time);

                    double progressValue = (double) secondOfDay / (double) totalTime;

                    log.info("time:{},speed:{},totalTime:{},progress:{}", time, speed, totalTime, progressValue);
                    if (progressValue > 1.5) {
                        Thread.sleep(1000);
                        if (!process.isAlive()) {
                            break;
                        }
                        Thread.sleep(1000);
                        if (!process.isAlive()) {
                            break;
                        }
                        Thread.sleep(1000);
                        if (!process.isAlive()) {
                            break;
                        }
                        Thread.sleep(1000);
                        if (!process.isAlive()) {
                            break;
                        }
                        Thread.sleep(1000);
                        if (!process.isAlive()) {
                            break;
                        }

                        log.error("异常的情况：{},任务指令为：{}，LIne:{}", taskName, taskContent, line);
                        throw new RuntimeException("处理失败");
                    }
                    this.setProgress(progressValue, null);
                }
            }
            int exitVal = process.waitFor();
            log.info("任务完成：{},当前剩余任务数量为：{}", taskName, this.getTaskLength() - 1);
            if (exitVal == 0) {
                return null;
            } else {
                log.error("处理失败;log is{}", handleLog);
                throw new RuntimeException("处理失败");
            }
        } catch (Exception e) {
            log.error("运行ffmpeg任务时发生错误:{}", taskName, e);
            throw new RuntimeException(e);
        }

    }

    @Override
    public void kill() {
        try {
            if (process != null) {
                process.destroy();
            }
        } catch (Exception e) {
            log.error("error is ", e);
        }
        super.kill();
    }
}
