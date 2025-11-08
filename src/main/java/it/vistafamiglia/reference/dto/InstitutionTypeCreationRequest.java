package it.vistafamiglia.reference.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO pour la création d'un type d'institution
 */
@Data
public class InstitutionTypeCreationRequest {
    
    @NotBlank(message = "Le code est obligatoire")
    @Size(max = 50, message = "Le code ne peut pas dépasser 50 caractères")
    private String code;
    
    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 255, message = "Le nom ne peut pas dépasser 255 caractères")
    private String name;
    
    private String description;
    
    @Size(max = 500, message = "L'URL du site web ne peut pas dépasser 500 caractères")
    private String websiteUrl;
    
    private Integer displayOrder;
}

