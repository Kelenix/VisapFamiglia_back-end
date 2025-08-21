package it.vistafamiglia.vistafamilgia.student.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.vistafamilgia.student.dto.StudentProfileDto;
import it.vistafamiglia.vistafamilgia.student.mapper.StudentProfileMapper;
import it.vistafamiglia.vistafamilgia.student.service.StudentService;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST pour la gestion des profils étudiants.
 *
 * <p>Ce contrôleur expose les endpoints permettant aux étudiants de gérer leur profil,
 * vérifier leur statut mineur, obtenir des messages d'accueil personnalisés et
 * accéder à leur tableau de bord.</p>
 *
 * <p>Les endpoints sont sécurisés et nécessitent une authentification JWT valide.
 * L'utilisateur connecté doit avoir le rôle STUDENT.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */

@RestController
@RequestMapping("/api/students/")
@RequiredArgsConstructor
@Tag(name = "Student Profile", description = "Endpoints pour la gestion des profils étudiants")
public class StudentController {

    /** Service de gestion des profils étudiants */
    private final StudentService studentService;

    /** Mapper pour convertir entre entités et DTOs */
    private final StudentProfileMapper mapper;

    /**
     * Récupère le profil étudiant de l'utilisateur connecté.
     *
     * <p>Cet endpoint retourne les informations du profil étudiant associé à l'utilisateur
     * authentifié. Si aucun profil n'existe, une réponse 404 est retournée.</p>
     *
     * @param user L'utilisateur authentifié (injecté automatiquement par Spring Security)
     * @return ResponseEntity contenant le profil étudiant ou 404 si non trouvé
     */
    @GetMapping("/profile")
    @Operation(summary = "Profil étudiant", description = "Récupère le profil étudiant de l'utilisateur connecté")
    public ResponseEntity<StudentProfileDto> getProfile(@AuthenticationPrincipal User user) {
        var p = studentService.getByUser(user);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(mapper.toDto(p));
    }

}


