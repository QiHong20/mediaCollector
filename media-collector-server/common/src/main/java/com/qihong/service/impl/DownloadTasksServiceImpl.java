package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.vo.AddDownloadTaskRequestVO;
import com.qihong.model.vo.DownloadFileInfo;
import com.qihong.service.DownloadTasksService;
import com.qihong.model.mapper.DownloadTasksMapper;
import com.qihong.utils.FileUtils;
import com.qihong.utils.JsonUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.libtorrent4j.*;
import org.libtorrent4j.alerts.*;
import org.libtorrent4j.swig.torrent_flags_t;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 */
@Service
@Slf4j
public class DownloadTasksServiceImpl extends ServiceImpl<DownloadTasksMapper, DownloadTasks>
        implements DownloadTasksService {

    @Value("${libtorrnet4j.path:}")
    private String dllPath;

    private Boolean enabled = false;

    private Map<String, TorrentHandle> taskHandles = new ConcurrentHashMap<>();


    @Autowired
    private DownloadTasksService downloadTasksService;


    private SessionManager sessionManager;

    public Boolean isEnabled() {
        return enabled;
    }


    @PostConstruct
    public void init() {
        if (StringUtils.isEmpty(dllPath)) {
            enabled = false;
            return;
        }
        if (!FileUtils.isExist(dllPath)) {
            enabled = false;
            return;
        }
        log.info("正在初始化torrent");
        System.setProperty("libtorrent4j.jni.path", dllPath);
        try {
            log.info("Using libtorrent version: {}", LibTorrent.version());
        } catch (Exception e) {
            log.error("error is ", e);
        }
        sessionManager = new SessionManager();


        AlertListener listener = this.getAlertListener();
        sessionManager.addListener(listener);
        enabled = true;
        sessionManager.start();
        //初始化所有的正在下载的任务

        List<DownloadTasks> downloadTasksList = downloadTasksService.selectByStatus(1);
        for (DownloadTasks downloadTasks : downloadTasksList) {
            downloadTasksService.start(downloadTasks.getId());
        }


        log.info("初始化torrent结束");

    }

    private AlertListener getAlertListener() {
        return new AlertListener() {
            @Override
            public int[] types() {
                return null;
            }

            @Override
            public void alert(Alert<?> alert) {
                AlertType type = alert.type();

                switch (type) {
                    case ADD_TORRENT -> {
                        System.out.println("Torrent added");
                        TorrentHandle handle = ((AddTorrentAlert) alert).handle();
                        taskHandles.put(handle.infoHash().toHex(), handle);
                        //设置哪些文件需要下载(设置文件优先级
                        handle.resume();
                    }

                    case TORRENT_PAUSED -> {
                        TorrentPausedAlert torrentPausedAlert = (TorrentPausedAlert) alert;
                        String hex = torrentPausedAlert.handle().infoHash().toHex();
                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHex(hex);

                        // 数据库暂停
                        DownloadTasks downloadTasksUpdate = new DownloadTasks();
                        downloadTasksUpdate.setId(downloadTasks.getId());
                        downloadTasksUpdate.setStatus(3);
                        downloadTasksService.updateById(downloadTasksUpdate);
                    }
                    case TORRENT_RESUMED -> {
                        TorrentResumedAlert torrentResumedAlert = (TorrentResumedAlert) alert;
                        String hex = torrentResumedAlert.handle().infoHash().toHex();
                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHex(hex);

                        // 数据库暂停
                        DownloadTasks downloadTasksUpdate = new DownloadTasks();
                        downloadTasksUpdate.setId(downloadTasks.getId());
                        downloadTasksUpdate.setStatus(1);
                        downloadTasksService.updateById(downloadTasksUpdate);
                    }
                    case SAVE_RESUME_DATA -> {
                        SaveResumeDataAlert resumeAlert = (SaveResumeDataAlert) alert;
                        System.out.println("保存回复数据: ");

                        // 以infohash为文件名保存
//                        String filename = resumeAlert.handle().infoHash().toHex() + ".fastresume";
//                        try {
//                            Files.write(stateDir.resolve(filename), resumeData);
//                        } catch (IOException e) {
//                            e.printStackTrace();
//                        }
                    }
                    case FILE_COMPLETED -> {
                        FileCompletedAlert fileCompletedAlert = (FileCompletedAlert) alert;
                        log.info("文件下载完成:{}", fileCompletedAlert.index());
                    }
                    case FILE_PROGRESS -> {
                        FileProgressAlert fileProgressAlert = (FileProgressAlert) alert;
                        log.info("文件下载中:{}", fileProgressAlert.getFiles());
                    }
                    case METADATA_RECEIVED -> {
                        TorrentHandle th = ((MetadataReceivedAlert) alert).handle();

                        TorrentInfo ti = th.torrentFile();
                        Priority[] p = th.filePriorities();
                        p[0] = Priority.IGNORE;

                        FileStorage fileStorage = ti.files();

// 遍历所有文件
                        for (int i = 0; i < fileStorage.numFiles(); i++) {
                            String filePath = fileStorage.filePath(i);  // 完整路径（包含文件夹）
                            long fileSize = fileStorage.fileSize(i);    // 文件大小
                            boolean isPadFile = fileStorage.padFileAt(i); // 是否为填充文件（占位）

                            System.out.printf("文件 %d: %s (大小: %d bytes)%n", i, filePath, fileSize);
                        }
                        th.prioritizeFiles(p);
                    }
                    case BLOCK_FINISHED -> {
                        BlockFinishedAlert a = (BlockFinishedAlert) alert;
                        int pp = (int) (a.handle().status().progress() * 100);
                        System.out.println("Progress: " + pp + " for torrent name: " + a.torrentName());
                        System.out.println(sessionManager.stats().totalDownload());
                    }
                    case STATE_UPDATE -> {
                        StateUpdateAlert a = (StateUpdateAlert) alert;

                        List<TorrentStatus> status = a.status();
                        for (TorrentStatus s : status) {
                            log.info("Torrent status: {}", JsonUtils.toJson(s));
                        }
                    }
                    case TORRENT_CHECKED -> {
                    }
                    case PIECE_FINISHED -> {
                        //块下载完成
                    }
                    case STATE_CHANGED -> {
                    }
                    case TORRENT_FINISHED -> {
                        System.out.println("Torrent finished");
                    }
                }
            }
        };
    }

    @Override
    public DownloadTasks addMagnet(AddDownloadTaskRequestVO addDownloadTaskRequestVO) {
        String magnetUrl = addDownloadTaskRequestVO.getUrl();

        if (!isEnabled()) {
            throw new RuntimeException("下载服务不可用");
        }
        DownloadTasks downloadTasksDb = downloadTasksService.getByMagnetUrl(magnetUrl);
        if (downloadTasksDb != null) {
            downloadTasksService.start(downloadTasksDb.getId());
            return downloadTasksDb;
        }


        DownloadTasks downloadTasks = new DownloadTasks();
        downloadTasks.setMagnetUrl(magnetUrl);
        downloadTasks.setType(1);

        byte[] data = sessionManager.fetchMagnet(magnetUrl, 30, new File("/tmp"));
        TorrentInfo torrentInfo = new TorrentInfo(data);

        downloadTasks.setTotalSize(torrentInfo.totalSize());
        downloadTasks.setName(torrentInfo.name());
        downloadTasks.setInfoHash(torrentInfo.infoHash().toHex());
        downloadTasks.setFileCount(torrentInfo.numFiles());
        downloadTasks.setPieceAmount(torrentInfo.numPieces());
        //TODO 优化存储位置
        downloadTasks.setDownloadPath("D://testTorrent");
        downloadTasks.setPieceLength(torrentInfo.pieceLength());
        List<DownloadFileInfo> files = new ArrayList<>();
        for (int i = 0; i < torrentInfo.numFiles(); i++) {
            DownloadFileInfo downloadFileInfo = new DownloadFileInfo();
            downloadFileInfo.setNeedDownload(false);
            downloadFileInfo.setFileSize(torrentInfo.files().fileSize(i));
            downloadFileInfo.setPath(torrentInfo.files().filePath(i));
            for (String filePath : addDownloadTaskRequestVO.getFileList()) {
                if (StringUtils.equalsIgnoreCase(filePath, downloadFileInfo.getPath())) {
                    downloadFileInfo.setNeedDownload(true);
                }
            }


            downloadFileInfo.setIndex(i);
            files.add(downloadFileInfo);
        }


        downloadTasks.setFiles(JsonUtils.toJson(files));

        downloadTasksService.save(downloadTasks);


        return downloadTasks;
    }

    @Override
    public DownloadTasks magnetInfo(String magnetUrl) {
        if (!isEnabled()) {
            throw new RuntimeException("下载服务不可用");
        }
        DownloadTasks downloadTasks = new DownloadTasks();
        DownloadTasks downloadTasksDb = downloadTasksService.getByMagnetUrl(magnetUrl);
        if (downloadTasksDb != null) {
            downloadTasks.setId(downloadTasksDb.getId());
        }


        downloadTasks.setMagnetUrl(magnetUrl);
        downloadTasks.setType(1);

        byte[] data = sessionManager.fetchMagnet(magnetUrl, 30, new File("/tmp"));
        TorrentInfo torrentInfo = new TorrentInfo(data);

        downloadTasks.setTotalSize(torrentInfo.totalSize());
        downloadTasks.setName(torrentInfo.name());
        downloadTasks.setInfoHash(torrentInfo.infoHash().toHex());
        downloadTasks.setFileCount(torrentInfo.numFiles());
        downloadTasks.setPieceAmount(torrentInfo.numPieces());
        //TODO 优化存储位置
        downloadTasks.setDownloadPath("D://testTorrent");
        downloadTasks.setPieceLength(torrentInfo.pieceLength());
        List<DownloadFileInfo> files = new ArrayList<>();
        for (int i = 0; i < torrentInfo.numFiles(); i++) {
            DownloadFileInfo downloadFileInfo = new DownloadFileInfo();
            downloadFileInfo.setNeedDownload(true);
            downloadFileInfo.setFileSize(torrentInfo.files().fileSize(i));
            downloadFileInfo.setPath(torrentInfo.files().filePath(i));
            downloadFileInfo.setIndex(i);
            files.add(downloadFileInfo);
        }

        downloadTasks.setFileList(files);
        return downloadTasks;
    }

    /**
     * 启动任务
     */
    @Override
    public void start(Long id) {
        DownloadTasks downloadTasks = downloadTasksService.getById(id);
        log.info("正在启动任务:{}", downloadTasks.getName());
        sessionManager.download(downloadTasks.getMagnetUrl(), new File(downloadTasks.getDownloadPath()), new torrent_flags_t());

    }

    @Override
    public void pause(Long taskId) {
        DownloadTasks downloadTasks = downloadTasksService.getById(taskId);
        TorrentHandle torrentHandle = taskHandles.get(downloadTasks.getInfoHash());
        torrentHandle.pause();


    }

    @Override
    public List<DownloadTasks> selectByStatus(Integer status) {
        return downloadTasksService.list(new LambdaQueryWrapper<DownloadTasks>().eq(DownloadTasks::getStatus, status));
    }

    @Override
    public DownloadTasks getByInfoHex(String hex) {
        return downloadTasksService.getOne(new LambdaQueryWrapper<DownloadTasks>().eq(DownloadTasks::getInfoHash, hex));
    }

    @Override
    public void resume(Long taskId) {
        DownloadTasks downloadTasks = downloadTasksService.getById(taskId);
        TorrentHandle torrentHandle = taskHandles.get(downloadTasks.getInfoHash());
        torrentHandle.resume();
    }

    @Override
    public DownloadTasks getByMagnetUrl(String magnetUrl) {
        return downloadTasksService.getOne(new LambdaQueryWrapper<DownloadTasks>().eq(DownloadTasks::getMagnetUrl, magnetUrl));
    }
}




