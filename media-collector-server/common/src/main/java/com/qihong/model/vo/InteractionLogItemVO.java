package com.qihong.model.vo;

import com.torrent4j.model.InteractionLogItem;
import lombok.Data;

import java.util.Date;

@Data
public class InteractionLogItemVO {
    private String messageType;
    private boolean incoming;
    private String desc;
    private Date timestamp;

    private String connectionMode;
    private boolean isEncrypted;
    private Integer requestingPieceCount;

    public static InteractionLogItemVO from(InteractionLogItem interactionLogItem) {
        InteractionLogItemVO interactionLogItemVO = new InteractionLogItemVO();
        interactionLogItemVO.setMessageType(interactionLogItem.getMessageType().name());
        interactionLogItemVO.setIncoming(interactionLogItem.isIncoming());
        interactionLogItemVO.setTimestamp(new Date(interactionLogItem.getTimestamp()));
        interactionLogItemVO.setDesc(interactionLogItem.getDesc());
        if (interactionLogItem.getConnectionMode() != null) {
            interactionLogItemVO.setConnectionMode(interactionLogItem.getConnectionMode().name());
        }
        interactionLogItemVO.setEncrypted(interactionLogItem.isEncrypted());
        interactionLogItemVO.setRequestingPieceCount(interactionLogItem.getRequestingPieceCount());
        return interactionLogItemVO;
    }
}
