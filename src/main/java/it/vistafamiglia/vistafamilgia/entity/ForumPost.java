package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.*;

@Entity
public class ForumPost {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ForumThread thread;

    @ManyToOne
    private User createdBy;

    private String content;
    private boolean isFlagged;

}
