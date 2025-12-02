package com.qihong.torrent.kad;

/**
 * Kademlia节点（仅算法表示，无网络地址）
 */
public class KadNode {
    /**
     * 节点ID
     */
    private final NodeId nodeId;
    /**
     * 最后seen时间
     */
    private long lastSeen;

    public KadNode(NodeId nodeId) {
        this.nodeId = nodeId;
        this.lastSeen = System.currentTimeMillis();
    }

    public void updateSeen() {
        this.lastSeen = System.currentTimeMillis();
    }

    public long getLastSeen() {
        return lastSeen;
    }

    public NodeId getNodeId() {
        return nodeId;
    }

    @Override
    public String toString() {
        return nodeId.toString();
    }
}
