package com.qihong.handler;

import com.qihong.model.Metainfo;
import com.qihong.utils.Bencoding;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class TrackerHandler {
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public List<InetSocketAddress> announce(Metainfo metainfo) {
        try {
            String trackerUrl = buildAnnounceUrl(metainfo);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(trackerUrl))
                    .timeout(Duration.ofSeconds(15))
                    .build();

            HttpResponse<byte[]> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofByteArray());

            return parseTrackerResponse(response.body());

        } catch (Exception e) {
            System.err.println("Tracker通信失败: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private String buildAnnounceUrl(Metainfo metainfo) throws UnsupportedEncodingException {
        String baseUrl = metainfo.getAnnounce();
        String infoHash = URLEncoder.encode(
                new String(metainfo.getInfoHash(), StandardCharsets.ISO_8859_1),
                StandardCharsets.ISO_8859_1);

        return baseUrl + "?" + String.join("&",
                "info_hash=" + infoHash,
                "peer_id=" + URLEncoder.encode("-JT0001-123456789012", StandardCharsets.ISO_8859_1),
                "port=6881",
                "uploaded=0",
                "downloaded=0",
                "left=" + metainfo.getTotalLength(),
                "compact=1",
                "event=started"
        );
    }

    private List<InetSocketAddress> parseTrackerResponse(byte[] response) throws IOException {
        Map<String, Object> dict = (Map<String, Object>) Bencoding.decode(response);

        if (dict.containsKey("failure reason")) {
            throw new IOException("Tracker错误: " + dict.get("failure reason"));
        }

        List<InetSocketAddress> peers = new ArrayList<>();

        // 解析紧凑格式的peer列表
        String peersCompact = (String) dict.get("peers");
        byte[] peersData = peersCompact.getBytes(StandardCharsets.ISO_8859_1);

        for (int i = 0; i < peersData.length; i += 6) {
            String ip = String.format("%d.%d.%d.%d",
                    peersData[i] & 0xFF, peersData[i+1] & 0xFF,
                    peersData[i+2] & 0xFF, peersData[i+3] & 0xFF);
            int port = ((peersData[i+4] & 0xFF) << 8) | (peersData[i+5] & 0xFF);

            peers.add(new InetSocketAddress(ip, port));
        }

        System.out.println("从Tracker获取到 " + peers.size() + " 个peer");
        return peers;
    }
}
