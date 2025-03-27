package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.vo.AddDownloadTaskRequestVO;
import com.qihong.model.vo.DownloadFileInfo;
import com.qihong.service.DownloadTasksFileService;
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
import java.util.*;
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


    @Autowired
    private DownloadTasksFileService downloadTasksFileService;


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

            private void initFilePriority(TorrentHandle handle) {
                Priority[] p = handle.filePriorities();

                List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByInfoHash(handle.infoHash().toHex());

                for (DownloadTasksFile downloadTasksFile : downloadTasksFiles) {

                    if (Objects.equals(downloadTasksFile.getNeedDownload(), 0)
                            || Objects.equals(downloadTasksFile.getStatus(), 2)) {
                        p[downloadTasksFile.getIndex()] = Priority.IGNORE;
                    }

                }
                handle.prioritizeFiles(p);
            }

            @Override
            public void alert(Alert<?> alert) {
                AlertType type = alert.type();

                switch (type) {
                    case ADD_TORRENT -> {
                        System.out.println("Torrent added");
                        TorrentHandle handle = ((AddTorrentAlert) alert).handle();
                        this.initFilePriority(handle);
                        taskHandles.put(handle.infoHash().toHex(), handle);

                        //设置哪些文件需要下载(设置文件优先级
                        handle.resume();
                    }

                    case TORRENT_PAUSED -> {
                        TorrentPausedAlert torrentPausedAlert = (TorrentPausedAlert) alert;
                        String hex = torrentPausedAlert.handle().infoHash().toHex();
                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);

                        // 数据库暂停
                        DownloadTasks downloadTasksUpdate = new DownloadTasks();
                        downloadTasksUpdate.setId(downloadTasks.getId());
                        downloadTasksUpdate.setStatus(3);
                        downloadTasksService.updateById(downloadTasksUpdate);
                    }
                    case TORRENT_RESUMED -> {
                        TorrentResumedAlert torrentResumedAlert = (TorrentResumedAlert) alert;
                        TorrentHandle handle = torrentResumedAlert.handle();
                        String hex = handle.infoHash().toHex();
                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
                        if (downloadTasks != null) {
                            // 数据库暂停
                            DownloadTasks downloadTasksUpdate = new DownloadTasks();
                            downloadTasksUpdate.setId(downloadTasks.getId());
                            downloadTasksUpdate.setStatus(1);
                            downloadTasksService.updateById(downloadTasksUpdate);
                        }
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

                        int fileIndex = fileCompletedAlert.index();

                        TorrentHandle handle = fileCompletedAlert.handle();

                        String hex = handle.infoHash().toHex();

//                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
                        DownloadTasksFile downloadTasksFile = downloadTasksFileService.getByInfoHashAndIndex(handle.infoHash().toHex(), fileIndex);
                        DownloadTasksFile downloadTasksFileUpdate = new DownloadTasksFile();
                        downloadTasksFileUpdate.setId(downloadTasksFile.getId());
                        downloadTasksFileUpdate.setStatus(2);
                        downloadTasksFileService.updateById(downloadTasksFile);

                        log.info("文件下载完成:{}", fileCompletedAlert.index());


                    }
                    case FILE_PROGRESS -> {
                        FileProgressAlert fileProgressAlert = (FileProgressAlert) alert;
                        log.info("文件下载中:{}", fileProgressAlert.getFiles());
                    }
                    case METADATA_RECEIVED -> {
                        TorrentHandle handle = ((MetadataReceivedAlert) alert).handle();
                        this.initFilePriority(handle);

                        log.info("METADATA_RECEIVED:");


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
                        TorrentFinishedAlert torrentFinishedAlert = (TorrentFinishedAlert) alert;

                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(torrentFinishedAlert.handle().infoHash().toHex());
                        DownloadTasks downloadTasksUpdate = new DownloadTasks();
                        downloadTasksUpdate.setId(downloadTasks.getId());
                        downloadTasksUpdate.setStatus(2);
                        downloadTasksUpdate.setCompleteTime(new Date());

                        downloadTasksService.updateById(downloadTasksUpdate);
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
        List<DownloadTasksFile> files = new ArrayList<>();
        downloadTasksService.save(downloadTasks);

        for (int i = 0; i < torrentInfo.numFiles(); i++) {
            DownloadTasksFile downloadTasksFile = new DownloadTasksFile();
            downloadTasksFile.setNeedDownload(0);
            downloadTasksFile.setInfoHash(downloadTasks.getInfoHash());
            downloadTasksFile.setTaskId(downloadTasks.getId());
            downloadTasksFile.setDownloadPath(new File(downloadTasks.getDownloadPath(), downloadTasks.getName()).getAbsolutePath());
            downloadTasksFile.setFileSize(torrentInfo.files().fileSize(i));
            downloadTasksFile.setFilePath(torrentInfo.files().filePath(i));
            for (String filePath : addDownloadTaskRequestVO.getFileList()) {
                if (StringUtils.equalsIgnoreCase(filePath, downloadTasksFile.getFilePath())) {
                    downloadTasksFile.setNeedDownload(1);
                }
            }
            downloadTasksFile.setIndex(i);
            downloadTasksFileService.save(downloadTasksFile);
            files.add(downloadTasksFile);
        }


//        downloadTasks.setFiles(JsonUtils.toJson(files));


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
        downloadTasks.setTorrentInfo(torrentInfo);
        return downloadTasks;
    }

    /**
     * 启动任务
     */
    @Override
    public void start(Long id) {
        DownloadTasks downloadTasks = downloadTasksService.getById(id);
        log.info("正在启动任务:{}", downloadTasks.getName());
//        sessionManager.download(downloadTasks.getMagnetUrl(), new File(downloadTasks.getDownloadPath()), new torrent_flags_t());
        DownloadTasks downloadTasksNew = downloadTasksService.magnetInfo(downloadTasks.getMagnetUrl());
        sessionManager.download(downloadTasksNew.getTorrentInfo(),
                new File(downloadTasks.getDownloadPath()),
                new File("D://testTorrent//resume"),
                new Priority[]{Priority.DEFAULT,Priority.IGNORE},
                null,
                new torrent_flags_t());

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
    public DownloadTasks getByInfoHash(String hex) {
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




