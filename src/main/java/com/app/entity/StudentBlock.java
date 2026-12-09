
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
@Table(
    name = "tb_student_blocks",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"blocker_id", "blocked_id"}
    )
)
public class StudentBlock {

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
    @Column(name = "blocker_id", nullable = false)
    private UUID blockerId;

    @Type(type = "uuid-char")
    @Column(name = "blocked_id", nullable = false)
    private UUID blockedId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_on", nullable = false)
    private Date createdOn;

    @PrePersist
    public void beforeInsert() {
        createdOn = new Date();
    }
}
