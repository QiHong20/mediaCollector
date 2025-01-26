package com.qihong.task;

import com.qihong.service.ICollectionsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@ConditionalOnProperty(value = "run.analysis", havingValue = "true")
@Component
@Slf4j
public class CollectionAutoTask {


    @Autowired
    private ICollectionsService collectionsService;

    @Scheduled(cron = "0 0 1 * * ?")
    public void similarity() throws InterruptedException {
        collectionsService.autoRuleRunAll();
    }
}
