
package com.app.dto;

import java.util.Date;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentBlockDTO {

    private UUID blockId;
    private UUID blockedUserId;

    private String fullName;
    private String userName;

    private Date createdOn;
}
