package it.vistafamiglia.vistafamilgia.user.dto;

import it.vistafamiglia.vistafamilgia.user.entity.RoleName;

import java.util.Set;
import java.util.UUID;

public record UserDto(
        UUID id,
        String email,
        Set<RoleName> roles,
        RoleName primaryRole,
        String preferredLocale,
        Boolean premiumActive,
        Boolean emailVerified
) {}


