package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.*;

@Entity
public class ForumThread {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title")
    private String title;

    @ManyToOne
    private User createdBy;

}
