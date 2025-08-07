package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UserService {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private PremiumService service;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    private LocalDateTime subscribedAt;
}
