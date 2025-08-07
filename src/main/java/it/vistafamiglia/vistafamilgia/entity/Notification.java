package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;

@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @Column(name = "title")
    @Size(min = 10, max = 100)
    private String title;

    @Column(name = "message")
    private String message;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    private boolean isRead;
}
