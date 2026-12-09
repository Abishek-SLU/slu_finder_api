
package com.app.entity;

import java.io.Serializable;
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
    name = "tb_messages",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {
            "conversation_id",
            "sender_id",
            "client_message_id"
        }
    )
)
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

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
    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Type(type = "uuid-char")
    @Column(name = "sender_id", nullable = false)
    private UUID senderId;

    @Type(type = "uuid-char")
    @Column(name = "client_message_id")
    private UUID clientMessageId;

    @Column(
        name = "message_text",
        nullable = false,
        columnDefinition = "TEXT"
    )
    private String messageText;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_on", nullable = false)
    private Date createdOn;

    @PrePersist
    public void beforeInsert() {
        createdOn = new Date();
    }
}
