package it.vistafamiglia.auth;

import it.vistafamiglia.auth.controller.AuthController;
import it.vistafamiglia.auth.dto.LoginRequest;
import it.vistafamiglia.auth.service.PasswordResetService;
import it.vistafamiglia.securite.JwtService;
import it.vistafamiglia.securite.LoginRateLimiterService;
import it.vistafamiglia.student.service.StudentOnboardingService;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.mapper.UserMapper;
import it.vistafamiglia.user.repository.UserRepository;
import it.vistafamiglia.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock AuthenticationManager    authManager;
    @Mock JwtService               jwtService;
    @Mock UserService              userService;
    @Mock UserMapper               userMapper;
    @Mock StudentOnboardingService onboardingService;
    @Mock UserRepository           userRepository;
    @Mock PasswordEncoder          passwordEncoder;
    @Mock LoginRateLimiterService  rateLimiter;
    @Mock PasswordResetService     passwordResetService;
    @Mock HttpServletResponse      httpResponse;
    @Mock HttpServletRequest       httpRequest;
    @InjectMocks AuthController    controller;

    private User validUser;

    @BeforeEach
    void setUp() {
        validUser = new User();
        validUser.setId(UUID.randomUUID());
        validUser.setEmail("admin@test.com");
        validUser.setPasswordHash("hashed");
        validUser.setRoles(Set.of(RoleName.ROLE_ADMIN));
        validUser.setAccountActivated(true);
        validUser.setDeleted(false);
        when(rateLimiter.tryConsume(anyString())).thenReturn(true);
        when(httpRequest.getRemoteAddr()).thenReturn("127.0.0.1");
    }

    private LoginRequest req(String email, String pwd) {
        LoginRequest r = new LoginRequest();
        r.setEmail(email);
        r.setPassword(pwd);
        return r;
    }

    @Test
    void login_valid_returns200() {
        var auth = new UsernamePasswordAuthenticationToken(validUser, null, validUser.getAuthorities());
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(validUser));
        when(authManager.authenticate(any())).thenReturn(auth);
        when(jwtService.genereLeToken(any(), any())).thenReturn("jwt-token");
        var resp = controller.login(req("admin@test.com","Pass@1"), httpResponse, httpRequest);
        assertEquals(200, resp.getStatusCode().value());
    }

    @Test
    void login_unknownEmail_throwsBadCredentials() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(authManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));
        assertThrows(BadCredentialsException.class,
                () -> controller.login(req("unknown@test.com","x"), httpResponse, httpRequest));
    }

    @Test
    void login_wrongPassword_throwsBadCredentials() {
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(validUser));
        when(authManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));
        assertThrows(BadCredentialsException.class,
                () -> controller.login(req("admin@test.com","wrong"), httpResponse, httpRequest));
    }

    @Test
    void login_agentUsingStandardEndpoint_throwsBadCredentials() {
        User agent = new User();
        agent.setId(UUID.randomUUID());
        agent.setEmail("agent@test.com");
        agent.setRoles(Set.of(RoleName.ROLE_AGENT));
        agent.setDeleted(false);
        agent.setAccountActivated(true);
        when(userRepository.findByEmail("agent@test.com")).thenReturn(Optional.of(agent));
        assertThrows(BadCredentialsException.class,
                () -> controller.login(req("agent@test.com","p"), httpResponse, httpRequest));
    }

    @Test
    void login_rateLimitExceeded_returns429() {
        when(rateLimiter.tryConsume(anyString())).thenReturn(false);
        when(rateLimiter.getRetryAfterSeconds(anyString())).thenReturn(60L);
        var resp = controller.login(req("x@x.com","x"), httpResponse, httpRequest);
        assertEquals(429, resp.getStatusCode().value());
    }
}
