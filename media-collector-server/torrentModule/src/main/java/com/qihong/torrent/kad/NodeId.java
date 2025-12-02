package com.qihong.torrent.kad;

import java.math.BigInteger;
import java.util.Random;

public class NodeId {
    private final BigInteger id;
    public static final int BITS = 160;
    public static final int K = 20; // K桶大小

    public NodeId(BigInteger id) {
        if (id.bitLength() > BITS) {
            throw new IllegalArgumentException("NodeId超过160位");
        }
        // 确保为正数
        this.id = id.signum() >= 0 ? id : id.add(BigInteger.ONE.shiftLeft(BITS));
    }

    public static NodeId random() {
        byte[] bytes = new byte[20]; // 160位 = 20字节
        new Random().nextBytes(bytes);
        return new NodeId(new BigInteger(1, bytes));
    }

    /**
     * Kademlia距离度量：XOR距离
     * 距离越小表示越接近
     */
    public BigInteger xorDistance(NodeId other) {
        return this.id.xor(other.id);
    }

    /**
     * 获取K-Bucket索引（0-159）
     * 索引 = 160 - 距离的位长度
     */
    public int getBucketIndex(NodeId other) {
        BigInteger distance = xorDistance(other);
        if (distance.equals(BigInteger.ZERO)) {
            return BITS - 1; // 自身节点
        }
        return BITS - distance.bitLength();
    }

    /**
     * 判断是否比another更接近target
     */
    public boolean isCloserTo(NodeId target, NodeId another) {
        return this.xorDistance(target).compareTo(another.xorDistance(target)) < 0;
    }

    @Override
    public String toString() {
        String hex = id.toString(16);
        return "0x" + "0".repeat(Math.max(0, 40 - hex.length())) + hex;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NodeId)) return false;
        NodeId nodeId = (NodeId) o;
        return id.equals(nodeId.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public BigInteger getId() {
        return id;
    }
}
