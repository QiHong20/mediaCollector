package com.qihong;

import java.io.IOException;
import java.net.*;
import java.util.concurrent.atomic.AtomicBoolean;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ServiceBroadcaster {
    private final int servicePort;
    private final int broadcastPort;
    private final AtomicBoolean running;
    private Thread broadcastThread;
    private final ObjectMapper objectMapper;

    public ServiceBroadcaster(int servicePort, int broadcastPort) {
        this.servicePort = servicePort;
        this.broadcastPort = broadcastPort;
        this.running = new AtomicBoolean(false);
        this.objectMapper = new ObjectMapper();
    }

    public void startBroadcast() {
        if (running.get()) {
            return;
        }

        running.set(true);
        broadcastThread = new Thread(this::broadcastLoop);
        broadcastThread.setDaemon(true);
        broadcastThread.start();

        System.out.println("服务广播已启动");
    }

    public void stopBroadcast() {
        running.set(false);
        if (broadcastThread != null) {
            broadcastThread.interrupt();
            try {
                broadcastThread.join(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("服务广播已停止");
    }

    private void broadcastLoop() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);

            // 获取本机IP地址
            String localIp = getLocalIP();

            while (running.get()) {
                try {
                    // 构造广播消息
                    BroadcastMessage message = new BroadcastMessage(
                            "MyService",
                            localIp,
                            servicePort,
                            System.currentTimeMillis(),
                            30
                    );

                    // 序列化为JSON
                    String jsonMessage = objectMapper.writeValueAsString(message);
                    byte[] buffer = jsonMessage.getBytes();

                    // 发送广播
                    InetAddress broadcastAddress = InetAddress.getByName("255.255.255.255");
                    DatagramPacket packet = new DatagramPacket(
                            buffer, buffer.length, broadcastAddress, broadcastPort
                    );

                    socket.send(packet);
                    System.out.println("广播服务信息: " + localIp + ":" + servicePort);

                    // 等待5秒
                    Thread.sleep(5000);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("广播错误: " + e.getMessage());
                    try {
                        Thread.sleep(10000); // 出错时等待10秒
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("创建广播socket失败: " + e.getMessage());
        }
    }

    private String getLocalIP() {
        try {
            // 获取非回环地址的IP
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return "127.0.0.1";
        }
    }

    // 广播消息数据结构
    public static class BroadcastMessage {
        private String service;
        private String ip;
        private int port;
        private long timestamp;
        private int ttl;

        public BroadcastMessage() {}

        public BroadcastMessage(String service, String ip, int port, long timestamp, int ttl) {
            this.service = service;
            this.ip = ip;
            this.port = port;
            this.timestamp = timestamp;
            this.ttl = ttl;
        }

        // getters and setters
        public String getService() { return service; }
        public void setService(String service) { this.service = service; }
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
        public int getPort() { return port; }
        public void setPort(int port) { this.port = port; }
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
        public int getTtl() { return ttl; }
        public void setTtl(int ttl) { this.ttl = ttl; }
    }

    public static void main(String[] args) {
        // 示例用法
        ServiceBroadcaster broadcaster = new ServiceBroadcaster(8080, 8888);
        broadcaster.startBroadcast();

        // 运行一段时间后停止
        try {
            Thread.sleep(60000000); // 运行60秒
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        broadcaster.stopBroadcast();
    }
}
