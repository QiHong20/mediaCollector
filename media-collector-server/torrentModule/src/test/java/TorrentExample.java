import com.qihong.torrent.model.TorrentFile;
import com.qihong.torrent.utils.TorrentFileParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TorrentExample {
    public static void main(String[] args) throws IOException {
        // 读取.torrent文件
        byte[] torrentData = Files.readAllBytes(Paths.get("D://test.torrent"));

        // 解析
        TorrentFileParser parser = new TorrentFileParser();
        TorrentFileParser.TorrentInfo info = parser.parseTorrentFile(torrentData);

        // 打印信息
        System.out.println("名称: " + info.name);
        System.out.println("分片大小: " + info.pieceLength + " bytes");
        System.out.println("分片数量: " + info.getPieceCount());
        System.out.println("总大小: " + info.getTotalLength() + " bytes");
        System.out.println("文件类型: " + (info.isSingleFile ? "单文件" : "多文件"));

        System.out.println("文件列表:");
        for (TorrentFile file : info.files) {
            System.out.printf("  %s - %d bytes%n", file.getFullPath(), file.length);
        }
    }
}
