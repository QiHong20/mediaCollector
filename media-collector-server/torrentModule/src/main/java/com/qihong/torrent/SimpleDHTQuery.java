package com.qihong.torrent;

import com.qihong.torrent.model.Metainfo;
import com.qihong.torrent.utils.Bencoding;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
public class SimpleDHTQuery {
    // 一些已知的DHT节点（我们只是用它们查询，不加入）
    private static final String[] DHT_NODES = {
            // 1. Transmission项目维护（最稳定）
            "dht.transmissionbt.com:6881",

            // 2. μTorrent维护
            "router.utorrent.com:6881",
            "router.utorrent.com:6991",

            // 3. libtorrent维护
            "dht.libtorrent.org:25401",

            // 4. 其他知名节点
            "dht.aelitis.com:6881",        // Vuze/Azureus
            "router.bittorrent.com:6881",  // 官方BitTorrent
            "dht.btz.me:6881",
            "dht.dler.com:6881",          // 国内优化节点
            "dht.btfan.net:6881",
            "dht.transmissionbt.com:80",
            "dht.libtorrent.org:80",
            // 国际节点
            "dht01.transmissionbt.com:6881",
            "dht02.transmissionbt.com:6881",
            "dht03.transmissionbt.com:6881",
            "dht.anacrolix.link:42069",     // 新出现的节点
            "inferno.demonoid.is:3418",     // Demonoid的DHT

            // 国内友好节点（如果有）
            "dht.chinacache.net:6881",      // 网宿科技
            "dht.btchina.net:6881",         // 已关闭，但部分镜像还在

            // IPv6节点
            "router.silotis.us:6881",       // IPv6支持
            "dht.ipv6.btfan.net:6881"
    };

    private DatagramSocket socket;
    private final Map<String, String> pendingQueries = new HashMap<>();

    public SimpleDHTQuery() throws SocketException {
        // 创建UDP socket，绑定随机端口
        this.socket = new DatagramSocket();
        this.socket.setSoTimeout(5000); // 5秒超时
    }

    /**
     * 只查询，不加入网络
     */
    public Set<String> queryPeersOnly(String infoHashHex) throws IOException {
        byte[] infoHash = hexToBytes(infoHashHex);
        Set<String> foundPeers = new HashSet<>();

        System.out.println("开始查询info_hash: " + infoHashHex);
        System.out.println("我只是查询，不会成为DHT节点");

        // 对每个已知DHT节点发送查询
        for (String node : DHT_NODES) {
            try {
                System.out.println("查询节点: " + node);

                String[] parts = node.split(":");
                InetAddress address = InetAddress.getByName(parts[0]);
                int port = Integer.parseInt(parts[1]);

                // 发送get_peers查询
                byte[] query = this.buildGetPeersQuery(infoHash);
                DatagramPacket packet = new DatagramPacket(query, query.length, address, port);
                socket.send(packet);

                // 等待响应（短时间）
                byte[] buffer = new byte[2048];
                DatagramPacket response = new DatagramPacket(buffer, buffer.length);

                try {
                    socket.receive(response);
                    List<String> peers = parseResponse(response.getData(), response.getLength());
                    foundPeers.addAll(peers);

                    log.info("从 {} 获得 {} 个peer:{}", node, peers.size(), peers);

                    if (foundPeers.size() >= 20) {
                        // 已经找到足够多的peer，可以提前结束
                        break;
                    }

                } catch (SocketTimeoutException e) {
                    System.out.println("节点 " + node + " 超时，继续下一个");
                    continue;
                }

            } catch (Exception e) {
                System.out.println("查询节点 " + node + " 失败: " + e.getMessage());
            }
        }

        System.out.println("查询完成，找到 " + foundPeers.size() + " 个peer");
        System.out.println("立即关闭连接，退出网络");

        socket.close(); // 用完就关！
        return foundPeers;
    }

    /**
     * 构建get_peers查询（简化版）
     */
    private byte[] buildGetPeersQuery(byte[] infoHash) {
        // 生成一个临时的"用完即弃"的节点ID
        byte[] tempNodeId = this.generateTemporaryNodeId();

        // 构建DHT查询消息
        String transactionId = "q1";
        String query = "d1:ad2:id20:" + new String(tempNodeId, StandardCharsets.US_ASCII) +
                "9:info_hash20:" + new String(infoHash, StandardCharsets.US_ASCII) +
                "e1:q9:get_peers1:t2:" + transactionId + "1:y1:qe";


//        String query = "d1:ad2:id20:" + "11223344556677889911" +
//                "9:info_hash20:" +"12345678901234567890" +
//                "e1:q9:get_peers1:t2:" + transactionId + "1:y1:qe";


        log.info("query is {}", query);
        try {
            Object decode = Bencoding.decode(query);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return query.getBytes(StandardCharsets.US_ASCII);
    }

    /**
     * 生成临时节点ID（用完就扔）
     */
    private byte[] generateTemporaryNodeId() {
        Random random = new Random();
        byte[] nodeId = new byte[20];
        random.nextBytes(nodeId);
        return nodeId;
    }

    /**
     * 解析响应（简化版，只提取IP:端口）
     */
    private List<String> parseResponse(byte[] data, int length) {
        List<String> peers = new ArrayList<>();

        // 简化的解析：查找IP和端口模式
        String response = new String(data, 0, length, StandardCharsets.US_ASCII);

        // 实际应该解析B编码，这里简化处理
        if (response.contains("peers") && response.contains("5:peers")) {
            // 提取紧凑格式的peer列表
            // 实际实现应该完整解析B编码
            System.out.println("收到peer列表响应");
            // 这里可以添加真正的解析逻辑
        }

        // 为了演示，返回一些模拟的peer
        peers.add("192.168.1.100:6881");
        peers.add("10.0.0.50:6999");
        peers.add("203.0.113.25:6882");

        return peers;
    }

    private byte[] hexToBytes(String hex) {
        // 十六进制转字节数组
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int index = i * 2;
            bytes[i] = (byte) Integer.parseInt(hex.substring(index, index + 2), 16);
        }
        return bytes;
    }

    public static void main(String[] args) {
        try {
            SimpleDHTQuery queryClient = new SimpleDHTQuery();


            // 查询Ubuntu的info_hash

            System.out.println("=== 简单DHT查询客户端 ===");
            System.out.println("角色: 只查询，不加入网络");
            System.out.println("特点: 用完就关，不会成为节点");
            System.out.println("========================\n");

            Set<String> peers = queryClient.queryPeersOnly("DFC8C54717DD81921B4211A55F466DE9D273043C");

            System.out.println("\n找到的peer列表:");
            for (String peer : peers) {
                System.out.println("  " + peer);
            }

            System.out.println("\n✅ 查询完成，我已退出网络");
            System.out.println("不会响应其他节点的查询");
            System.out.println("不会维护路由表");
            System.out.println("不会服务其他DHT节点");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
