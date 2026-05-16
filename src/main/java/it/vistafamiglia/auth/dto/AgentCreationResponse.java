package it.vistafamiglia.auth.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.UUID;

/**
 * DTO pour la réponse de création d'un compte agent
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentCreationResponse {

    private UUID userId;
    private String email;
    private String firstName;
    private String lastName;
    private String secretCode;
    private String message;
}
