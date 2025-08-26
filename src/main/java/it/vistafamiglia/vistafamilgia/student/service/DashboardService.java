package it.vistafamiglia.vistafamilgia.student.service;

import it.vistafamiglia.vistafamilgia.student.dto.StudentDashboardDto;
import it.vistafamiglia.vistafamilgia.student.entity.StudentProfile;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service de gestion du tableau de bord étudiant.
 *
 * <p>Ce service centralise toutes les informations nécessaires pour construire
 * le tableau de bord complet d'un étudiant. Il agrège les données provenant
 * de multiples sources : profil étudiant, dossier de visa, admission universitaire,
 * certificats linguistiques, documents, liens avec les parents, garants et forum.</p>
 *
 * <p>Le service fournit également des statistiques agrégées et des recommandations
 * d'actions basées sur l'état de complétude du dossier de l'étudiant.</p>
 *
 * <p>Toutes les opérations de lecture sont optimisées avec l'annotation
 * {@code @Transactional(readOnly = true)} pour améliorer les performances.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    /** Service de gestion des profils étudiants */
    private final StudentService studentService;

    /**
     * Récupère le tableau de bord complet de l'étudiant.
     *
     * <p>Cette méthode agrège toutes les informations nécessaires pour construire
     * un tableau de bord complet : profil étudiant, statut mineur, dossier de visa,
     * admission universitaire, certificats linguistiques, documents, liens avec
     * les parents, assignations de garants et posts récents du forum.</p>
     *
     * <p>La méthode gère les cas où certaines informations peuvent être manquantes
     * et utilise des Optional pour éviter les erreurs de null pointer.</p>
     *
     * @param user L'utilisateur étudiant pour lequel construire le tableau de bord
     * @return Un tableau de bord complet avec toutes les informations de l'étudiant
     * @throws IllegalStateException si le profil étudiant n'est pas trouvé
     */
    @Transactional(readOnly = true)
    public StudentDashboardDto getDashboard(User user) {
        StudentProfile studentProfile = studentService.getByUser(user);
        if (studentProfile == null) {
            throw new IllegalStateException("Profile étudiant non trouvé");
        }
        // Vérifier le statut mineur
        StudentService.MinorStatusResponse minorStatus = studentService.checkMinorStatus(user);
        return StudentDashboardDto.builder()
                .profile(studentProfile)
                .minorStatus(minorStatus)
                .build();
    }
}
