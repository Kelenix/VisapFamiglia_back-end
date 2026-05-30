package it.vistafamiglia.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.auth.dto.*;
import it.vistafamiglia.securite.JwtService;
import it.vistafamiglia.student.service.StudentOnboardingService;
import it.vistafamiglia.user.dto.UserDto;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.mapper.UserMapper;
import it.vistafamiglia.user.service.UserService;
import it.vistafamiglia.user.repository.UserRepository;
import it.vistafamiglia.auth.dto.ForgotPasswordRequest;
import it.vistafamiglia.auth.dto.ResetPasswordRequest;
import it.vistafamiglia.auth.dto.ResendVerificationRequest;
import it.vistafamiglia.auth.service.PasswordResetService;
import it.vistafamiglia.auth.service.EmailVerificationService;
import it.vistafamiglia.securite.LoginRateLimiterService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

/**
 * Contrôleur d'authentification gérant l'inscription, la connexion et la gestion des comptes utilisateurs
 * Fournit des endpoints REST pour l'authentification et la création de comptes spécialisés
 */
@RestController
@RequestMapping("/api/v1/auth")
@Validated
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints pour l'authentification et la gestion des utilisateurs" )
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final StudentOnboardingService onboardingService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginRateLimiterService rateLimiter;
    private final PasswordResetService passwordResetService;
    private final EmailVerificationService emailVerificationService;

    /** Durée de vie du cookie alignée sur celle du JWT (24h). */
    private static final long COOKIE_MAX_AGE_SECONDS = 86400;

    /** Extrait l'IP réelle du client (supporte X-Forwarded-For pour les proxies). */
    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    /** Émet le cookie httpOnly authToken sur la réponse. */
    private void setAuthCookie(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from("authToken", token)
                .httpOnly(true)
                .secure(false)        // true en production (HTTPS)
                .sameSite("Lax")      // Lax compatible avec le proxy Angular en dev
                .maxAge(Duration.ofSeconds(COOKIE_MAX_AGE_SECONDS))
                .path("/")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    /** Expire immédiatement le cookie authToken (logout). */
    private void clearAuthCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("authToken", "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .maxAge(Duration.ZERO)
                .path("/")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    /**
     * INSCRIPTION GÉNÉRIQUE - Crée un compte utilisateur basique avec des rôles spécifiés
     *
     * Cette fonction permet de créer des comptes utilisateurs génériques avec des rôles personnalisés.
     * Elle est utile pour créer des comptes administrateurs ou des comptes système.
     *
     * @param req Contient l'email, mot de passe et les rôles à attribuer
     * @return Token JWT pour l'authentification immédiate
     */
    @PostMapping("/register")
    @Operation(summary = "Inscription d'un nouvel utilisateur", description = "Crée un nouveau compte utilisateur (STRUCTURE uniquement via cet endpoint public)")
    public ResponseEntity<JwtResponse> register(@RequestBody @Valid RegisterRequest req, HttpServletResponse response) {
        if (req.getRoles() != null && (
                req.getRoles().contains(RoleName.ROLE_ADMIN) ||
                req.getRoles().contains(RoleName.ROLE_AGENT))) {
            throw new IllegalArgumentException("La création de comptes ADMIN ou AGENT n'est pas autorisée via cet endpoint");
        }
        User user = userService.register(req.getEmail(), req.getPassword(), req.getFirstName(), req.getLastName(), req.getPhone(), req.getRoles());
        String token = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
        setAuthCookie(response, token);
        return ResponseEntity.ok(new JwtResponse(token));
    }


    /**
     * INSCRIPTION ÉTUDIANT - Crée un compte étudiant complet avec profil détaillé
     *
     * Cette fonction crée un compte étudiant avec toutes les informations nécessaires :
     * - Informations personnelles (nom, prénom, date de naissance, pays)
     * - Informations académiques (niveau d'études, langue préférée)
     * - Informations de visa (pays de dépôt, certificat de langue)
     *
     * @param req Contient toutes les informations de l'étudiant + validation des mots de passe
     * @return Token JWT pour l'authentification immédiate
     */
    @PostMapping("/register/student")
    @Operation(summary = "Inscription d'un nouvel étudiant", description = "Crée un nouveau compte étudiant avec profil complet et retourne un token JWT")
    public ResponseEntity<JwtResponse> registerStudent(@RequestBody @Valid StudentRegisterRequest req, HttpServletResponse response) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas");
        }

        User user = userService.registerStudent(
                req.getEmail(),
                req.getPassword(),
                req.getFirstName(),
                req.getLastName(),
                req.getBirthDate(),
                req.getBirthCountry(),
                req.getVisaDepositCountry(),
                req.getCurrentStudyLevel(),
                req.getPreferredLanguage(),
                req.getPhone(),
                req.getLanguageCertificate()
        );

        onboardingService.initializeOnboarding(user);

        // Déclenche la vérification email (mail envoyé si SMTP actif, auto-vérifié sinon).
        // L'envoi ne doit jamais faire échouer l'inscription.
        try { emailVerificationService.requestVerification(user); }
        catch (Exception e) { /* swallow — never block registration */ }

        String token = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
        setAuthCookie(response, token);
        return ResponseEntity.ok(new JwtResponse(token));
    }


    /**
     * INSCRIPTION PARENT/TUTEUR - Crée un compte parent avec lien vers l'étudiant
     *
     * Cette fonction crée un compte parent qui sera lié à un étudiant existant.
     * Elle inclut :
     * - Informations personnelles du parent (nom, prénom, téléphone)
     * - Relation avec l'étudiant et email de l'étudiant pour établir le lien
     * - Création automatique du lien parent-étudiant
     *
     * @param req Contient les informations du parent + validation des mots de passe
     * @return Token JWT pour l'authentification immédiate
     */
    @PostMapping("/register/parent")
    @Operation(summary = "Inscription d'un nouveau parent/tuteur", description = "Crée un nouveau compte parent avec profil complet et retourne un token JWT")
    public ResponseEntity<JwtResponse> registerParent(@RequestBody @Valid ParentRegisterRequest req, HttpServletResponse response) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas");
        }

        User user = userService.registerParent(
                req.getEmail(),
                req.getPassword(),
                req.getFirstName(),
                req.getLastName(),
                req.getPhone(),
                req.getRelationshipWithStudent(),
                req.getStudentEmail()
        );

        try { emailVerificationService.requestVerification(user); }
        catch (Exception e) { /* swallow — never block registration */ }

        String token = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
        setAuthCookie(response, token);
        return ResponseEntity.ok(new JwtResponse(token));
    }

    /**
     * INSCRIPTION GARANT/CONSEILLER - Crée un compte garant pour accompagner les étudiants
     *
     * Cette fonction crée un compte garant qui peut être assigné aux étudiants
     * pour les accompagner dans leur processus de visa. Le garant peut être :
     * - Un conseiller académique
     * - Un tuteur professionnel
     * - Un accompagnateur légal
     *
     * @param req Contient toutes les informations du garant + validation des mots de passe
     * @return Token JWT pour l'authentification immédiate
     */
    @PostMapping("/register/guarantor")
    @Operation(summary = "Inscription d'un nouveau garant/conseiller", description = "Crée un nouveau compte garant. Le compte doit être activé par l'administrateur avant de pouvoir se connecter.")
    public ResponseEntity<Map<String, Object>> registerGuarantor(@RequestBody @Valid GuarantorRegisterRequest req) {
        // Validation des mots de passe
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas");
        }

        User user = userService.registerGuarantor(req);

        try { emailVerificationService.requestVerification(user); }
        catch (Exception e) { /* swallow — never block registration */ }

        // Ne pas retourner de token JWT car le compte est inactif
        // Le garant devra attendre l'activation par l'administrateur
        Map<String, Object> response = Map.of(
            "message", "Votre compte garant a été créé avec succès. Il sera activé par un administrateur. Vous recevrez un email de confirmation une fois votre compte activé.",
            "email", user.getEmail(),
            "accountActivated", false
        );
        return ResponseEntity.ok(response);
    }

    /**
     * CONNEXION UTILISATEUR - Authentifie un utilisateur existant
     *
     * Cette fonction gère la connexion de tous les types d'utilisateurs (étudiants, parents, garants).
     * Elle :
     * - Vérifie les identifiants (email + mot de passe)
     * - Authentifie l'utilisateur via Spring Security
     * - Génère un token JWT pour les requêtes suivantes
     * - Gère les erreurs d'authentification
     * - REFUSE la connexion des agents (ils doivent utiliser /login/agent)
     *
     * @param req Contient l'email et le mot de passe de connexion
     * @return Token JWT pour l'authentification des requêtes suivantes
     * @throws BadCredentialsException si les identifiants sont incorrects ou si c'est un agent
     */
    /**
     * Vérifie si un email correspond à un compte agent.
     * Utilisé par le frontend pour afficher dynamiquement le champ "Code d'accès"
     * AVANT que l'utilisateur ne soumette le formulaire de connexion.
     *
     * @param email L'adresse email à vérifier
     * @return { "isAgent": true/false }
     */
    /**
     * Vérifie si un email est déjà enregistré dans le système.
     * Utilisé par le formulaire d'inscription pour valider l'unicité de l'email
     * AVANT la soumission, dès que l'utilisateur quitte le champ email.
     *
     * @param email L'adresse email à vérifier
     * @return { "exists": true/false }
     */
    @GetMapping("/check-email")
    @Operation(summary = "Vérifier la disponibilité d'un email", description = "Vérifie si l'email est déjà utilisé par un compte existant")
    public ResponseEntity<Map<String, Boolean>> checkEmail(@RequestParam String email) {
        boolean exists = userRepository.existsByEmail(email);
        return ResponseEntity.ok(Map.of("exists", exists));
    }

    @GetMapping("/check-role")
    @Operation(summary = "Vérifier le rôle d'un email", description = "Vérifie si l'email appartient à un agent pour afficher le champ code d'accès")
    public ResponseEntity<Map<String, Boolean>> checkRole(@RequestParam String email) {
        boolean isAgent = userRepository.findByEmail(email)
                .map(user -> user.getRoles().contains(RoleName.ROLE_AGENT))
                .orElse(false);
        return ResponseEntity.ok(Map.of("isAgent", isAgent));
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion utilisateur", description = "Authentifie un utilisateur avec email et mot de passe, retourne un token JWT")
    public ResponseEntity<JwtResponse> login(@RequestBody LoginRequest req,
                                             HttpServletResponse response,
                                             HttpServletRequest request) {
        String ip = getClientIp(request);
        if (!rateLimiter.tryConsume(ip)) {
            long retryAfter = rateLimiter.getRetryAfterSeconds(ip);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("Retry-After", String.valueOf(retryAfter))
                    .build();
        }
        try {
            User user = userRepository.findByEmail(req.getEmail()).orElse(null);

            // Refuser les agents (endpoint dédié)
            if (user != null && user.getRoles().contains(RoleName.ROLE_AGENT)) {
                throw new BadCredentialsException("Les agents doivent utiliser l'endpoint /login/agent avec leur code d'accès");
            }

            // Garant non encore activé par l'admin → message explicite
            if (user != null && user.getRoles().contains(RoleName.ROLE_GARANT)
                    && Boolean.FALSE.equals(user.getAccountActivated())) {
                throw new BadCredentialsException("ACCOUNT_PENDING_VALIDATION");
            }

            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
            user = (User) auth.getPrincipal();

            String token = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
            setAuthCookie(response, token);
            return ResponseEntity.ok(new JwtResponse(token));
        } catch (BadCredentialsException e) {
            throw e;
        } catch (Exception e) {
            throw new BadCredentialsException("Informations d'identification non valides");
        }
    }

    /**
     * CONNEXION AGENT - Authentifie un agent avec email, mot de passe et code secret
     *
     * Cette fonction gère la connexion spécifique des agents avec authentification renforcée.
     * Elle vérifie :
     * - L'email et le mot de passe (comme pour les autres utilisateurs)
     * - Le code secret unique généré lors de la création par l'admin
     * - Le rôle AGENT
     *
     * @param req Contient l'email, mot de passe et code secret de l'agent
     * @return Token JWT pour l'authentification des requêtes suivantes
     * @throws BadCredentialsException si les identifiants ou le code secret sont incorrects
     */
    @PostMapping("/login/agent")
    @Operation(summary = "Connexion agent", description = "Authentifie un agent avec email, mot de passe et code secret, retourne un token JWT")
    public ResponseEntity<JwtResponse> loginAgent(@RequestBody AgentLoginRequest req,
                                                   HttpServletResponse response,
                                                   HttpServletRequest request) {
        String ip = getClientIp(request);
        if (!rateLimiter.tryConsume(ip)) {
            long retryAfter = rateLimiter.getRetryAfterSeconds(ip);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("Retry-After", String.valueOf(retryAfter))
                    .build();
        }
        try {
            // Vérifier que l'utilisateur existe et a le rôle AGENT
            User user = userRepository.findByEmail(req.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Email ou mot de passe incorrect"));
            
            if (!user.getRoles().contains(RoleName.ROLE_AGENT)) {
                throw new BadCredentialsException("Ce compte n'est pas un compte agent");
            }
            
            // Vérifier le code secret (comparaison BCrypt sécurisée)
            if (user.getSecretCode() == null || !passwordEncoder.matches(req.getSecretCode(), user.getSecretCode())) {
                throw new BadCredentialsException("Code secret incorrect");
            }
            
            // Authentifier avec email et mot de passe
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
            
            String token = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
            setAuthCookie(response, token);
            return ResponseEntity.ok(new JwtResponse(token));
        } catch (Exception e) {
            throw new BadCredentialsException("Informations d'identification non valides");
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "Déconnexion", description = "Expire le cookie d'authentification côté serveur")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        clearAuthCookie(response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Demander un reset de mot de passe")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody @Valid ForgotPasswordRequest req) {
        passwordResetService.requestPasswordReset(req.email());
        // Toujours retourner 200 — ne pas révéler si l'email existe
        return ResponseEntity.ok(Map.of("message",
                "Si cet email est enregistré, vous recevrez un lien de réinitialisation sous peu."));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Réinitialiser le mot de passe via token")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody @Valid ResetPasswordRequest req) {
        passwordResetService.resetPassword(req.token(), req.newPassword());
        return ResponseEntity.ok(Map.of("message", "Mot de passe réinitialisé avec succès."));
    }

    @GetMapping("/verify-email")
    @Operation(summary = "Vérifier l'adresse email via token", description = "Consomme le token reçu par email et marque l'utilisateur comme vérifié")
    public ResponseEntity<Map<String, String>> verifyEmail(@RequestParam String token) {
        emailVerificationService.verifyEmail(token);
        return ResponseEntity.ok(Map.of("message", "Votre adresse email a été vérifiée avec succès."));
    }

    @PostMapping("/resend-verification")
    @Operation(summary = "Renvoyer le mail de vérification", description = "Génère un nouveau token et renvoie l'email. Retourne toujours 200 (anti-énumération).")
    public ResponseEntity<Map<String, String>> resendVerification(@RequestBody @Valid ResendVerificationRequest req) {
        emailVerificationService.resendVerification(req.email());
        return ResponseEntity.ok(Map.of("message",
                "Si cet email existe et n'est pas encore vérifié, un nouveau lien vous a été envoyé."));
    }

    /**
     * PROFIL UTILISATEUR CONNECTÉ - Récupère les informations de l'utilisateur actuel
     *
     * Cette fonction permet à un utilisateur connecté de récupérer ses propres informations.
     * Elle est protégée par l'authentification JWT et retourne :
     * - Les informations de base du compte
     * - Les rôles attribués
     * - Les métadonnées du profil
     *
     * @param user Utilisateur automatiquement injecté par Spring Security via le token JWT
     * @return Profil complet de l'utilisateur connecté ou 401 si non authentifié
     */
    @GetMapping("/info-profile")
    @Operation(summary = "Profil utilisateur connecté", description = "Récupère les informations du profil de l'utilisateur actuellement authentifié")
    public ResponseEntity<UserDto> infosProfile(@AuthenticationPrincipal User user) {
        if (user == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(userMapper.toDto(user));
    }

}
