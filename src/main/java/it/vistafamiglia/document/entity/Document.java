package it.vistafamiglia.document.entity;

import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;


/**
 * Entité représentant un document dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule toutes les informations nécessaires pour gérer
 * les documents uploadés par les utilisateurs dans le cadre de leurs dossiers
 * de visa. Elle inclut les métadonnées du fichier, les informations de stockage,
 * et le statut de vérification.</p>
 *
 * <p>Le document peut être associé à un dossier de visa spécifique et à un
 * utilisateur qui l'a uploadé. Il supporte différents types de documents
 * (certificats linguistiques, admissions universitaires, etc.) et maintient
 * un historique de vérification.</p>
 *
 * <p>La classe utilise Lombok pour réduire le code boilerplate et inclut
 * des validations et des valeurs par défaut appropriées pour les champs
 * critiques comme le statut de vérification et la date d'upload.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see VisaDossier
 * @see User
 * @see DocumentType
 * @see DocVerificationStatus
 */
@Entity
@Table(name = "documents")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {

    /**
     * Identifiant unique du document.
     *
     * <p>Généré automatiquement en utilisant la stratégie UUID pour garantir
     * l'unicité globale et éviter les conflits lors de la réplication de données.</p>
     *
     * <p>La colonne est définie comme BINARY(16) pour optimiser le stockage
     * et les performances des requêtes sur les bases de données MySQL.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    // Pas de persistance: association via la table document_assignments
    @Transient
    private VisaDossier dossier;

    @ManyToOne(optional = true)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    /**
     * Type de document selon la classification métier.
     *
     * <p>Ce champ énuméré définit la catégorie du document (certificat linguistique,
     * admission universitaire, document de support de visa, etc.). Cette information
     * est utilisée pour le routage, la validation et l'affichage des documents.</p>
     *
     * <p>L'énumération est stockée comme STRING en base de données pour faciliter
     * la lisibilité et la maintenance.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type")
    private DocumentType type;

    /**
     * Type MIME du fichier uploadé.
     *
     * <p>Ce champ stocke le type de contenu du fichier (ex: "application/pdf",
     * "image/jpeg", "image/png"). Cette information est utilisée pour la
     * validation des types de fichiers acceptés et pour le bon affichage
     * lors du téléchargement.</p>
     */
    @Column(name = "content_type", nullable = false)
    private String contentType;

    /**
     * Taille du fichier en octets.
     *
     * <p>Ce champ stocke la taille exacte du fichier uploadé. Cette information
     * est utilisée pour la validation des limites de taille, la facturation
     * potentielle et le monitoring de l'utilisation du stockage.</p>
     */
    @Column(name = "file_size", nullable = false)
    private long sizeBytes;

    /**
     * Hash SHA-256 du contenu du fichier.
     *
     * <p>Ce champ stocke l'empreinte cryptographique du contenu du fichier.
     * Cette information est utilisée pour :
     * <ul>
     *   <li>Détecter les doublons de fichiers</li>
     *   <li>Vérifier l'intégrité des fichiers</li>
     *   <li>Optimiser le stockage en évitant les duplications</li>
     *   <li>Fournir des preuves d'authenticité</li>
     * </ul></p>
     */
    @Column(name = "file_hash", nullable = false)
    private String sha256;

    // Pas dans le schéma, utilisé uniquement pour la clé de stockage du système de fichiers
    @Transient
    private String storageKey;

    /**
     * Nom du fichier stocké.
     *
     * <p>Ce champ stocke le nom du fichier tel qu'il est stocké sur le serveur.
     * Il est généralement généré par le système de stockage pour éviter les conflits
     * de noms et assurer l'unicité.</p>
     */
    @Column(name = "filename", nullable = false)
    private String filename;

    /**
     * Nom original du fichier uploadé.
     *
     * <p>Ce champ stocke le nom original du fichier tel qu'il a été téléchargé
     * par l'utilisateur. Il peut être utilisé pour le bon affichage du nom
     * du fichier dans l'interface utilisateur.</p>
     */
    @Column(name = "original_filename", nullable = false)
    private String originalFilename;

    /**
     * Date et heure de l'upload du document.
     *
     * <p>Ce champ est automatiquement initialisé à la date/heure actuelle
     * lors de la création du document. Il fournit un timestamp précis
     * pour l'audit et le suivi des activités utilisateur.</p>
     */
    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Statut actuel de vérification du document.
     *
     * <p>Ce champ énuméré indique l'état de vérification du document
     * par les administrateurs ou agents VisApp. Les valeurs possibles
     * incluent UPLOADED, IN_REVIEW, VERIFIED, et REJECTED.</p>
     *
     * <p>Le statut par défaut est UPLOADED, indiquant qu'un nouveau
     * document nécessite une vérification.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private DocVerificationStatus verificationStatus = DocVerificationStatus.UPLOADED;

    /**
     * Date et heure de la vérification du document.
     *
     * <p>Ce champ est mis à jour automatiquement lors de la vérification
     * ou du rejet d'un document. Il fournit un timestamp précis pour
     * l'audit des actions de vérification et le suivi des délais de traitement.</p>
     *
     * <p>La valeur est {@code null} tant que le document n'a pas été vérifié.</p>
     */
    @Column(name = "verified_at")
    private Instant verifiedAt;

    /**
     * Date et heure de la dernière mise à jour du document.
     *
     * <p>Ce champ est automatiquement mis à jour à chaque modification
     * du document (upload, vérification, mise à jour des métadonnées).</p>
     */
    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();
}
