package com.qihong.service;

import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.Tv;
import com.qihong.model.entity.User;
import com.qihong.model.enums.MessageEventEnum;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.websocket.WebsocketService;
import com.torrent4j.model.PeerInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class MessageService {

    @Autowired
    private WebsocketService websocketService;

    @Autowired
    private IMovieService movieService;


    @Autowired
    private ITvService tvService;

    @Autowired
    private ICartoonService cartoonService;

    /**
     * 发送消息
     */
    private void sendMessage(MessageVO messageVO) {
        if (messageVO.getPersistence()) {
            //TODO 入库
        }
        if (CollectionUtils.isEmpty(messageVO.getUserId()) && CollectionUtils.isEmpty(messageVO.getSessionId())) {
            websocketService.sendEventToAllUser(messageVO);
        } else if (CollectionUtils.isNotEmpty(messageVO.getUserId())) {

            for (Integer userId : messageVO.getUserId()) {
                List<User> userList = websocketService.getUserList(userId, true);
                for (User user : userList) {
                    websocketService.sendEventToUser(user.getUuid(), messageVO);
                }
            }

        } else if (CollectionUtils.isNotEmpty(messageVO.getSessionId())) {
            for (String sessionId : messageVO.getSessionId()) {
                websocketService.sendEventToUser(sessionId, messageVO);
            }
        }


    }

    /**
     * 刷新info
     *
     * @param entityName 实体名称
     * @param entityIds  实体id列表
     */
    public void notifyRefreshInfo(String entityName, List<Integer> entityIds) {
        this.sendMessage(new MessageVO().setPayload(entityIds.toArray(new Integer[0])).setEvent(MessageEventEnum.RefreshEntity).setSubEvent(entityName));
    }

    /**
     * 刷新info
     *
     * @param entityName 实体名称
     * @param entityIds  实体id列表
     */
    public void notifyRefreshInfo(String entityName, Integer... entityIds) {
        this.sendMessage(new MessageVO()
                .setPayload(entityIds)
                .setEvent(MessageEventEnum.RefreshEntity)
                .setSubEvent(entityName));
    }

    /**
     * 删除
     *
     * @param entityName 实体名称
     * @param entityIds  实体id列表
     */
    public void notifyDeleteEntity(String entityName, Integer... entityIds) {
        this.sendMessage(new MessageVO()
                .setPayload(entityIds)
                .setEvent(MessageEventEnum.DeleteEntity)
                .setSubEvent(entityName));
    }

    /**
     * 发送下载任务状态（进度，peer数量等）
     */
    public void noticeDownloadTaskStatus(DownloadTaskStatusVO downloadTasks) {
        this.sendMessage(new MessageVO()
                .setEvent(MessageEventEnum.DownloadTask)
                .setSubEvent("status")
                .setPayload(downloadTasks));
    }

    /**
     * 发送下载任务peer节点状态
     */
    public void noticeDownloadTaskPeerStatus(String infoHash, PeerInfo peerInfo) {
        this.sendMessage(new MessageVO()
                .setEvent(MessageEventEnum.DownloadTask)
                .setSubEvent("peerStatus")
                .setTopic("/topic/downloadTaskDetail:" + infoHash)
                .setPayload(peerInfo));
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DownloadTaskPieceStatusVO {
        private String type;
        private String infoHash;
        private Integer pieceIndex;
    }


    public void noticeDownloadTaskPieceDone(DownloadTaskStatusVO downloadTaskStatusVO, Integer pieceIndex) {
        this.sendMessage(new MessageVO()
                .setEvent(MessageEventEnum.DownloadTask)
                .setSubEvent("piece")
                .setTopic("/topic/downloadTaskDetail:" + downloadTaskStatusVO.getInfoHash())
                .setPayload(new DownloadTaskPieceStatusVO("done", downloadTaskStatusVO.getInfoHash(), pieceIndex)));
    }

    /**
     * 发送下载任务块下载中
     */
    public void noticeDownloadingTaskPiece(DownloadTaskStatusVO downloadTaskStatusVO, Integer pieceIndex) {
        this.sendMessage(new MessageVO()
                .setEvent(MessageEventEnum.DownloadTask)
                .setTopic("/topic/downloadTaskDetail:" + downloadTaskStatusVO.getInfoHash())
                .setSubEvent("piece")
                .setPayload(new DownloadTaskPieceStatusVO("downloading", downloadTaskStatusVO.getInfoHash(), pieceIndex)));
    }


    /**
     * 添加实体
     *
     * @param entityName 实体名称
     * @param entityIds  实体id列表
     */
    public void notifyAddEntity(String entityName, Integer... entityIds) {

        for (Integer entityId : entityIds) {
            switch (entityName) {
                case "movie" -> {
                    MovieVO movieVO = new MovieVO();
                    movieVO.setId(entityId);
                    movieVO.setIsSimpleData(true);

                    List<Movie> list = movieService.selectMovieList(movieVO);
                    if (CollectionUtils.isNotEmpty(list)) {
                        this.sendMessage(new MessageVO()
                                .setPayload(MovieListResponseVO.from(list.get(0)))
                                .setEvent(MessageEventEnum.AddEntity)
                                .setSubEvent(entityName));
                    }
                }
                case "tv" -> {
                    TvVO tvVO = new TvVO();
                    tvVO.setId(entityId);
                    tvVO.setIsSimpleData(true);

                    List<Tv> list = tvService.selectTvList(tvVO);
                    if (CollectionUtils.isNotEmpty(list)) {
                        this.sendMessage(new MessageVO()
                                .setPayload(TvListResponseVO.from(list.get(0)))
                                .setEvent(MessageEventEnum.AddEntity)
                                .setSubEvent(entityName));
                    }
                }
                case "cartoon" -> {
                    CartoonVO cartoonVO = new CartoonVO();
                    cartoonVO.setId(entityId);
                    cartoonVO.setIsSimpleData(true);

                    List<Cartoon> list = cartoonService.selectCartoonList(cartoonVO);
                    if (CollectionUtils.isNotEmpty(list)) {
                        this.sendMessage(new MessageVO()
                                .setPayload(CartoonListResponseVO.from(list.get(0)))
                                .setEvent(MessageEventEnum.AddEntity)
                                .setSubEvent(entityName));
                    }
                }
            }
        }


    }

    public void notifyRefreshCartoonPage(Integer... cartoonPageId) {
//        this.sendMessageToAllUser("refreshCartoonPage", cartoonPageId);
    }

    /**
     * 发送日志
     */
    public void appendLog(String message) {
        this.sendMessage(new MessageVO()
                .setEvent(MessageEventEnum.Log)
                .setTopic("/topic/log")
                .setSubEvent("append")
                .setPayload(message));
    }


    /**
     * 通知消息已经处理
     *
     * @param userId    用户id
     * @param messageId 消息id
     */
    public void notifyMessageHandled(Integer userId, String messageId) {
        this.sendMessage(new MessageVO()
                .setSessionId(websocketService.getUserList(userId).stream().map(User::getUuid).toList())
                .setEvent(MessageEventEnum.Message)
                .setSubEvent("handled")
                .setPayload(messageId));
    }

    /**
     * 通知有影片需要匹配确认
     *
     * @param userId 用户id
     */
    public void notifyMovieMatchSelect(Integer userId,
                                       Boolean isNsfw,
                                       Integer movieId,
                                       String movieTitle,
                                       MovieScraperTypeEnum movieScraperTypeEnum,
                                       List<MovieMatchListResponseVO> list) {
        NotifyMovieMatchMessageVO notifyMovieMatchMessageVO = new NotifyMovieMatchMessageVO();
        notifyMovieMatchMessageVO.setMovieId(movieId);
        notifyMovieMatchMessageVO.setList(list);
        notifyMovieMatchMessageVO.setMovieTitle(movieTitle);
        notifyMovieMatchMessageVO.setType(movieScraperTypeEnum.getType());
        List<User> userList = websocketService.getUserList(userId, isNsfw);

        this.sendMessage(new MessageVO()
                .setSessionId(userList.stream().map(User::getUuid).toList())
                .setEvent(MessageEventEnum.Message)
                .setSubEvent("matchMovie")
                .setPayload(notifyMovieMatchMessageVO)
                .setMessageRemark(movieTitle)
                .setMessageTitle("待匹配影片"));
    }

    public void notifyTaskStatus(String status, TaskGroupVO.TaskItemVO taskItemVO) {
        //TODO 推送给管理员
        this.sendMessage(new MessageVO()
                .setEvent(MessageEventEnum.Task)
                .setSubEvent(status)
                .setPayload(taskItemVO)
                .setTopic("/topic/task")
        );
    }


}
