
package com.app.entity;

import java.util.Date;
import java.util.UUID;

import javax.persistence.*;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tb_student_reports")
public class StudentReport {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Type(type = "uuid-char")
    @Column(name = "id", nullable = false)
    private UUID id;

    @Type(type = "uuid-char")
    @Column(name = "reporter_id")
    private UUID reporterId;

    @Type(type = "uuid-char")
    @Column(name = "reported_id")
    private UUID reportedId;

    @Column(name = "category",
            nullable = false, length = 50)
    private String category;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "status",
            nullable = false, length = 20)
    private String status = "PENDING";

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_on", nullable = false)
    private Date createdOn;

    @PrePersist
    public void beforeInsert() {
        createdOn = new Date();
    }
}
