
package com.app.dto;

import java.util.Date;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConversationDTO {

    private UUID conversationId;
    private UUID friendRequestId;

    private UUID otherStudentId;
    private String otherStudentName;
    private String otherStudentUserName;

    private String lastMessage;
    private Date lastMessageOn;
}
