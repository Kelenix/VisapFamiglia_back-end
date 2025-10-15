package it.vistafamiglia.auth.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO pour la connexion d'un agent avec code secret
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentLoginRequest {
    
    @NotBlank(message = "L'email est obligatoire")
    private String email;
    
    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;
    
    @NotBlank(message = "Le code secret est obligatoire")
    private String secretCode;
}
