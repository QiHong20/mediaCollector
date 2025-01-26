package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.enums.MessageEventEnum;
import com.qihong.utils.UuidUtils;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class MessageVO {
    private String messageId = UuidUtils.getStringUuid();
    @JsonIgnore
    private MessageEventEnum event;

    @JsonProperty("event")
    public String event() {
        return event.getType();
    }

    private String subEvent;
    @JsonProperty("event")
    private String topic;
    /**
     * 用户id
     */
    private List<Integer> userId;

    /**
     * 会话id
     */
    @JsonIgnore
    private List<String> sessionId;
    /**
     * 是否持久化
     */
    @JsonIgnore
    private Boolean persistence = false;

//TODO 数据中心id        private String dataCenterId
    /**
     * 内容
     */
    private Object payload;

    private String messageTitle;

    private String messageRemark;

}
