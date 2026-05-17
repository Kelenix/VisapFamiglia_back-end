package it.vistafamiglia.securite;

import it.vistafamiglia.auth.controller.AuthController;
import it.vistafamiglia.auth.service.PasswordResetService;
import it.vistafamiglia.dossier.controller.DossierController;
import it.vistafamiglia.dossier.mapper.DossierMapper;
import it.vistafamiglia.dossier.repository.DossierStatusHistoryRepository;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.configuration.MessageService;
import it.vistafamiglia.securite.policy.PolicyService;
import it.vistafamiglia.student.service.StudentOnboardingService;
import it.vistafamiglia.user.mapper.UserMapper;
import it.vistafamiglia.user.repository.UserRepository;
import it.vistafamiglia.user.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * Tests d'intégration Spring Security — vérifie les règles d'autorisation
 * sans base de données réelle.
 *
 * Correction clé : le filtre JWT mocké doit déléguer à chain.doFilter()
 * pour que Spring Security puisse évaluer les règles d'autorisation.
 */
@WebMvcTest(controllers = { DossierController.class, AuthController.class })
@Import({ ConfigurationSecurite.class, ConfigurationMotPasse.class })
class SecurityIntegrationTest {

    @Autowired MockMvc mvc;

    @MockBean JwtService                      jwtService;
    @MockBean JwtAuthentificationFilter       jwtFilter;
    @MockBean DossierService                  dossierService;
    @MockBean DossierMapper                   dossierMapper;
    @MockBean MessageService                  messageService;
    @MockBean PolicyService                   policyService;
    @MockBean DossierStatusHistoryRepository  historyRepository;
    @MockBean UserRepository                  userRepository;
    @MockBean UserService                     userService;
    @MockBean UserMapper                      userMapper;
    @MockBean StudentOnboardingService        onboardingService;
    @MockBean PasswordResetService            passwordResetService;
    @MockBean LoginRateLimiterService         rateLimiter;
    @MockBean org.springframework.security.authentication.AuthenticationManager authManager;
    @MockBean org.springframework.security.crypto.password.PasswordEncoder       passwordEncoder;

    /**
     * CORRECTION : Le filtre JWT mocké doit déléguer à chain.doFilter().
     * Sans cela, Mockito retourne void sans appeler la chaîne de filtres,
     * court-circuitant Spring Security et retournant 200 pour tout.
     */
    @BeforeEach
    void fixJwtFilterMock() throws Exception {
        doAnswer(inv -> {
            ((FilterChain) inv.getArgument(2))
                .doFilter(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(jwtFilter).doFilter(any(ServletRequest.class),
                                    any(ServletResponse.class),
                                    any(FilterChain.class));
    }

    // ─── Endpoint public : info-profile, pas de 403 Spring Security ─────────
    @Test
    @WithAnonymousUser
    void publicEndpoint_anonymous_notForbiddenBySpring() throws Exception {
        mvc.perform(get("/api/v1/auth/info-profile"))
           .andExpect(result -> assertNotEquals(403, result.getResponse().getStatus(),
               "Endpoint public ne doit pas retourner 403"));
    }

    // ─── Endpoint protégé : utilisateur anonyme bloqué (401 ou 403) ─────────
    @Test
    @WithAnonymousUser
    void protectedEndpoint_anonymous_isBlocked() throws Exception {
        mvc.perform(get("/api/v1/dossiers"))
           .andExpect(result -> {
               int s = result.getResponse().getStatus();
               assertTrue(s == 401 || s == 403,
                   "Anonyme sur endpoint protégé → attendu 401/403, reçu " + s);
           });
    }

    // ─── Endpoint protégé : étudiant authentifié autorisé ───────────────────
    @Test
    @WithMockUser(roles = "ETUDIANT")
    void protectedEndpoint_authenticatedStudent_isAllowed() throws Exception {
        mvc.perform(get("/api/v1/dossiers"))
           .andExpect(result -> {
               int s = result.getResponse().getStatus();
               assertTrue(s < 403,
                   "Étudiant authentifié ne doit pas être bloqué, reçu " + s);
           });
    }

    // ─── Admin sur endpoint protégé → autorisé ──────────────────────────────
    @Test
    @WithMockUser(roles = "ADMIN")
    void protectedEndpoint_admin_isAllowed() throws Exception {
        mvc.perform(get("/api/v1/dossiers"))
           .andExpect(result -> assertNotEquals(403, result.getResponse().getStatus(),
               "Admin ne doit pas recevoir 403"));
    }

    // ─── Aucune erreur 500 sur les endpoints connus ──────────────────────────
    @Test
    @WithAnonymousUser
    void noServerErrorOnPublicEndpoints() throws Exception {
        mvc.perform(get("/api/v1/auth/info-profile"))
           .andExpect(result -> assertNotEquals(500, result.getResponse().getStatus(),
               "Pas d'erreur 500 inattendue sur un endpoint public"));
    }
}
