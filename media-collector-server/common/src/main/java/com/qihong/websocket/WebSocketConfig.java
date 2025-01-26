package com.qihong.websocket;

import com.qihong.model.entity.User;
import com.qihong.utils.JWTUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Configuration
@EnableWebSocketMessageBroker
@Slf4j
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private WebsocketService websocketService;


    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/websocket")
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
                        return true;
                    }

                    @Override
                    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {

                    }
                })
//                .setHandshakeHandler(new WebSocketTransportHandler())
                .setAllowedOriginPatterns("*")
                .withSockJS();

        registry.addEndpoint("/websocketApp")
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
                        return true;
                    }

                    @Override
                    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {

                    }
                })
//                .setHandshakeHandler(new WebSocketTransportHandler())
                .setAllowedOriginPatterns("*");


    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        taskScheduler.setPoolSize(1);
        taskScheduler.setThreadNamePrefix("heartBeatTask-");
        taskScheduler.initialize();
        registry.enableSimpleBroker("/queue", "/topic", "user")
                .setTaskScheduler(taskScheduler)
                .setHeartbeatValue(new long[]{30000, 30000});
//        registry.setApplicationDestinationPrefixes("/app");
        registry.setApplicationDestinationPrefixes("/");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {

        registration.interceptors(new ChannelInterceptor() {

            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor wrap = StompHeaderAccessor.wrap(message);
                switch (wrap.getMessageType()) {
                    case CONNECT ->{
                        log.info("新的连接:{}", wrap.getSessionId());
                        try {
                            String passcode = wrap.getPasscode();
                            User user = JWTUtils.parse(passcode);
                            if (!StringUtils.equals(wrap.getLogin(), user.getUsername())) {
                                throw new MessageDeliveryException("非法的用户");
                            }
                            websocketService.addUser(wrap.getSessionId(), user);
                        } catch (Exception e) {
                            throw new MessageDeliveryException(e.getMessage());
                        }
                    }
                    case DISCONNECT -> {
                        log.info("连接断开:{}", wrap.getSessionId());
                        websocketService.removeUser(wrap.getSessionId());
                    }
                    case OTHER -> log.info("未知的指令：{}", wrap.getCommand());
                }
                return message;
            }
        });
    }

    @Override
    public void configureClientOutboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
//                StompHeaderAccessor wrap = StompHeaderAccessor.wrap(message);
                return message;
            }
        });
    }


    //    @Override
//    public void configureWebSocketTransport(WebSocketTransportRegistration registry) {
//        registry.addDecoratorFactory(new WebSocketHandlerDecoratorFactory() {
//            @Override
//            public WebSocketHandler decorate(WebSocketHandler handler) {
//                return new WebSocketHandlerDecorator(handler) {
//                    @Override
//                    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
//                        log.info("sessionatt is {}", JsonUtils.toJson(session.getAttributes()));
//                        log.info("sessionattatt is {}", JsonUtils.toJson(session.getPrincipal()));
//                        log.info("getHandshakeHeaders is {}", JsonUtils.toJson(session.getHandshakeHeaders()));
//                        super.afterConnectionEstablished(session);
//                    }
//                };
//            }
//        });
//
//    }
}
