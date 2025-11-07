package com.qihong.task;

import com.qihong.utils.AesUtils;
import com.qihong.utils.JsonUtils;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.UnknownHostException;

@Service
@Slf4j
public class ServiceBroadcasterService {


    @Value("${server.port}")
    private Integer servicePort;
    @Value("${service.broadcast.port:24552}")
    private Integer broadcastPort;

    @PostConstruct
    public void init() {
        String localIp = getLocalIP();
        log.info("广播服务信息: {}:{}", localIp, servicePort);
        new Thread(this::broadcastLoop).start();
    }


    private void broadcastLoop() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);

            // 获取本机IP地址

            while (true) {
                try {
                    String localIp = getLocalIP();
                    // 构造广播消息
                    BroadcastMessage message = new BroadcastMessage(
                            "",
                            localIp,
                            servicePort,
                            System.currentTimeMillis(),
                            30
                    );

                    // 序列化为JSON
                    String jsonMessage = JsonUtils.toJson(message);
                    byte[] buffer = jsonMessage.getBytes();

                    buffer = AesUtils.encrypt(buffer, "1234567812345678");


                    // 发送广播
                    InetAddress broadcastAddress = InetAddress.getByName("255.255.255.255");
                    DatagramPacket packet = new DatagramPacket(
                            buffer, buffer.length, broadcastAddress, broadcastPort
                    );
                    socket.send(packet);
//                    log.info("广播服务信息: {}:{}", localIp, servicePort);
                    // 等待5秒
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    log.error("广播错误: ", e);
                    try {
                        Thread.sleep(10000); // 出错时等待10秒
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        } catch (IOException e) {
            log.error("创建广播socket失败: ", e);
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
    @Data
    public static class BroadcastMessage {
        private String serviceName;
        private String ip;
        private Integer port;
        private Long timestamp;
        private Integer ttl;

        public BroadcastMessage(String serviceName, String localIp, Integer servicePort, long timestamp, int ttl) {

            this.serviceName = serviceName;
            this.ip = localIp;
            this.port = servicePort;
            this.timestamp = (Long) timestamp;
            this.ttl = (Integer) ttl;
        }


    }



}
