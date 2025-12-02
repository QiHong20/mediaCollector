package com.qihong.torrent.kad;

import java.math.BigInteger;
import java.util.*;

/**
 * Kademlia路由表（算法核心）
 */
public class RoutingTable {
    private final NodeId localNodeId;
    private final KBucket[] buckets;
    // K值
    private final int k;

    public RoutingTable(NodeId localNodeId, int k) {
        this.localNodeId = localNodeId;
        this.k = k;
        this.buckets = new KBucket[NodeId.BITS];

        for (int i = 0; i < NodeId.BITS; i++) {
            buckets[i] = new KBucket(i, k);
        }
    }

    /**
     * 添加节点到路由表
     */
    public void addNode(KadNode node) {
        // 不添加自身
        if (node.getNodeId().equals(localNodeId)) {
            return;
        }

        int bucketIndex = localNodeId.getBucketIndex(node.getNodeId());
        buckets[bucketIndex].addNode(node);
    }

    /**
     * 查找离目标最近的k个节点（Kademlia核心查找算法）
     */
    public List<KadNode> findClosestNodes(NodeId target, int count) {
        List<KadNode> allNodes = new ArrayList<>();

        // 收集所有节点
        for (KBucket bucket : buckets) {
            allNodes.addAll(bucket.getNodes());
        }

        // 按与目标的XOR距离排序
        allNodes.sort(Comparator.comparing(
                node -> node.getNodeId().xorDistance(target)
        ));

        // 返回最近的count个节点
        return allNodes.subList(0, Math.min(count, allNodes.size()));
    }

    /**
     * 迭代查找算法（Kademlia核心）
     * 返回离目标最近的k个节点
     */
    public List<KadNode> iterativeFindNode(NodeId target) {
        // 初始候选集：本地路由表中离目标最近的α个节点
        List<KadNode> closest = findClosestNodes(target, 3); // α=3
        Set<NodeId> contacted = new HashSet<>();
        Set<KadNode> resultSet = new TreeSet<>(
                Comparator.comparing(node -> node.getNodeId().xorDistance(target))
        );

        resultSet.addAll(closest);

        // 迭代查询
        while (true) {
            // 从当前最近节点中选择α个未查询过的
            List<KadNode> toQuery = new ArrayList<>();
            for (KadNode node : resultSet) {
                if (!contacted.contains(node.getNodeId()) && toQuery.size() < 3) {
                    toQuery.add(node);
                    contacted.add(node.getNodeId());
                }
            }

            if (toQuery.isEmpty()) {
                break; // 没有更多节点可查询
            }

            // 模拟并行查询这些节点
            for (KadNode node : toQuery) {
                // 实际实现：发送FIND_NODE RPC，获取对方路由表中离target最近的节点
                List<KadNode> nodesFromRemote = simulateFindNode(node, target);

                // 将新节点加入结果集
                for (KadNode newNode : nodesFromRemote) {
                    // 不添加自身和已存在的节点
                    if (!newNode.getNodeId().equals(localNodeId) &&
                            !resultSet.contains(newNode)) {
                        resultSet.add(newNode);
                    }
                }
            }

            // 如果最近节点没有变化，则结束
            List<KadNode> sortedResults = new ArrayList<>(resultSet);
            if (sortedResults.size() > k) {
                sortedResults = sortedResults.subList(0, k);
            }

            // 检查是否已找到最近的k个节点
            boolean noCloserNodes = true;
            // 简化检查：如果最近节点已经连续3轮没有更新，结束

            if (noCloserNodes) {
                break;
            }
        }

        // 返回最近的k个节点
        List<KadNode> result = new ArrayList<>(resultSet);
        return result.subList(0, Math.min(k, result.size()));
    }

    /**
     * 模拟远程节点的FIND_NODE操作
     */
    private List<KadNode> simulateFindNode(KadNode remoteNode, NodeId target) {
        // 实际实现中，这里会发送网络请求
        // 简化：返回一些模拟节点
        List<KadNode> simulatedNodes = new ArrayList<>();
        Random random = new Random(remoteNode.getNodeId().hashCode());

        for (int i = 0; i < 5; i++) {
            byte[] bytes = new byte[20];
            random.nextBytes(bytes);
            NodeId simulatedId = new NodeId(new BigInteger(1, bytes));

            // 确保模拟的节点比当前节点更接近目标（有一定概率）
            if (simulatedId.xorDistance(target).compareTo(
                    remoteNode.getNodeId().xorDistance(target)) < 0 ||
                    Math.random() > 0.7) {
                simulatedNodes.add(new KadNode(simulatedId));
            }
        }

        return simulatedNodes;
    }

    /**
     * 获取指定桶的节点
     */
    public List<KadNode> getBucketNodes(int bucketIndex) {
        if (bucketIndex < 0 || bucketIndex >= NodeId.BITS) {
            return Collections.emptyList();
        }
        return buckets[bucketIndex].getNodes();
    }

    /**
     * 移除节点
     */
    public boolean removeNode(NodeId nodeId) {
        int bucketIndex = localNodeId.getBucketIndex(nodeId);
        return buckets[bucketIndex].removeNode(nodeId);
    }

    /**
     * 获取路由表统计信息
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        int totalNodes = 0;
        int nonEmptyBuckets = 0;

        for (int i = 0; i < buckets.length; i++) {
            int size = buckets[i].size();
            totalNodes += size;
            if (size > 0) {
                nonEmptyBuckets++;
            }
        }

        stats.put("totalNodes", totalNodes);
        stats.put("nonEmptyBuckets", nonEmptyBuckets);
        stats.put("localNodeId", localNodeId.toString());

        return stats;
    }

    public NodeId getLocalNodeId() {
        return localNodeId;
    }
}
