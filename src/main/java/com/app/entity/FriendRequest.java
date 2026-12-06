
package com.app.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tb_friend_requests")
public class FriendRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Type(type = "uuid-char")
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Type(type = "uuid-char")
    @Column(name = "sender_id", nullable = false)
    private UUID senderId;

    @Type(type = "uuid-char")
    @Column(name = "receiver_id", nullable = false)
    private UUID receiverId;

    @Type(type = "uuid-char")
    @Column(name = "user_low_id", nullable = false)
    private UUID userLowId;

    @Type(type = "uuid-char")
    @Column(name = "user_high_id", nullable = false)
    private UUID userHighId;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "PENDING";

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_on", nullable = false, updatable = false)
    private Date createdOn;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "modified_on", nullable = false)
    private Date modifiedOn;

    @PrePersist
    public void beforeInsert() {
        Date now = new Date();
        createdOn = now;
        modifiedOn = now;
    }

    @PreUpdate
    public void beforeUpdate() {
        modifiedOn = new Date();
    }
}
