package it.vistafamiglia.vistafamilgia.auth.dto;

import it.vistafamiglia.vistafamilgia.user.entity.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class RegisterRequest {
    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String password;
    private Set<RoleName> roles;
}
