package com.qihong.controller.message;

import com.qihong.controller.ResourceController;
import com.qihong.interceptor.LogInterceptor;
import com.qihong.log.LogCacheAppender;
import com.qihong.model.enums.MessageEventEnum;
import com.qihong.model.vo.MessageVO;
import com.qihong.service.MessageService;
import com.qihong.service.TaskService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * websocket
 * 配置前缀在
 * @see com.qihong.websocket.WebSocketConfig#configureMessageBroker(org.springframework.messaging.simp.config.MessageBrokerRegistry)
 */
@RestController
@Slf4j
public class WebsocketMessageController {

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    private ResourceController resourceController;

    @Autowired
    private MessageService messageService;

    @Autowired
    private TaskService taskService;


    @Data
    public static class WebsocketInitResponseVO {
        private String sessionId;
    }

    /**
     * 初始化订阅回调
     */
    @SubscribeMapping("/app/init")
    public WebsocketInitResponseVO handleSubscription(SimpMessageHeaderAccessor headerAccessor) {
        WebsocketInitResponseVO websocketInitResponseVO = new WebsocketInitResponseVO();
        websocketInitResponseVO.setSessionId(headerAccessor.getSessionId());
        return websocketInitResponseVO;
    }


    /**
     * 初始化订阅回调
     */
    @SubscribeMapping("/topic/log")
    public MessageVO handleSubscriptionTopLog(SimpMessageHeaderAccessor headerAccessor) {
        //获取之前的所有日志
        MessageVO logMessageInitVO = new MessageVO();
        logMessageInitVO.setPayload(LogCacheAppender.getLog());
        logMessageInitVO.setSubEvent("append");
        logMessageInitVO.setEvent(MessageEventEnum.Log);
        return logMessageInitVO;
    }


    /**
     * 任务列表订阅
     */
    @SubscribeMapping("/topic/task")
    public MessageVO handleTask(SimpMessageHeaderAccessor headerAccessor) {
        //获取之前的所有日志
        MessageVO logMessageInitVO = new MessageVO();
        logMessageInitVO.setPayload(LogCacheAppender.getLog());
        logMessageInitVO.setSubEvent("init");
        logMessageInitVO.setEvent(MessageEventEnum.Task);
        logMessageInitVO.setPayload(taskService.getCurrentTasks());

        return logMessageInitVO;
    }


    @SubscribeMapping("/resource/img/{url}")
    public MessageVO heartbeatApp2(SimpMessageHeaderAccessor headerAccessor) {
        String url = headerAccessor.getDestination();
        log.info("img :{}", url);


        url = new String(Base64.decodeBase64(StringUtils.remove(url, "/resource/img/")), StandardCharsets.UTF_8);

        //        simpMessagingTemplate.convertAndSendToUser(header.get("simpSessionId").toString(), "/client", new WebsocketEventMessageVO("notice", "收到心跳"));
        String[] apiSplit = StringUtils.splitByWholeSeparator(url, "api");
        String target = apiSplit[apiSplit.length - 1];
        String[] split = StringUtils.split(target, "/");
        URI uri = URI.create(url);
        String query = uri.getQuery();
        LogInterceptor.startWebsocketImgRequest(uri.getPath(), query);

        Map<String, String> stringStringMap = this.parseQueryString(query);

        ResponseEntity<byte[]> responseEntity = resourceController.bytePreview(split[1],
                Integer.parseInt(split[2]),
                split[3],
                Integer.parseInt(stringStringMap.getOrDefault("width", "-1")),
                Boolean.parseBoolean(stringStringMap.getOrDefault("original", "false")),
                Double.parseDouble(stringStringMap.getOrDefault("quality", "0.8")), null


        );
        if (responseEntity.hasBody()) {
//            WebsocketImgResourceVO websocketImgResourceVO = new WebsocketImgResourceVO();
//            websocketImgResourceVO.setData(responseEntity.getBody());
//            websocketImgResourceVO.setSrc(url);
            return new MessageVO().setEvent(MessageEventEnum.Resource).setSubEvent("image").setPayload(responseEntity.getBody());
        } else {
            return null;
        }
    }

    public Map<String, String> parseQueryString(String queryString) {
        Map<String, String> paramMap = new HashMap<>();

        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                String key = keyValue[0];
                String value = keyValue[1];
                paramMap.put(key, value);
            }
        }

        return paramMap;
    }

    @MessageMapping("/app/heartbeat")
    public void heartbeatApp23(Message message, @Headers Map<String, Object> header) {
        log.info("heartbeat :{}", message);
    }

}
