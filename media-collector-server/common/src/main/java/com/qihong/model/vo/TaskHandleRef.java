package com.qihong.model.vo;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Data
@Slf4j
public class TaskHandleRef<T> {
    private T data;
    final CountDownLatch countDownLatch;

    public TaskHandleRef(int countDown, T data) {
        this.data = data;
        countDownLatch = new CountDownLatch(countDown);
    }

    public void countDown() {
        countDownLatch.countDown();
    }

    public void await(long timeout, TimeUnit unit) {
        try {
            countDownLatch.await(timeout, unit);
        } catch (Exception e) {
            log.error("error is", e);
        }
    }

}
