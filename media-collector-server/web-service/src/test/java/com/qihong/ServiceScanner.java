package com.qihong;

import java.io.IOException;
import java.net.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ServiceScanner {
    private final int broadcastPort;
    private final List<DiscoveredService> discoveredServices;
    private final ObjectMapper objectMapper;

    public ServiceScanner(int broadcastPort) {
        this.broadcastPort = broadcastPort;
        this.discoveredServices = new CopyOnWriteArrayList<>();
        this.objectMapper = new ObjectMapper();
    }

    public List<DiscoveredService> scanServices(int timeoutSeconds) {
        List<DiscoveredService> newServices = new ArrayList<>();

        try (DatagramSocket socket = new DatagramSocket(broadcastPort)) {
            socket.setBroadcast(true);
            socket.setSoTimeout(1000); // 设置接收超时1秒

            long endTime = System.currentTimeMillis() + (timeoutSeconds * 1000L);
            System.out.println("开始扫描服务，等待 " + timeoutSeconds + " 秒...");

            while (System.currentTimeMillis() < endTime) {
                try {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String receivedMessage = new String(
                            packet.getData(), 0, packet.getLength());
                    System.out.println("接收到服务广播消息: " + receivedMessage);
                    // 解析广播消息
                    ServiceBroadcaster.BroadcastMessage broadcastMsg =
                            objectMapper.readValue(receivedMessage, ServiceBroadcaster.BroadcastMessage.class);

                    if (isValidServiceMessage(broadcastMsg)) {
                        DiscoveredService service = new DiscoveredService(
                                broadcastMsg.getIp(),
                                broadcastMsg.getPort(),
                                broadcastMsg.getService(),
                                broadcastMsg.getTimestamp(),
                                broadcastMsg.getTtl()
                        );

                        // 避免重复添加
                        if (!isServiceAlreadyDiscovered(service)) {
                            newServices.add(service);
                            discoveredServices.add(service);
                            System.out.println("发现服务: " + service);
                        }
                    }

                } catch (SocketTimeoutException e) {
                    // 超时继续等待
                    continue;
                } catch (Exception e) {
                    System.err.println("解析消息错误: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("扫描服务失败: " + e.getMessage());
        }

        System.out.println("扫描完成，共发现 " + newServices.size() + " 个服务");
        return newServices;
    }

    private boolean isValidServiceMessage(ServiceBroadcaster.BroadcastMessage message) {
        if (message == null) return false;
        if (message.getIp() == null || message.getIp().trim().isEmpty()) return false;
        if (message.getPort() <= 0 || message.getPort() > 65535) return false;

        // 检查消息是否过期
        long currentTime = System.currentTimeMillis();
        long messageAge = currentTime - message.getTimestamp();
        return messageAge <= (message.getTtl() * 1000L);
    }

    private boolean isServiceAlreadyDiscovered(DiscoveredService newService) {
        return discoveredServices.stream()
                .anyMatch(service -> service.getIp().equals(newService.getIp()) &&
                        service.getPort() == newService.getPort());
    }

    public void cleanupExpiredServices() {
        long currentTime = System.currentTimeMillis();
        discoveredServices.removeIf(service -> {
            boolean expired = currentTime - service.getDiscoveryTime() > (service.getTtl() * 1000L);
            if (expired) {
                System.out.println("服务过期移除: " + service);
            }
            return expired;
        });
    }

    // 发现的服务信息
    public static class DiscoveredService {
        private final String ip;
        private final int port;
        private final String serviceName;
        private final long discoveryTime;
        private final int ttl;

        public DiscoveredService(String ip, int port, String serviceName, long discoveryTime, int ttl) {
            this.ip = ip;
            this.port = port;
            this.serviceName = serviceName;
            this.discoveryTime = discoveryTime;
            this.ttl = ttl;
        }

        // getters
        public String getIp() { return ip; }
        public int getPort() { return port; }
        public String getServiceName() { return serviceName; }
        public long getDiscoveryTime() { return discoveryTime; }
        public int getTtl() { return ttl; }

        @Override
        public String toString() {
            return String.format("Service[%s %s:%d]", serviceName, ip, port);
        }
    }

    public static void main(String[] args) {
        ServiceScanner scanner = new ServiceScanner(8888);

        // 扫描服务
        List<DiscoveredService> services = scanner.scanServices(15);

        // 显示发现的服务
        if (services.isEmpty()) {
            System.out.println("未发现任何服务");
        } else {
            System.out.println("发现的服务列表:");
            services.forEach(System.out::println);
        }

        // 清理过期服务
        scanner.cleanupExpiredServices();
    }
}
