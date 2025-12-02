package com.qihong.torrent.dht;

import com.qihong.torrent.dht.config.DHTConfig;
import com.qihong.torrent.dht.inter.DHTInterface;
import com.qihong.torrent.dht.model.DhtNode;
import com.qihong.torrent.dht.model.Peer;
import com.qihong.torrent.dht.utils.DhtMessage;
import com.qihong.torrent.kad.KadNode;
import com.qihong.torrent.kad.NodeId;
import com.qihong.torrent.kad.RoutingTable;
import com.qihong.torrent.utils.Bencoding;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class DHT implements DHTInterface {
    //本机nodeId
    NodeId localId = NodeId.random();
    RoutingTable routingTable = new RoutingTable(localId, NodeId.K);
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
    private volatile boolean running = true;
    private final ExecutorService threadPool;

    private final int port;

    private final DhtReceiverHandler dhtReceiverHandler;

    public DHT(int port) {
        this.port = port;
        this.threadPool = Executors.newFixedThreadPool(4);
        this.dhtReceiverHandler = new DhtReceiverHandler(this);
    }


    @Override

    public void start() {
        // 启动DHT
        try {
            // 创建UDP socket，绑定随机端口
            this.socket = new DatagramSocket();
            this.socket.setSoTimeout(port); // 5秒超时
            // 接收线程
            new Thread(this::receiveLoop, "DHT-Receiver").start();
            log.info("DHT服务器启动，端口: {}", port);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        //建立路由表
        //查找自身，初步建立路由表
        this.findNode(getNodeId(), 5);

    }

    private void receiveLoop() {
        byte[] buffer = new byte[1500];

        while (running) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            try {
                socket.receive(packet);

                // 提交到线程池处理（避免阻塞接收）
                threadPool.submit(() -> this.dhtReceiverHandler.handlePacket(packet));

            } catch (SocketTimeoutException e) {
                // 正常超时，继续循环
                continue;
            } catch (IOException e) {
                if (running) {
                    System.err.println("接收错误: " + e.getMessage());
                }
            }
        }
    }


    protected void sendResponse(InetSocketAddress target, Map<String, Object> response) {
        try {
            byte[] data = Bencoding.encode(response);
            DatagramPacket packet = new DatagramPacket(data, data.length, target);
            socket.send(packet);
        } catch (IOException e) {
            System.err.println("发送响应失败: " + e.getMessage());
        }
    }

    @Override
    public void stop() {
        // 停止DHT
    }

    public byte[] getNodeId() {
        return localId.getId();
    }


    @Override
    public Set<Peer> queryPeers(String infoHashHex) {


//        byte[] infoHash = hexToBytes(infoHashHex);
//        Set<String> foundPeers = new HashSet<>();
//        // 对每个已知DHT节点发送查询
//        for (String node : DHT_NODES) {
//            try {
//                System.out.println("查询节点: " + node);
//
//                String[] parts = node.split(":");
//                InetAddress address = InetAddress.getByName(parts[0]);
//                int port = Integer.parseInt(parts[1]);
//
//                // 发送get_peers查询
//                byte[] query = this.buildGetPeersQuery(infoHash);
//                DatagramPacket packet = new DatagramPacket(query, query.length, address, port);
//                socket.send(packet);
//
//                // 等待响应（短时间）
//                byte[] buffer = new byte[2048];
//                DatagramPacket response = new DatagramPacket(buffer, buffer.length);
//
//                try {
//                    socket.receive(response);
//                    List<String> peers = parseResponse(response.getData(), response.getLength());
//                    foundPeers.addAll(peers);
//
//                    log.info("从 {} 获得 {} 个peer:{}", node, peers.size(), peers);
//
//                    if (foundPeers.size() >= 20) {
//                        // 已经找到足够多的peer，可以提前结束
//                        break;
//                    }
//
//                } catch (SocketTimeoutException e) {
//                    System.out.println("节点 " + node + " 超时，继续下一个");
//                    continue;
//                }
//
//            } catch (Exception e) {
//                System.out.println("查询节点 " + node + " 失败: " + e.getMessage());
//            }
//        }
//
//        System.out.println("查询完成，找到 " + foundPeers.size() + " 个peer");
//        System.out.println("立即关闭连接，退出网络");
//
//        socket.close(); // 用完就关！
//        return foundPeers;
        return null;
    }

    @Override
    public void announcePeer(String infoHashHex, int port) {

    }

    @Override
    public boolean store(String key, String value, boolean isMutable) {
        return false;
    }

    @Override
    public String findValue(String key) {
        return "";
    }

    @Override
    public List<KadNode> findNode(byte[] targetId, int count) {
        Map<String, Object> findNodeQuery = DhtMessage.buildFindNodeQuery("aa", this.getNodeId(), targetId);

        byte[] data = Bencoding.encode(findNodeQuery);
        log.info("开始查询节点: {}", new String(data));

        for (String node : DHT_NODES) {
            try {
                String[] parts = node.split(":");
                InetAddress address = InetAddress.getByName(parts[0]);
                int port = Integer.parseInt(parts[1]);
                DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
                this.socket.send(packet);
            } catch (Exception e) {
                log.error("error is {}", e.getMessage());
            }
        }


        return null;

    }

    @Override
    public void addNode(DhtNode node) {
        this.routingTable.addNode(node);
    }

    @Override
    public void refreshRoutingTable() {

        //TODO
    }

    @Override
    public List<KadNode> getBucketNodes(int bucketIndex) {
        return this.routingTable.getBucketNodes(bucketIndex);
    }

    @Override
    public int getLocalStorageSize() {
        return 0;
    }

    @Override
    public int cleanupStorage() {
        return 0;
    }

    @Override
    public void updateConfig(DHTConfig config) {

    }

    @Override
    public DHTConfig getConfig() {
        return null;
    }

    @Override
    public void setCustomNodeId(String nodeIdHex) {

    }

    public static void main(String[] args) {
        try {
            DHT queryClient = new DHT(5000);
            // 查询Ubuntu的info_hash
            Set<Peer> peers = queryClient.queryPeers("DFC8C54717DD81921B4211A55F466DE9D273043C");
            System.out.println("\n找到的peer列表:");
            for (Peer peer : peers) {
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
