package it.vistafamiglia.reference.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO pour la réponse contenant les informations d'un type d'institution
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionTypeResponse {
    
    private Long id;
    private String code;
    private String name;
    private String description;
    private String imageUrl;
    private String websiteUrl;
    private Boolean active;
    private Integer displayOrder;
    private Instant createdAt;
    private Instant updatedAt;
}

