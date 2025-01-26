package com.qihong.websocket;

import com.qihong.model.entity.User;
import com.qihong.model.vo.MessageVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class WebsocketService {


    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;



    private Map<Integer, Map<String, User>> userMap = new ConcurrentHashMap<>();
    private Map<String, User> sessionId2UserMap = new ConcurrentHashMap<>();


    public void removeUser(String sessionId) {
        User user = sessionId2UserMap.get(sessionId);

        if (user != null) {
            userMap.get(user.getId()).remove(user.getUuid());
        }
        sessionId2UserMap.remove(sessionId);
    }

    public void addUser(String sessionId, User user) {
        sessionId2UserMap.put(sessionId, user);
        userMap.computeIfAbsent(user.getId(), key -> new ConcurrentHashMap<>()).put(user.getUuid(), user);
    }


    public List<User> getUserList(Integer userId, Boolean nsfw) {
        try {
            if (nsfw) {
                return userMap.get(userId).values().stream().filter(User::getShowNsfw).toList();
            } else {
                return userMap.get(userId).values().stream().toList();
            }
        } catch (Exception e) {
            log.error("error is", e);
            return new ArrayList<>();
        }

    }

    public List<User> getUserList(Integer userId) {
        try {

            return userMap.get(userId).values().stream().toList();
        } catch (Exception e) {
            log.error("error is", e);
            return new ArrayList<>();
        }

    }

    public User getUser(Integer userId, String uuid) {
        try {
            return userMap.get(userId).get(uuid);
        } catch (Exception e) {
            log.error("error is", e);
            return null;
        }
    }

    public User getUser(String sessionId) {
        try {
            return sessionId2UserMap.get(sessionId);
        } catch (Exception e) {
            log.error("error is", e);
            return null;
        }
    }




    public void sendEventToAllUser(MessageVO data) {

        simpMessagingTemplate.convertAndSend(StringUtils.isNotEmpty(data.getTopic()) ? data.getTopic() : "/topic/message", data);
    }


    /**
     * 发送给具体一个用户连接
     * @param uuid 会话id
     */
    public void sendEventToUser(String uuid, Object data) {
        simpMessagingTemplate.convertAndSend("/topic/" + uuid + "/message", data);
    }


    public void sendEventToUser(Integer userId, MessageVO data) {
        List<User> userList = getUserList(userId, false);
        for (User user : userList) {
            simpMessagingTemplate.convertAndSend("/topic/" + user.getUuid() + "/message", data);

        }
    }


}
