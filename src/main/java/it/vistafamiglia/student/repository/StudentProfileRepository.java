package it.vistafamiglia.student.repository;

import it.vistafamiglia.student.entity.StudentProfile;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour l'accès aux données des profils étudiants.
 *
 * <p>Cette interface étend {@link JpaRepository} pour fournir des opérations CRUD
 * standard sur l'entité {@link StudentProfile}. Elle inclut également des méthodes
 * de recherche personnalisées spécifiques aux besoins métier.</p>
 *
 * <p>Le repository utilise Spring Data JPA pour automatiser la génération des
 * requêtes SQL basées sur les noms de méthodes et les conventions de nommage.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see StudentProfile
 * @see User
 */
public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> {

    /**
     * Recherche un profil étudiant par utilisateur.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT sp FROM StudentProfile sp WHERE sp.user = ?1}</p>
     *
     * <p>La relation {@code @OneToOne} entre {@link StudentProfile} et {@link User}
     * garantit qu'il ne peut y avoir qu'un seul profil par utilisateur.</p>
     *
     * @param user L'utilisateur pour lequel rechercher le profil étudiant
     * @return Un {@link Optional} contenant le profil étudiant s'il existe,
     *         ou un {@link Optional} vide sinon
     */
    Optional<StudentProfile> findByUser(User user);

    /**
     * Recherche un profil étudiant par ID d'utilisateur.
     *
     * @param userId L'ID de l'utilisateur
     * @return Un {@link Optional} contenant le profil étudiant s'il existe,
     *         ou un {@link Optional} vide sinon
     */
    Optional<StudentProfile> findByUserId(UUID userId);

}
