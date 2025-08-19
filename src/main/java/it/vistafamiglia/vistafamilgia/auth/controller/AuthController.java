package it.vistafamiglia.vistafamilgia.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.vistafamilgia.auth.dto.*;
import it.vistafamiglia.vistafamilgia.securite.JwtService;
import it.vistafamiglia.vistafamilgia.user.dto.UserDto;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import it.vistafamiglia.vistafamilgia.user.mapper.UserMapper;
import it.vistafamiglia.vistafamilgia.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController // veut dire requete de type HTTP
@RequestMapping("/api/auth")
@Validated
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints pour l'authentification et la gestion des utilisateurs" )
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final UserMapper userMapper;

    @PostMapping("/register")
    @Operation(summary = "Inscription d'un nouvel utilisateur", description = "Crée un nouveau compte utilisateur en generant un token JWT d'authentification")
    public ResponseEntity<JwtResponse> register(@RequestBody RegisterRequest req) {
        User user = userService.register(req.getEmail(), req.getPassword(), req.getRoles());
        String token = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
        return ResponseEntity.ok(new JwtResponse(token));
    }


    @PostMapping("/register/student")
    @Operation(summary = "Inscription d'un nouvel étudiant", description = "Crée un nouveau compte étudiant avec profil complet et retourne un token JWT")
    public ResponseEntity<JwtResponse> registerStudent(@RequestBody StudentRegisterRequest req) {
        // Validation des mots de passe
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
                req.getLanguageCertificate()
        );

        String token = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @PostMapping("/register/parent")
    @Operation(summary = "Inscription d'un nouveau parent/tuteur", description = "Crée un nouveau compte parent avec profil complet et retourne un token JWT")
    public ResponseEntity<JwtResponse> registerParent(@RequestBody ParentRegisterRequest req) {
        // Validation des mots de passe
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

        String token = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
        return ResponseEntity.ok(new JwtResponse(token));
    }

    /**
     * doit etre dans auth
     * @param req
     * @return
     */
    @PostMapping("/login")
    @Operation(summary = "Connexion utilisateur", description = "Authentifie un utilisateur avec email et mot de passe, retourne un token JWT")
    public ResponseEntity<JwtResponse> login(@RequestBody LoginRequest req) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
            User user = (User) auth.getPrincipal();
            String token = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
            return ResponseEntity.ok(new JwtResponse(token));
        } catch (Exception e) {
            throw new BadCredentialsException("Informations d'identification non valides");
        }

    }


    @GetMapping("/info-profile")
    @Operation(summary = "Profil utilisateur connecté", description = "Récupère les informations du profil de l'utilisateur actuellement authentifié")
    public ResponseEntity<UserDto> infosProfile(@AuthenticationPrincipal User user) {
        if (user == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(userMapper.toDto(user));
    }

}
