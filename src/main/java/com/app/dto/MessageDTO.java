
package com.app.dto;

import java.util.Date;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageDTO {

    private UUID messageId;
    private UUID conversationId;

    private UUID senderId;
    private String senderName;
    private String senderUserName;

    private String messageText;
    private Date createdOn;
}
