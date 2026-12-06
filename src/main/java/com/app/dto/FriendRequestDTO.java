
package com.app.dto;

import java.util.Date;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FriendRequestDTO {

    private UUID requestId;

    private UUID senderId;
    private String senderName;
    private String senderUserName;

    private UUID receiverId;
    private String receiverName;
    private String receiverUserName;

    private String status;

    private Date createdOn;
    private Date modifiedOn;
}
