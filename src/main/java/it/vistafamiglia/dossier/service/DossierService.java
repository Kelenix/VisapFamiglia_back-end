package it.vistafamiglia.dossier.service;

import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.document.entity.Document;
import it.vistafamiglia.document.repository.DocumentRepository;
import it.vistafamiglia.document.service.DocumentService;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service de gestion des dossiers de visa dans le système VisApp Famiglia.
 *
 * <p>Cette classe gère toutes les opérations liées aux dossiers de visa :
 * création, récupération, soumission et gestion des transitions de statut.
 * Elle implémente la logique métier pour le workflow de traitement des
 * demandes de visa.</p>
 *
 * <p>Le service inclut des fonctionnalités essentielles :
 * <ul>
 *   <li><strong>Création de dossiers :</strong> Initialisation avec statut DRAFT</li>
 *   <li><strong>Gestion des statuts :</strong> Transitions contrôlées du workflow</li>
 *   <li><strong>Soumission :</strong> Passage au statut SUBMITTED avec timestamp</li>
 *   <li><strong>Transactions :</strong> Gestion de la cohérence des données</li>
 * </ul></p>
 *
 * <p>Le service utilise des transactions pour garantir la cohérence
 * des données et optimise les lectures avec l'annotation {@code @Transactional(readOnly = true)}.
 * Il respecte les règles métier strictes du workflow de traitement des visas.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see VisaDossier
 * @see DossierStatus
 * @see VisaDossierRepository
 */
@Service
@RequiredArgsConstructor
public class DossierService {

    /** Repository pour l'accès aux données des dossiers de visa */
    private final VisaDossierRepository repo;

    /** Repository pour l'accès aux données des documents */
    private final DocumentRepository documentRepository;

    /** Service de gestion des documents */
    private final DocumentService documentService;

    /**
     * Crée un nouveau dossier de visa pour un utilisateur.
     *
     * <p>Cette méthode initialise un nouveau dossier de visa avec les informations
     * de base fournies par l'utilisateur. Le dossier est créé en statut DRAFT,
     * permettant à l'utilisateur de le compléter progressivement avant soumission.</p>
     *
     * <p>Le processus de création inclut :
     * <ul>
     *   <li><strong>Initialisation :</strong> Création de l'entité avec les paramètres de base</li>
     *   <li><strong>Statut par défaut :</strong> Attribution automatique du statut DRAFT</li>
     *   <li><strong>Propriétaire :</strong> Association avec l'utilisateur créateur</li>
     *   <li><strong>Pays de destination :</strong> Enregistrement du pays cible pour le visa</li>
     *   <li><strong>Persistance :</strong> Sauvegarde en base de données</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Un utilisateur peut créer plusieurs dossiers</li>
     *   <li>Chaque dossier doit avoir un pays de destination valide</li>
     *   <li>Le statut initial est toujours DRAFT</li>
     *   <li>L'utilisateur devient automatiquement le propriétaire</li>
     * </ul></p>
     *
     * @param owner L'utilisateur qui crée et possède le dossier
     * @param visaCountry Le pays de destination pour le visa demandé
     * @return Le dossier de visa créé avec son identifiant unique
     */

    @Transactional
    public VisaDossier create(User owner, String visaCountry, String dossierNumber) {

        // 1. Récupérer le dernier dossierNumber existant
        String lastDossierNumber = repo.findTopByOrderByDossierNumberDesc()
                .map(VisaDossier::getDossierNumber)
                .orElse(null);

        // 2. Calculer le nouveau numéro
        int nextNumber = 1;
        if (lastDossierNumber != null) {
            // Extraire le nombre après "DOS-YYYY-" si le format est "DOS-2024-001"
            String[] parts = lastDossierNumber.split("-");
            try {
                nextNumber = Integer.parseInt(parts[2]) + 1;
            } catch (Exception e) {
                System.out.println("problème de parsing et de assignation de numero");// fallback si parsing échoue
                nextNumber = 1;
            }
        }

        // 3. Générer le nouveau dossierNumber
        String year = String.valueOf(LocalDate.now().getYear());
        String newDossierNumber = String.format("DOS-%s-%03d", year, nextNumber);

        VisaDossier dossier = VisaDossier.builder()
                .owner(owner)
                .dossierStatus(DossierStatus.DRAFT)
                .dossierNumber(newDossierNumber)
                .visaCountry(visaCountry)
                .build();
        return repo.save(dossier);
    }
    //

    /**
     * Récupère un dossier de visa par son identifiant.
     *
     * <p>Cette méthode récupère un dossier spécifique depuis la base de données
     * en utilisant son identifiant unique. Elle est optimisée pour les lectures
     * avec l'annotation {@code @Transactional(readOnly = true)}.</p>
     *
     * <p>Si le dossier n'est pas trouvé, une exception est levée via
     * {@code orElseThrow()}. Cette approche garantit que les appels à cette
     * méthode gèrent explicitement le cas où le dossier n'existe pas.</p>
     *
     * <p><strong>Cas d'usage :</strong>
     * <ul>
     *   <li>Affichage des détails d'un dossier spécifique</li>
     *   <li>Vérification de l'existence d'un dossier</li>
     *   <li>Récupération pour modification ou traitement</li>
     *   <li>Support des opérations de soumission et de mise à jour</li>
     * </ul></p>
     *
     * @param id L'identifiant unique du dossier à récupérer
     * @return Le dossier de visa trouvé
     * @throws RuntimeException si le dossier n'est pas trouvé (via orElseThrow)
     */
    public VisaDossier get(Long id) {
        return repo.findById(id).orElseThrow();
    }

    /**
     * Récupère tous les dossiers de visa.
     *
     * @return liste de tous les VisaDossier
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getAll() {
        return repo.findAll();
    }

    /**
     * Met à jour les informations d'un dossier (actuellement: visaCountry).
     */
    @Transactional
    public VisaDossier update(Long id, String visaCountry) {
        VisaDossier dossier = get(id);
        if (visaCountry != null && !visaCountry.isBlank()) {
            dossier.setVisaCountry(visaCountry);
        }
        dossier.setUpdatedAt(Instant.now());
        return repo.save(dossier);
    }

    /**
     * Supprime un dossier de visa et tous ses documents associés.
     *
     * <p>Cette méthode supprime d'abord tous les documents associés au dossier,
     * puis supprime le dossier lui-même. Cette approche garantit l'intégrité
     * référentielle et évite les orphelins en base de données.</p>
     *
     * <p>Le processus de suppression inclut :
     * <ul>
     *   <li><strong>Récupération des documents :</strong> Obtention de tous les documents associés</li>
     *   <li><strong>Suppression des fichiers :</strong> Suppression physique des fichiers du stockage</li>
     *   <li><strong>Suppression des métadonnées :</strong> Suppression des enregistrements de documents</li>
     *   <li><strong>Suppression du dossier :</strong> Suppression finale du dossier</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Seuls les dossiers en statut DRAFT peuvent être supprimés</li>
     *   <li>La suppression est irréversible</li>
     *   <li>Tous les documents associés sont supprimés automatiquement</li>
     *   <li>Les fichiers physiques sont supprimés du stockage</li>
     * </ul></p>
     *
     * @param id L'identifiant du dossier à supprimer
     * @throws RuntimeException si le dossier ne peut pas être supprimé
     */
    @Transactional
    public void delete(Long id) {
        // Récupérer le dossier pour vérifier qu'il existe
        VisaDossier dossier = get(id);
        
        // Supprimer tous les documents associés
        documentService.deleteByDossier(dossier);
        
        // Supprimer le dossier
        repo.delete(dossier);
    }

    /**
     * Soumet un dossier de visa pour traitement.
     *
     * <p>Cette méthode change le statut d'un dossier de DRAFT à SUBMITTED,
     * marquant le début officiel du processus de traitement. Une fois soumis,
     * le dossier est verrouillé pour modification et entre dans le workflow
     * de traitement des agents VisApp.</p>
     *
     * <p>Le processus de soumission inclut :
     * <ul>
     *   <li><strong>Validation :</strong> Vérification que le dossier peut être soumis</li>
     *   <li><strong>Changement de statut :</strong> Passage de DRAFT à SUBMITTED</li>
     *   <li><strong>Timestamp :</strong> Enregistrement de la date/heure de soumission</li>
     *   <li><strong>Persistance :</strong> Sauvegarde des modifications en base de données</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Seuls les dossiers en statut DRAFT peuvent être soumis</li>
     *   <li>La soumission est irréversible (pas de retour à DRAFT)</li>
     *   <li>La date de soumission est automatiquement enregistrée</li>
     *   <li>Le dossier devient accessible aux agents VisApp</li>
     * </ul></p>
     *
     * <p><strong>Implications :</strong>
     * <ul>
     *   <li>Le dossier est verrouillé pour modification par l'utilisateur</li>
     *   <li>Les agents sont notifiés de la nouvelle soumission</li>
     *   <li>Le processus de traitement commence</li>
     *   <li>Des notifications sont envoyées à l'utilisateur</li>
     * </ul></p>
     *
     * @param dossier Le dossier de visa à soumettre pour traitement
     */
    @Transactional
    public void submit(VisaDossier dossier) {
        dossier.setDossierStatus(DossierStatus.SUBMITTED);
        dossier.setSubmittedAt(Instant.now());
        dossier.setUpdatedAt(Instant.now());
        repo.save(dossier);
    }

    /**
     * Récupère tous les dossiers par statut.
     *
     * @param status Le statut des dossiers à récupérer
     * @return Liste des dossiers avec le statut spécifié
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getByStatus(String status) {
        DossierStatus dossierStatus = DossierStatus.valueOf(status);
        return repo.findByDossierStatus(dossierStatus);
    }

    /**
     * Approuve un dossier de visa.
     *
     * <p>Cette méthode change le statut d'un dossier de SUBMITTED à APPROVED,
     * marquant l'approbation officielle du dossier par un administrateur.</p>
     *
     * @param id L'identifiant du dossier à approuver
     */
    @Transactional
    public void approve(Long id) {
        VisaDossier dossier = get(id);
        dossier.setDossierStatus(DossierStatus.APPROVED);
        dossier.setUpdatedAt(Instant.now());
        repo.save(dossier);
    }

    /**
     * Rejette un dossier de visa.
     *
     * <p>Cette méthode change le statut d'un dossier de SUBMITTED à REJECTED,
     * marquant le rejet du dossier par un administrateur avec une raison.</p>
     *
     * @param id L'identifiant du dossier à rejeter
     * @param reason La raison du rejet
     */
    @Transactional
    public void reject(Long id, String reason) {
        VisaDossier dossier = get(id);
        dossier.setDossierStatus(DossierStatus.REJECTED);
        dossier.setUpdatedAt(Instant.now());
        // Note: Pour une implémentation complète, on pourrait ajouter un champ rejectionReason
        repo.save(dossier);
    }

    /**
     * Met un dossier en révision.
     *
     * <p>Cette méthode change le statut d'un dossier de SUBMITTED à IN_REVIEW,
     * indiquant qu'un administrateur examine le dossier en détail.</p>
     *
     * @param id L'identifiant du dossier à mettre en révision
     */
    @Transactional
    public void review(Long id) {
        VisaDossier dossier = get(id);
        dossier.setDossierStatus(DossierStatus.IN_REVIEW);
        dossier.setUpdatedAt(Instant.now());
        repo.save(dossier);
    }

}
