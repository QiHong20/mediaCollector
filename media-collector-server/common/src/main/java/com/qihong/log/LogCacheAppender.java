package com.qihong.log;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import com.qihong.service.MessageService;
import com.qihong.utils.SpringContextUtils;
import org.apache.commons.collections4.queue.CircularFifoQueue;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class LogCacheAppender extends AppenderBase<ILoggingEvent> {
    protected Encoder<ILoggingEvent> encoder;

    private static final CircularFifoQueue<String> list = new CircularFifoQueue<>(500);

    public static List<String> getLog() {
        synchronized (list) {
            return list.stream().toList();
        }
    }



    @Override
    protected void append(ILoggingEvent eventObject) {

        String message = new String(encoder.encode(eventObject), StandardCharsets.UTF_8);
        list.add(message);
        if (SpringContextUtils.getApplicationContext() != null) {
            MessageService messageService = SpringContextUtils.getBean(MessageService.class);
            messageService.appendLog(message);
        }

    }

    public void setEncoder(Encoder<ILoggingEvent> encoder) {
        this.encoder = encoder;
    }
}
