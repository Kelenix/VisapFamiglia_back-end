package it.vistafamiglia.vistafamilgia.student.dto;

import it.vistafamiglia.vistafamilgia.student.entity.StudentProfile;
import it.vistafamiglia.vistafamilgia.student.service.StudentService;
import lombok.Data;

import java.util.List;

/**
 * DTO principal pour le tableau de bord étudiant.
 *
 * <p>Cette classe encapsule toutes les informations nécessaires pour
 * afficher le tableau de bord complet d'un étudiant, incluant son profil,
 * son statut mineur, son dossier de visa et toutes les informations associées.</p>
 *
 * @author VisApp Team
 * @version 1.0
 */
@Data
public class StudentDashboardDto {
    /** Profil étudiant complet */
    private StudentProfile profile;

    /** Statut mineur et recommandations associées */
    private StudentService.MinorStatusResponse minorStatus;

    /**
     * Builder pour créer des instances de StudentDashboard.
     *
     * @return Une nouvelle instance du builder
     */
    public static StudentDashboardBuilder builder() {
        return new StudentDashboardBuilder();
    }

    /**
     * Builder pattern pour StudentDashboard.
     *
     * <p>Permet la construction fluide d'instances StudentDashboard
     * avec une API claire et lisible.</p>
     *
     * @author VisApp Team
     */
    public static class StudentDashboardBuilder {
        private final StudentDashboardDto dashboard = new StudentDashboardDto();

        public StudentDashboardBuilder profile(StudentProfile profile) {
            dashboard.profile = profile;
            return this;
        }

        public StudentDashboardBuilder minorStatus(StudentService.MinorStatusResponse minorStatus) {
            dashboard.minorStatus = minorStatus;
            return this;
        }

        public StudentDashboardDto build() {
            return dashboard;
        }
    }
}
