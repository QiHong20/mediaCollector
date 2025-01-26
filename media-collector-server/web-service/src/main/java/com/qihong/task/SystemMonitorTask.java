package com.qihong.task;

import com.qihong.service.ILibraryReportService;
import com.qihong.utils.SystemUtils;
import com.qihong.websocket.WebsocketService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Queue;

@Slf4j
@Component
public class SystemMonitorTask {

//    @Autowired
//    private MyWebsocketHandler myWebsocketHandler;

    @Autowired
    private WebsocketService websocketService;


    @Autowired
    private ILibraryReportService libraryReportService;

    public static final Queue<SystemUtils.CpuUseRateVO> cpuUseRateList = new CircularFifoQueue<>(1000);
    public static final Queue<SystemUtils.MemoryUseRateVO> memoryUseRateList = new CircularFifoQueue<>(1000);
    public static final Queue<SystemUtils.NetworkUsedInfoVO> networkUseRateList = new CircularFifoQueue<>(1000);

    @Data
    public static class WebsocketMessageVO<T> {
        /**
         *
         */
        private Integer type;

        private T data;
    }

    @Scheduled(cron = "0 0 1 * * *")
    public void libraryReport() {
        libraryReportService.report();


    }

    @Scheduled(cron = "*/5 * * * * *")
    public void systemCpuStatus() {

        SystemUtils.CpuUseRateVO cpuUseRate = SystemUtils.getCpuUseRate();

        cpuUseRateList.add(cpuUseRate);

    }

    @Scheduled(cron = "*/5 * * * * *")
    public void systemMemoryStatus() {
        SystemUtils.MemoryUseRateVO memoryUseRate = SystemUtils.getMemoryUseRate();
        memoryUseRateList.add(memoryUseRate);
    }

    @Scheduled(cron = "*/5 * * * * *")
    public void systemNetworkStatus() {
        SystemUtils.NetworkUsedInfoVO networkInfo = SystemUtils.getNetworkUsedInfo();
        networkUseRateList.add(networkInfo);
    }
}
