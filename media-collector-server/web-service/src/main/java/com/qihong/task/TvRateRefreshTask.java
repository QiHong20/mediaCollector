package com.qihong.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Tv;
import com.qihong.service.ITvService;
import com.qihong.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@Slf4j
public class TvRateRefreshTask {

    @Autowired
    private ITvService tvService;

    @Scheduled(cron = "0 0/1 * * * ?")
    public void autoRefresh() throws InterruptedException {
        log.debug("autoRefresh start");
        QueryWrapper<Tv> query = new QueryWrapper<Tv>()
                .and(v -> v.or(vv -> vv.lt("rate_refresh_last_time", DateUtils.minusDays(new Date(), 30)))
                        .or(vv -> vv.isNull("rate_refresh_last_time"))
                )
                .and(v -> v.or(vv -> vv.isNotNull("tmdb_id"))
                        .or(vv -> vv.isNotNull("imdb_id"))
                        .or(vv -> vv.isNotNull("douban_id")))
                .last("limit 1");

        Tv tv = tvService.getOne(query);
        if (tv == null) {
            return;
        }

        log.debug("autoRefresh end");
    }


}
