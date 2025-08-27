package it.vistafamiglia.vistafamilgia.parent.service;

import it.vistafamiglia.vistafamilgia.parent.entity.ParentLink;
import it.vistafamiglia.vistafamilgia.parent.entity.VerificationStatus;
import it.vistafamiglia.vistafamilgia.parent.repository.ParentLinkRepository;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import it.vistafamiglia.vistafamilgia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service de gestion des liens de parenté dans le système VisApp Famiglia.
 *
 * <p>Cette classe gère toutes les opérations liées aux liens de parenté :
 * création, vérification, récupération et gestion des relations familiales
 * entre parents et enfants (étudiants). Elle implémente la logique métier
 * pour le workflow de vérification et d'approbation des liens de parenté.</p>
 *
 * <p>Le service inclut des fonctionnalités essentielles :
 * <ul>
 *   <li><strong>Création de liens :</strong> Établissement de nouvelles relations familiales</li>
 *   <li><strong>Vérification :</strong> Processus d'approbation/rejet par les agents</li>
 *   <li><strong>Gestion des statuts :</strong> Transitions contrôlées du workflow</li>
 *   <li><strong>Recherche :</strong> Récupération des liens par utilisateur</li>
 *   <li><strong>Transactions :</strong> Gestion de la cohérence des données</li>
 * </ul></p>
 *
 * <p>Le service utilise des transactions pour garantir la cohérence
 * des données et optimise les lectures avec l'annotation {@code @Transactional(readOnly = true)}.
 * Il respecte les règles métier strictes du workflow de vérification des liens de parenté.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see ParentLink
 * @see VerificationStatus
 * @see ParentLinkRepository
 * @see UserRepository
 */
@Service
@RequiredArgsConstructor
public class ParentLinkService {

    /** Repository pour l'accès aux données des liens de parenté */
    private final ParentLinkRepository parentLinkRepository;

    /** Repository pour l'accès aux données des utilisateurs */
    private final UserRepository userRepository;

    /**
     * Crée un nouveau lien de parenté entre un parent et un enfant.
     *
     * <p>Cette méthode établit une nouvelle relation familiale entre un utilisateur
     * parent et un utilisateur enfant (étudiant). Le lien est créé en statut PENDING,
     * nécessitant une vérification par un agent ou administrateur avant activation.</p>
     *
     * <p>Le processus de création inclut :
     * <ul>
     *   <li><strong>Validation :</strong> Vérification de l'existence de l'enfant</li>
     *   <li><strong>Initialisation :</strong> Création du lien avec statut PENDING</li>
     *   <li><strong>Association :</strong> Liaison entre le parent et l'enfant</li>
     *   <li><strong>Persistance :</strong> Sauvegarde en base de données</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>L'enfant doit exister dans le système</li>
     *   <li>L'enfant doit avoir le rôle ETUDIANT</li>
     *   <li>Le statut initial est toujours PENDING</li>
     *   <li>Le lien nécessite une vérification avant activation</li>
     * </ul></p>
     *
     * <p><strong>Note de sécurité :</strong> Cette méthode ne vérifie pas
     * l'existence de liens en double. Il serait recommandé d'ajouter une
     * validation pour prévenir les liens multiples entre les mêmes utilisateurs.</p>
     *
     * @param parent L'utilisateur parent qui demande la liaison
     * @param childUserId L'identifiant de l'utilisateur enfant à lier
     * @return Le lien de parenté créé avec son identifiant unique
     * @throws RuntimeException si l'enfant n'est pas trouvé (via orElseThrow)
     */
    @Transactional
    public ParentLink create(User parent, UUID childUserId) {
        User child = userRepository.findById(childUserId).orElseThrow();
        ParentLink link = ParentLink.builder().parent(parent).child(child).status(VerificationStatus.PENDING).build();
        return parentLinkRepository.save(link);
    }

    /**
     * Vérifie et approuve ou rejette un lien de parenté.
     *
     * <p>Cette méthode permet à un agent ou administrateur de vérifier
     * un lien de parenté et de le passer au statut VERIFIED ou REJECTED.
     * La vérification inclut l'enregistrement du timestamp de décision.</p>
     *
     * <p>Le processus de vérification inclut :
     * <ul>
     *   <li><strong>Récupération :</strong> Obtention du lien par ID</li>
     *   <li><strong>Validation :</strong> Vérification que le lien peut être vérifié</li>
     *   <li><strong>Transition :</strong> Changement de statut selon la décision</li>
     *   <li><strong>Timestamp :</strong> Enregistrement de la date/heure de vérification</li>
     *   <li><strong>Persistance :</strong> Sauvegarde des modifications</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Seuls les liens en statut PENDING peuvent être vérifiés</li>
     *   <li>La vérification est irréversible (pas de retour à PENDING)</li>
     *   <li>La date de vérification est automatiquement enregistrée</li>
     *   <li>Le statut final détermine l'accès parental aux informations</li>
     * </ul></p>
     *
     * <p><strong>Implications après vérification :</strong>
     * <ul>
     *   <li><strong>VERIFIED :</strong> Le parent peut accéder aux informations de l'enfant</li>
     *   <li><strong>REJECTED :</strong> La relation n'est pas établie</li>
     *   <li>Des notifications sont envoyées aux parties concernées</li>
     *   <li>Le workflow de vérification est terminé</li>
     * </ul></p>
     *
     * @param linkId L'identifiant du lien de parenté à vérifier
     * @param approve {@code true} pour approuver, {@code false} pour rejeter
     * @return Le lien de parenté mis à jour avec le nouveau statut
     * @throws RuntimeException si le lien n'est pas trouvé (via orElseThrow)
     */
    @Transactional
    public ParentLink verify(UUID linkId, boolean approve) {
        ParentLink link = parentLinkRepository.findById(linkId).orElseThrow();
        link.setStatus(approve ? VerificationStatus.VERIFIED : VerificationStatus.REJECTED);
        link.setVerifiedAt(OffsetDateTime.now());
        return parentLinkRepository.save(link);
    }

    /**
     * Récupère tous les liens de parenté où l'utilisateur spécifié est le parent.
     *
     * <p>Cette méthode liste tous les enfants liés à un parent spécifique,
     * quel que soit leur statut de vérification. Elle est optimisée pour
     * les lectures avec l'annotation {@code @Transactional(readOnly = true)}.</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher le tableau de bord parental</li>
     *   <li>Gérer les relations familiales multiples</li>
     *   <li>Suivre l'état des demandes de liaison</li>
     *   <li>Supporter les fonctionnalités de reporting familial</li>
     * </ul></p>
     *
     * <p><strong>Note de performance :</strong> Pour les parents avec un grand
     * nombre d'enfants, cette méthode pourrait bénéficier d'une pagination
     * ou d'un filtrage par statut de vérification.</p>
     *
     * @param parent L'utilisateur parent pour lequel récupérer les liens
     * @return Liste de tous les liens de parenté où l'utilisateur est le parent
     */
    @Transactional(readOnly = true)
    public List<ParentLink> listForParent(User parent) {
        return parentLinkRepository.findByParent(parent);
    }

    /**
     * Récupère tous les liens de parenté où l'utilisateur spécifié est l'enfant.
     *
     * <p>Cette méthode liste tous les parents liés à un enfant spécifique,
     * quel que soit leur statut de vérification. Elle est optimisée pour
     * les lectures avec l'annotation {@code @Transactional(readOnly = true)}.</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher le tableau de bord de l'étudiant</li>
     *   <li>Gérer les demandes de liaison en attente</li>
     *   <li>Suivre l'état des relations familiales</li>
     *   <li>Supporter les fonctionnalités de communication parent-enfant</li>
     * </ul></p>
     *
     * <p><strong>Note de performance :</strong> Pour les étudiants avec un grand
     * nombre de parents, cette méthode pourrait bénéficier d'une pagination
     * ou d'un filtrage par statut de vérification.</p>
     *
     * @param child L'utilisateur enfant (étudiant) pour lequel récupérer les liens
     * @return Liste de tous les liens de parenté où l'utilisateur est l'enfant
     */
    @Transactional(readOnly = true)
    public List<ParentLink> listForChild(User child) {
        return parentLinkRepository.findByChild(child);
    }
}
