package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class PremiumService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "description")
    private String description;
}
