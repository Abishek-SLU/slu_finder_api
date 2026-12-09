
package com.app.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentReportDTO {

    private UUID reportedUserId;

    private String category;

    private String description;
}
