package it.vistafamiglia.configuration.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "site_configs")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SiteConfig {

    @Id
    @Column(name = "config_key", length = 100)
    private String key;

    @Column(name = "config_value", columnDefinition = "TEXT", nullable = false)
    private String value;

    @Column(name = "description", length = 255)
    private String description;
}
