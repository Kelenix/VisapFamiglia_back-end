package it.vistafamiglia.reference.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO pour la mise à jour d'un type d'institution
 */
@Data
public class InstitutionTypeUpdateRequest {
    
    @Size(max = 50, message = "Le code ne peut pas dépasser 50 caractères")
    private String code;
    
    @Size(max = 255, message = "Le nom ne peut pas dépasser 255 caractères")
    private String name;
    
    private String description;
    
    @Size(max = 500, message = "L'URL du site web ne peut pas dépasser 500 caractères")
    private String websiteUrl;
    
    private Integer displayOrder;
    
    private Boolean active;
}

