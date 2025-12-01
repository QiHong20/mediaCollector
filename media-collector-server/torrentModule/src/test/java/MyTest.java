//import org.libtorrent4j.*;
//import org.libtorrent4j.alerts.*;
//import org.libtorrent4j.swig.torrent_flags_t;
//
//import java.io.File;
//import java.util.concurrent.CountDownLatch;
//
//public class MyTest {
//    public static void main(String[] args) throws InterruptedException {
//        System.out.println("Using libtorrent version: " + LibTorrent.version());
//
//        final SessionManager s = new SessionManager();
//
//        final CountDownLatch signal = new CountDownLatch(1);
//
//        s.addListener(new AlertListener() {
//            @Override
//            public int[] types() {
//                return null;
//            }
//
//            @Override
//            public void alert(Alert<?> alert) {
//                AlertType type = alert.type();
//
//                switch (type) {
//                    case ADD_TORRENT:
//                        System.out.println("Torrent added");
//                        TorrentHandle handle = ((AddTorrentAlert) alert).handle();
//                        handle.resume();
//                        break;
//                    case SAVE_RESUME_DATA:
//                        SaveResumeDataAlert resumeAlert = (SaveResumeDataAlert) alert;
//
//                        System.out.println("保存回复数据: ");
//                        // 以infohash为文件名保存
/// /                        String filename = resumeAlert.handle().infoHash().toHex() + ".fastresume";
/// /                        try {
/// /                            Files.write(stateDir.resolve(filename), resumeData);
/// /                        } catch (IOException e) {
/// /                            e.printStackTrace();
/// /                        }
//                        break;
//                    case METADATA_RECEIVED:
//                        TorrentHandle th = ((MetadataReceivedAlert) alert).handle();
//                        TorrentInfo ti = th.torrentFile();
//                        Priority[] p = th.filePriorities();
//                        p[0] = Priority.IGNORE;
//
////                        System.out.println("Expected priorities:");
////                        for (int i = 0; i < ti.numFiles(); i++)
////                            System.out.println(String.format("priority=%-8sfile=%s",
////                                    p[i],
////                                    ti.files().fileName(i)));
////                        System.out.println();
//                        FileStorage fileStorage = ti.files();
//
//// 遍历所有文件
//                        for (int i = 0; i < fileStorage.numFiles(); i++) {
//                            String filePath = fileStorage.filePath(i);  // 完整路径（包含文件夹）
//                            long fileSize = fileStorage.fileSize(i);    // 文件大小
//                            boolean isPadFile = fileStorage.padFileAt(i); // 是否为填充文件（占位）
//
//                            System.out.printf("文件 %d: %s (大小: %d bytes)%n", i, filePath, fileSize);
//                        }
//                        th.prioritizeFiles(p);
//                        break;
//                    case BLOCK_FINISHED:
//                        BlockFinishedAlert a = (BlockFinishedAlert) alert;
//                        int pp = (int) (a.handle().status().progress() * 100);
//                        System.out.println("Progress: " + pp + " for torrent name: " + a.message());
//                        System.out.println(s.stats().totalDownload());
//                        break;
//                    case TORRENT_FINISHED:
//                        System.out.println("Torrent finished");
//                        signal.countDown();
//                        break;
//                }
//            }
//        });
//
//        s.start();
//
/// /
//        s.download("magnet:?xt=urn:btih:3b245504cf5f11bbdbe1201cea6a6bf45aee1bc0&tr=udp%3A%2F%2Ftracker.openbittorrent.com%3A80",
//                new File("D:\\test\\testMagnet"),new torrent_flags_t()
//        );
//
//
//        signal.await();
//
//        s.stop();
//    }
//}
