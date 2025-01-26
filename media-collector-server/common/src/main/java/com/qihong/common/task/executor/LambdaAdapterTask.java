package com.qihong.common.task.executor;

import com.qihong.common.Handler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;


@EqualsAndHashCode(callSuper = true)
@Slf4j
@Data
public class LambdaAdapterTask extends BaseTask<Void> {

    Handler<Void> handler;

    public LambdaAdapterTask(Handler<Void> handler) {

        this.handler = handler;
    }

    public static LambdaAdapterTask run(Handler<Void> handler) {
        return new LambdaAdapterTask(handler);
    }

    @Override
    public Void task() throws InterruptedException {
        handler.handle(null);
        return null;
    }

    @Override
    public String getTaskName() {
        return "";
    }
}
