package it.vistafamiglia.vistafamilgia.student.dto;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO (Data Transfer Object) pour le profil étudiant.
 *
 * <p>Cette classe record représente les données du profil étudiant transmises
 * entre les couches de l'application. Elle encapsule les informations essentielles
 * du profil sans exposer la logique métier ou les relations complexes de l'entité.</p>
 *
 * <p>Le record est immutable par défaut, garantissant la sécurité des données
 * lors de la transmission entre composants. Il inclut un champ calculé {@code minor}
 * qui indique si l'étudiant est mineur (< 18 ans).</p>
 *
 * <p>Cette classe est utilisée principalement pour les réponses API et la
 * sérialisation JSON, offrant une représentation claire et concise des données
 * du profil étudiant.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
public record StudentProfileDto(
        /** Identifiant unique du profil étudiant */
        UUID id,

        /** Date de naissance de l'étudiant */
        LocalDate birthDate,

        /** Pays de naissance de l'étudiant */
        String birthCountry,

        /** Pays où le visa sera soumis */
        String visaSubmissionCountry,

        /** Indique si l'étudiant est mineur (< 18 ans) */
        boolean minor
) {}
