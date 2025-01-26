package com.qihong.utils;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import oshi.SystemInfo;
import oshi.hardware.*;
import oshi.software.os.OperatingSystem;
import oshi.util.Util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

@Slf4j
public class SystemUtils {
    private static SystemInfo si = new SystemInfo();
    private static HardwareAbstractionLayer hal = si.getHardware();

    private static OperatingSystem os = si.getOperatingSystem();


    @Data
    public static class NetworkUsedInfoVO {
        private double uploadKb;

        private double downloadKb;

        private double uploadMb;

        private double downloadMb;


        private Date time = new Date();

    }

    @Data

    public static class CpuUseRateVO {
        /**
         * 程序cpu使用率
         */
        private double applicationUseRate;
        /**
         * 系统cpu使用率
         */
        private double systemUseRate;
        /**
         * 逻辑处理器 数量
         */
        private int logicalProcessorCount;
        /**
         * 物理处理器 数量
         */
        private int physicalProcessorCount;
        /**
         * 处理器名称
         */
        private String cpuName;
        /**
         * 处理器供应商
         */
        private String cpuVendor;


        private Date time = new Date();


    }


    @Data
    public static class MemoryUseRateVO {
        /**
         * 程序内存使用率
         */
        private double applicationUseRate;
        /**
         * 系统内存使用率
         */
        private double systemUseRate;

        /**
         * 程序内存使用
         */
        private long applicationUsed;
        /**
         * 系统内存使用
         */
        private long systemUsed;
        /**
         * 总内存
         */
        private long total;


        private Date time = new Date();

    }

    public static class OperationInfoVO {
        /**
         * 平台
         */
        private String family;
        /**
         * 启动时间
         */
        private Date bootTime;
    }


    public static String getOperationInfo() {
        OperatingSystem os = si.getOperatingSystem();
        return os.toString();
    }

    public static String getSystemStatus() {

        return String.format("内存使用情况 已使用：%s MB / 空闲：%s MB / 最大：%s MB",
                (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1024 / 1024,
                Runtime.getRuntime().freeMemory() / 1024 / 1024,
                Runtime.getRuntime().totalMemory() / 1024 / 1024);
    }


    public static MemoryUseRateVO getMemoryUseRate() {
        GlobalMemory memory = hal.getMemory();
        MemoryUseRateVO memoryUseRateVO = new MemoryUseRateVO();
        memoryUseRateVO.setTotal(memory.getTotal());
        memoryUseRateVO.setSystemUsed(memory.getTotal() - memory.getAvailable());
        memoryUseRateVO.setApplicationUsed(Runtime.getRuntime().totalMemory());
//        memoryUseRateVO.setApplicationUsed(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        memoryUseRateVO.setSystemUseRate((memory.getTotal() - memory.getAvailable()) / (double) memory.getTotal());
        memoryUseRateVO.setApplicationUseRate((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (double) memory.getTotal());
        return memoryUseRateVO;
    }

    public static List<NetworkIF> getNetworkInfoList() {
        List<NetworkIF> networkIFList = hal.getNetworkIFs();
        return networkIFList;
    }

    public static NetworkUsedInfoVO getNetworkUsedInfo() {
        List<NetworkIF> networkIFList = hal.getNetworkIFs();
        NetworkIF net = networkIFList.get(networkIFList.size() - 1);
        long download1 = net.getBytesRecv();
        long upload1 = net.getBytesSent();
        long timestamp1 = net.getTimeStamp();
        Util.sleep(3000);
        net.updateAttributes();
        long download2 = net.getBytesRecv();
        long upload2 = net.getBytesSent();
        long timestamp2 = net.getTimeStamp();

        BigDecimal downloadDiff = new BigDecimal(download2 - download1);
        BigDecimal uploadDiff = new BigDecimal(upload2 - upload1);
        BigDecimal timestampDiff = new BigDecimal(timestamp2 - timestamp1);

        BigDecimal downloadPerSecond = downloadDiff.multiply(BigDecimal.valueOf(1000)).divide(timestampDiff, 2, RoundingMode.HALF_UP);
        BigDecimal uploadPerSecond = uploadDiff.multiply(BigDecimal.valueOf(1000)).divide(timestampDiff, 2, RoundingMode.HALF_UP);

        BigDecimal downKb = downloadPerSecond.divide(BigDecimal.valueOf(1024), 0, RoundingMode.HALF_UP);
        BigDecimal downMb = downKb.divide(BigDecimal.valueOf(1024), 1, RoundingMode.HALF_UP);

        BigDecimal uploadKb = uploadPerSecond.divide(BigDecimal.valueOf(1024), 0, RoundingMode.HALF_UP);
        BigDecimal uploadMb = uploadKb.divide(BigDecimal.valueOf(1024), 1, RoundingMode.HALF_UP);

//        String text = "↑ ";
//        if (uploadMb.compareTo(BigDecimal.ONE) > 0) {
//            text = text + uploadMb + " MB/s";
//        } else {
//            text = text + uploadKb + " KB/s";
//        }
//        text = text + " ↓ ";
//        if (downMb.compareTo(BigDecimal.ONE) > 0) {
//            text = text + downMb + " MB/s";
//        } else {
//            text = text + downKb + " KB/s";
//        }
        NetworkUsedInfoVO networkUsedInfoVO = new NetworkUsedInfoVO();


        networkUsedInfoVO.setUploadMb(uploadMb.doubleValue());
        networkUsedInfoVO.setUploadKb(uploadKb.doubleValue());
        networkUsedInfoVO.setDownloadKb(downKb.doubleValue());
        networkUsedInfoVO.setDownloadMb(downMb.doubleValue());

        return networkUsedInfoVO;


    }

    @Data

    public static class DiskUseRateVO {

        public List<DiskStatusVO> diskStatusList;

        @Data
        public static class DiskStatusVO {


            private String name;

            private long total;

            private long used;

            private List<MountStatusVO> mountStatusList;

            @Data
            public static class MountStatusVO {
                private String name;

                private long total;

                private long used;
            }

        }


        private Date time = new Date();


    }

    public static DiskUseRateVO getDiskStatus() {
        List<HWDiskStore> diskStores = hal.getDiskStores();

        List<DiskUseRateVO.DiskStatusVO> diskStatusVOS = diskStores.stream().map(v -> {
            DiskUseRateVO.DiskStatusVO diskStatusVO = new DiskUseRateVO.DiskStatusVO();
            diskStatusVO.setName(v.getName());
            diskStatusVO.setTotal(v.getSize());
            diskStatusVO.setUsed(v.getWriteBytes());
            diskStatusVO.setMountStatusList(v.getPartitions().stream().map(vv -> {
                DiskUseRateVO.DiskStatusVO.MountStatusVO mountStatusVO = new DiskUseRateVO.DiskStatusVO.MountStatusVO();
                mountStatusVO.setTotal(vv.getSize());
                mountStatusVO.setName(vv.getMountPoint());
                return mountStatusVO;
            }).toList());
            return diskStatusVO;
        }).toList();

        DiskUseRateVO diskUseRateVO = new DiskUseRateVO();

        diskUseRateVO.setDiskStatusList(diskStatusVOS);
        diskUseRateVO.setTime(new Date());
        return diskUseRateVO;
    }

    public static CpuUseRateVO getCpuUseRate() {
        CentralProcessor processor = hal.getProcessor();

        CpuUseRateVO cpuUseRateVO = new CpuUseRateVO();

        long[] prevTicks = processor.getSystemCpuLoadTicks();
        long[][] prevProcTicks = processor.getProcessorCpuLoadTicks();
        // Wait a second...
        Util.sleep(1000);
        long[] ticks = processor.getSystemCpuLoadTicks();
        long user = ticks[CentralProcessor.TickType.USER.getIndex()] - prevTicks[CentralProcessor.TickType.USER.getIndex()];
        long nice = ticks[CentralProcessor.TickType.NICE.getIndex()] - prevTicks[CentralProcessor.TickType.NICE.getIndex()];
        long sys = ticks[CentralProcessor.TickType.SYSTEM.getIndex()] - prevTicks[CentralProcessor.TickType.SYSTEM.getIndex()];
        long idle = ticks[CentralProcessor.TickType.IDLE.getIndex()] - prevTicks[CentralProcessor.TickType.IDLE.getIndex()];
        long iowait = ticks[CentralProcessor.TickType.IOWAIT.getIndex()] - prevTicks[CentralProcessor.TickType.IOWAIT.getIndex()];
        long irq = ticks[CentralProcessor.TickType.IRQ.getIndex()] - prevTicks[CentralProcessor.TickType.IRQ.getIndex()];
        long softirq = ticks[CentralProcessor.TickType.SOFTIRQ.getIndex()] - prevTicks[CentralProcessor.TickType.SOFTIRQ.getIndex()];
        long steal = ticks[CentralProcessor.TickType.STEAL.getIndex()] - prevTicks[CentralProcessor.TickType.STEAL.getIndex()];
        long totalCpu = user + nice + sys + idle + iowait + irq + softirq + steal;

        cpuUseRateVO.setApplicationUseRate(100d * user / totalCpu);
        cpuUseRateVO.setSystemUseRate(100d * sys / totalCpu);

        cpuUseRateVO.setLogicalProcessorCount(processor.getLogicalProcessorCount());
        cpuUseRateVO.setLogicalProcessorCount(processor.getPhysicalProcessorCount());
        cpuUseRateVO.setCpuName(processor.getProcessorIdentifier().getName());
        cpuUseRateVO.setCpuVendor(processor.getProcessorIdentifier().getVendor());
        return cpuUseRateVO;
    }


    public static void main(String[] args) {
//        System.out.println(getMemoryUseRate());
//        System.out.println(getNetworkInfo());
        System.out.println(getCpuUseRate());
//        System.out.println(getOperationInfo());
//        System.out.println(JsonUtils.toJson(getDiskStatus()));

//        for (NetworkIF networkIF : hal.getNetworkIFs()) {
//            System.out.println(JsonUtils.toJson(networkIF.getIPv6addr()));
//
//        }

    }


}
