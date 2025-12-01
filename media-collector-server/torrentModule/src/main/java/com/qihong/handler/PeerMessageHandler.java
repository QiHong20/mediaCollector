package com.qihong.handler;

import com.qihong.manager.PieceManager;
import com.qihong.model.Metainfo;
import io.netty.channel.ChannelHandlerContext;

public class PeerMessageHandler extends SimpleChannelInboundHandler<ByteBuf> {
    private final Metainfo metainfo;
    private final PieceManager pieceManager;

    public PeerMessageHandler(Metainfo metainfo) {
        this.metainfo = metainfo;
        this.pieceManager = new PieceManager(metainfo);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf buf) throws Exception {
        while (buf.readableBytes() >= 4) {
            buf.markReaderIndex();

            // 读取消息长度
            int length = buf.readInt();

            if (length == 0) {
                // Keep-alive消息，忽略
                continue;
            }

            if (buf.readableBytes() < length) {
                // 数据不完整，重置并等待更多数据
                buf.resetReaderIndex();
                break;
            }

            // 读取消息类型
            byte messageType = buf.readByte();
            byte[] payload = null;

            if (length > 1) {
                payload = new byte[length - 1];
                buf.readBytes(payload);
            }

            handleMessage(ctx, messageType, payload);
        }
    }

    private void handleMessage(ChannelHandlerContext ctx, byte messageType, byte[] payload) {
        switch (messageType) {
            case 0: // choke
                System.out.println("收到Choke消息");
                pieceManager.onChoked();
                break;

            case 1: // unchoke
                System.out.println("收到Unchoke消息");
                pieceManager.onUnchoked();
                requestPieces(ctx);
                break;

            case 2: // interested
                System.out.println("对方对我们感兴趣");
                break;

            case 3: // not interested
                System.out.println("对方对我们不感兴趣");
                break;

            case 4: // have
                int pieceIndex = ByteBuffer.wrap(payload).getInt();
                System.out.println("对方拥有分片: " + pieceIndex);
                pieceManager.markPieceAvailable(pieceIndex);
                break;

            case 5: // bitfield
                boolean[] bitfield = parseBitfield(payload, metainfo.getPieceCount());
                System.out.println("收到Bitfield，对方拥有 " +
                        countAvailablePieces(bitfield) + " 个分片");
                pieceManager.updateBitfield(bitfield);
                sendInterested(ctx); // 如果有需要的分片，表示感兴趣
                break;

            case 7: // piece
                handlePieceMessage(payload);
                break;

            default:
                System.out.println("未知消息类型: " + messageType);
        }
    }

    private void requestPieces(ChannelHandlerContext ctx) {
        // 请求需要的分片
        List<Integer> neededPieces = pieceManager.getNeededPieces();
        for (Integer pieceIndex : neededPieces) {
            if (pieceManager.canRequestMore()) {
                sendRequest(ctx, pieceIndex, 0, 16 * 1024); // 16KB块
            }
        }
    }

    private void sendInterested(ChannelHandlerContext ctx) {
        ByteBuf msg = ctx.alloc().buffer(5);
        msg.writeInt(1);  // 长度
        msg.writeByte(2); // interested消息类型
        ctx.writeAndFlush(msg);
    }

    private void sendRequest(ChannelHandlerContext ctx, int pieceIndex, int begin, int length) {
        ByteBuf msg = ctx.alloc().buffer(17);
        msg.writeInt(13); // 长度 (1 + 12)
        msg.writeByte(6); // request消息类型

        //  payload: pieceIndex(4) + begin(4) + length(4)
        msg.writeInt(pieceIndex);
        msg.writeInt(begin);
        msg.writeInt(length);

        ctx.writeAndFlush(msg);
        System.out.println("请求分片 " + pieceIndex + " 偏移 " + begin);
    }

    private void handlePieceMessage(byte[] payload) {
        ByteBuffer buffer = ByteBuffer.wrap(payload);
        int pieceIndex = buffer.getInt();
        int begin = buffer.getInt();
        byte[] blockData = new byte[payload.length - 8];
        buffer.get(blockData);

        System.out.println("收到分片数据: " + pieceIndex + " 偏移 " + begin +
                " 大小 " + blockData.length);

        pieceManager.onBlockReceived(pieceIndex, begin, blockData);
    }

    private boolean[] parseBitfield(byte[] bitfield, int totalPieces) {
        boolean[] pieces = new boolean[totalPieces];
        for (int i = 0; i < totalPieces; i++) {
            int byteIndex = i / 8;
            int bitIndex = 7 - (i % 8);
            if (byteIndex < bitfield.length) {
                pieces[i] = ((bitfield[byteIndex] >> bitIndex) & 1) == 1;
            }
        }
        return pieces;
    }
}
