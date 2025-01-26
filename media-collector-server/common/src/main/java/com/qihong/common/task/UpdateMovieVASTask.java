/*
package com.qihong.common.task;

import com.qihong.common.Handler;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.model.entity.Movie;
import com.qihong.service.IMovieService;
import com.qihong.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;

*/
/**
 * 更新影片video audio subtitle信息线程
 *//*

@Slf4j
public class UpdateMovieVASTask extends BaseTask {

    private Integer movieId;

    private Handler handler;

    @Override
    public String getTaskName() {
        return "更新影片元信息";
    }

    public UpdateMovieVASTask(Integer movieId, Handler handler) {
        this.movieId = movieId;
        this.handler = handler;
    }

    @Override
    public void task() {
        log.info("正在更新影片元信息,当前剩余任务数量为：{}", this.getTaskLength());
        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
        Movie movie = movieService.getAllById(movieId);
        movieFileService.updateVASInfo(movie.getId());
        log.info("更新影片元信息完成,当前剩余任务数量为：{}", this.getTaskLength() - 1);
        handler.handle(null);
    }
}
*/
