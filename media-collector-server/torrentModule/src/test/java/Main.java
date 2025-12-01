//import org.libtorrent4j.*;
//import org.libtorrent4j.alerts.*;
//import org.libtorrent4j.swig.torrent_flags_t;
//
//import java.io.File;
//import java.util.concurrent.CountDownLatch;
//
//public class Main {
//    public static void main(String[] args) throws InterruptedException {
//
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
//                        ((AddTorrentAlert) alert).handle().resume();
//                        break;
//                    case METADATA_RECEIVED:
//                        TorrentHandle      th = ((MetadataReceivedAlert) alert).handle();
//                        TorrentInfo ti = th.torrentFile();
//                        Priority[] p = th.filePriorities();
//                        p[0] = Priority.IGNORE;
//
//                        System.out.println("Expected priorities:");
//                        for (int i = 0; i < ti.numFiles(); i++)
//                            System.out.println(String.format("priority=%-8sfile=%s",
//                                    p[i],
//                                    ti.files().fileName(i)));
//                        System.out.println();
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
