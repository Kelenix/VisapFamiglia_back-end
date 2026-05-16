package it.vistafamiglia.document.service;

import it.vistafamiglia.document.entity.DocVerificationStatus;
import it.vistafamiglia.document.entity.Document;
import it.vistafamiglia.document.entity.DocumentAssignment;
import it.vistafamiglia.document.entity.DocumentType;
import it.vistafamiglia.document.repository.DocumentAssignmentRepository;
import it.vistafamiglia.document.repository.DocumentRepository;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


/**
 * Service de gestion des documents dans le système VisApp Famiglia.
 *
 * <p>Cette classe gère toutes les opérations liées aux documents : stockage,
 * vérification, récupération et gestion des métadonnées. Elle implémente
 * des validations de sécurité, des contrôles de format et une gestion
 * optimisée du stockage des fichiers.</p>
 *
 * <p>Le service inclut des fonctionnalités de sécurité avancées :
 * <ul>
 *   <li>Validation des types de fichiers acceptés (PDF, JPEG, PNG)</li>
 *   <li>Contrôle de la taille des fichiers (limite de 1 MB)</li>
 *   <li>Génération de hashes SHA-256 pour l'intégrité</li>
 *   <li>Organisation hiérarchique du stockage par dossier</li>
 *   <li>Gestion des transactions pour la cohérence des données</li>
 * </ul></p>
 *
 * <p>Le service utilise des transactions pour garantir la cohérence
 * des données et optimise les lectures avec l'annotation {@code @Transactional(readOnly = true)}.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see Document
 * @see DocumentRepository
 * @see VisaDossier
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    /** Repository pour l'accès aux données des documents */
    private final DocumentRepository documentRepository;
    
    /** Repository pour l'accès aux assignations de documents */
    private final DocumentAssignmentRepository documentAssignmentRepository;

    /** Répertoire racine d'upload, configurable via app.upload.path */
    @org.springframework.beans.factory.annotation.Value("${app.upload.path:uploads}")
    private String uploadBasePath;

    /**
     * Résout le chemin d'un fichier stocké de manière sécurisée.
     * Lève une SecurityException si le chemin sort du répertoire d'upload (path traversal).
     */
    private Path safeResolve(String storageKey) {
        Path uploadDir = Path.of(uploadBasePath).toAbsolutePath().normalize();
        Path resolved = uploadDir.resolve(storageKey).normalize();
        if (!resolved.startsWith(uploadDir)) {
            throw new SecurityException("Accès refusé : chemin de fichier invalide");
        }
        return resolved;
    }

    /**
     * Lit les octets d'un document depuis le disque de manière sécurisée.
     */
    public byte[] readFileBytes(Document doc) throws IOException {
        return Files.readAllBytes(safeResolve(doc.getFilename()));
    }

    /** Taille maximale des fichiers acceptés (10 MB — aligné sur multipart.max-file-size) */
    private static final long MAX_SIZE = 10_000_000; // 10 MB

    /**
     * Stocke un nouveau document dans le système.
     *
     * <p>Cette méthode gère le processus complet de stockage d'un document :
     * validation, traitement du fichier, génération des métadonnées et
     * persistance en base de données.</p>
     *
     * <p>Le processus inclut les étapes suivantes :
     * <ul>
     *   <li><strong>Validation :</strong> Taille du fichier et type de contenu</li>
     *   <li><strong>Sécurité :</strong> Génération du hash SHA-256 pour l'intégrité</li>
     *   <li><strong>Stockage :</strong> Sauvegarde physique du fichier avec organisation hiérarchique</li>
     *   <li><strong>Métadonnées :</strong> Création de l'entité Document avec toutes les informations</li>
     *   <li><strong>Persistance :</strong> Sauvegarde en base de données</li>
     * </ul></p>
     *
     * <p><strong>Types de fichiers acceptés :</strong>
     * <ul>
     *   <li>application/pdf - Documents PDF</li>
     *   <li>image/jpeg - Images JPEG</li>
     *   <li>image/png - Images PNG</li>
     * </ul></p>
     *
     * <p><strong>Organisation du stockage :</strong>
     * Les fichiers sont organisés dans une structure hiérarchique :
     * {@code uploads/dossierId/uuid-du-document} pour éviter les conflits
     * de noms et faciliter la gestion par dossier.</p>
     *
     * @param dossier Le dossier de visa associé au document (peut être null)
     * @param type Le type de document selon la classification métier
     * @param file Le fichier MultipartFile à stocker
     * @param uploader L'utilisateur qui upload le document (peut être null)
     * @return L'entité Document créée avec toutes les métadonnées
     * @throws IllegalArgumentException si le fichier dépasse la taille limite ou a un type non supporté
     * @throws IOException en cas d'erreur lors de l'écriture du fichier
     */
    @Transactional
    public Document store(VisaDossier dossier, DocumentType type, MultipartFile file, User uploader) throws IOException {
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("Le fichier depasse 10 MB");
        }

        // Lire les octets en premier pour pouvoir inspecter le contenu réel
        byte[] bytes = file.getBytes();

        // Détection du type réel par magic bytes — indépendant du Content-Type client
        String contentType = detectMimeType(bytes);
        if (contentType == null) {
            throw new IllegalArgumentException("Type de fichier non supporté. Seuls PDF, JPEG et PNG sont acceptés.");
        }

        String sha256 = hash(bytes);
        String storageKey = dossier.getId() + "/" + UUID.randomUUID();
        Path target = safeResolve(storageKey);
        Files.createDirectories(target.getParent());
        Files.write(target, bytes);

        // Sanitiser le nom original : supprimer séparateurs de chemin et caractères dangereux
        String rawName = file.getOriginalFilename();
        String originalFilename = (rawName != null && !rawName.isBlank())
                ? rawName.replaceAll("[/\\\\:*?\"<>|\\r\\n]", "_").trim()
                : "upload.bin";

        Document document = Document.builder()
                .uploadedBy(uploader != null ? uploader : (dossier != null ? dossier.getOwner() : null))
                .type(type)
                .contentType(contentType)
                .sizeBytes(file.getSize())
                .sha256(sha256)
                .filename(storageKey)
                .originalFilename(originalFilename)
                .build();
        
        // Sauvegarde le document
        Document savedDocument = documentRepository.save(document);
        
        // Crée l'assignation au dossier si un dossier est fourni
        if (dossier != null) {
            DocumentAssignment assignment = DocumentAssignment.create(savedDocument, dossier, "REQUIRED");
            documentAssignmentRepository.save(assignment);
            log.debug("Assignation créée pour le document {} au dossier {}", savedDocument.getId(), dossier.getId());
        }
        
        return savedDocument;
    }

    /**
     * Génère un hash SHA-256 du contenu d'un fichier.
     *
     * <p>Cette méthode privée calcule l'empreinte cryptographique SHA-256
     * du contenu d'un fichier. Le hash est utilisé pour :
     * <ul>
     *   <li>Détecter les doublons de fichiers</li>
     *   <li>Vérifier l'intégrité des fichiers</li>
     *   <li>Fournir des preuves d'authenticité</li>
     *   <li>Optimiser le stockage en évitant les duplications</li>
     * </ul></p>
     *
     * <p>Le hash est retourné sous forme de chaîne hexadécimale de 64 caractères,
     * format standard pour SHA-256.</p>
     *
     * @param bytes Le contenu du fichier en bytes
     * @return Le hash SHA-256 du fichier sous forme de chaîne hexadécimale
     * @throws IllegalStateException si l'algorithme SHA-256 n'est pas disponible
     */
    /**
     * Détecte le type MIME réel d'un fichier par lecture des magic bytes.
     * Retourne null si le contenu ne correspond à aucun type autorisé.
     * Cette vérification est indépendante du Content-Type déclaré par le client.
     */
    private String detectMimeType(byte[] bytes) {
        if (bytes == null || bytes.length < 4) {
            return null;
        }
        // PDF : %PDF (25 50 44 46)
        if (bytes[0] == 0x25 && bytes[1] == 0x50 && bytes[2] == 0x44 && bytes[3] == 0x46) {
            return "application/pdf";
        }
        // JPEG : FF D8 FF
        if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        // PNG : 89 50 4E 47 0D 0A 1A 0A
        if (bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47
                && bytes[4] == 0x0D && bytes[5] == 0x0A
                && (bytes[6] & 0xFF) == 0x1A && bytes[7] == 0x0A) {
            return "image/png";
        }
        return null;
    }

    private String hash(byte[] bytes) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(bytes);
            StringBuilder stringBuilder = new StringBuilder();
            for (byte builder : digest) {
                stringBuilder.append(String.format("%02x", builder));
            }
            return stringBuilder.toString();
        }catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Vérifie ou rejette un document.
     *
     * <p>Cette méthode permet aux administrateurs et agents VisApp de changer
     * le statut de vérification d'un document. Seuls les statuts VERIFIED
     * et REJECTED sont autorisés car ils représentent des états finaux du workflow.</p>
     *
     * <p>Le processus de vérification inclut :
     * <ul>
     *   <li><strong>Validation :</strong> Vérification que le statut cible est autorisé</li>
     *   <li><strong>Mise à jour :</strong> Modification du statut et de la date de vérification</li>
     *   <li><strong>Persistance :</strong> Sauvegarde des modifications en base de données</li>
     * </ul></p>
     *
     * <p><strong>Statuts autorisés :</strong>
     * <ul>
     *   <li>VERIFIED - Document approuvé et validé</li>
     *   <li>REJECTED - Document rejeté et nécessitant des corrections</li>
     * </ul></p>
     *
     * <p><strong>Note métier :</strong> Les statuts UPLOADED et IN_REVIEW
     * ne peuvent pas être assignés via cette méthode car ils représentent
     * des états transitoires du workflow de vérification.</p>
     *
     * @param document Le document à vérifier
     * @param status Le nouveau statut de vérification (VERIFIED ou REJECTED)
     * @return Le document mis à jour avec le nouveau statut
     * @throws IllegalArgumentException si le statut cible n'est pas autorisé
     */
    @Transactional
    public Document verify(Document document, DocVerificationStatus status) {
        if (status != DocVerificationStatus.VERIFIED && status != DocVerificationStatus.REJECTED) {
            throw new IllegalArgumentException("Statut cible non valide");
        }
        document.setVerificationStatus(status);
        document.setVerifiedAt(Instant.now());
        return documentRepository.save(document);
    }

    /**
     * Récupère un document par son identifiant.
     *
     * <p>Cette méthode récupère un document spécifique depuis la base de données
     * en utilisant son identifiant unique. Elle est optimisée pour les lectures
     * avec l'annotation {@code @Transactional(readOnly = true)}.</p>
     *
     * <p>Si le document n'est pas trouvé, une exception est levée via
     * {@code orElseThrow()}. Cette approche garantit que les appels à cette
     * méthode gèrent explicitement le cas où le document n'existe pas.</p>
     *
     * @param id L'identifiant unique du document à récupérer
     * @return Le document trouvé
     * @throws RuntimeException si le document n'est pas trouvé (via orElseThrow)
     */
    @Transactional(readOnly = true)
    public Document getById(Long id) {
        return documentRepository.findById(id).orElseThrow();
    }

    /**
     * Récupère tous les documents.
     *
     * @return liste de documents
     */
    @Transactional(readOnly = true)
    public List<Document> getAll() {
        return documentRepository.findAll();
    }

    /**
     * Récupère tous les documents uploadés par un utilisateur spécifique.
     */
    @Transactional(readOnly = true)
    public List<Document> findByUploadedBy(User user) {
        return documentRepository.findByUploadedBy(user);
    }

    /**
     * Met à jour les méta-données d'un document (originalFilename, contentType).
     */
    @Transactional
    public Document update(Long id, String originalFilename, String contentType) {
        Document doc = getById(id);
        if (originalFilename != null) doc.setOriginalFilename(originalFilename);
        if (contentType != null) doc.setContentType(contentType);
        doc.setUpdatedAt(Instant.now());
        return documentRepository.save(doc);
    }

    /**
     * Supprime un document et enlève le fichier du stockage.
     */
    @Transactional
    public void delete(Long id) throws java.io.IOException {
        Document doc = getById(id);
        if (doc.getFilename() != null) {
            try {
                Files.deleteIfExists(safeResolve(doc.getFilename()));
            } catch (SecurityException | IOException ignored) { }
        }
        documentRepository.deleteById(id);
    }

    /**
     * Supprime tous les documents associés à un dossier.
     *
     * <p>Cette méthode supprime tous les documents liés à un dossier spécifique,
     * y compris les fichiers physiques sur le disque. Elle est utilisée lors
     * de la suppression d'un dossier pour maintenir la cohérence des données.</p>
     *
     * @param dossier Le dossier dont les documents doivent être supprimés
     */
    @Transactional
    public void deleteByDossier(VisaDossier dossier) {
        log.debug("Suppression des documents du dossier {}", dossier.getId());

        // Récupére les documents via l'ancienne méthode qui fonctionne
        List<Document> documents = documentRepository.findByDossierId(dossier.getId());
        log.debug("Nombre de documents trouvés pour suppression: {}", documents.size());

        // Supprime les fichiers physiques
        for (Document doc : documents) {
            log.debug("Suppression du document ID: {}, Type: {}, Filename: {}", doc.getId(), doc.getType(), doc.getFilename());

            try {
                Path path = safeResolve(doc.getFilename());
                Files.deleteIfExists(path);
                log.debug("Fichier physique supprimé: {}", path);
            } catch (SecurityException | IOException e) {
                log.warn("Erreur lors de la suppression du fichier physique: {}", e.getMessage());
            }
        }

        // Supprime les assignations
        log.debug("Suppression des assignations pour le dossier {}", dossier.getId());
        documentAssignmentRepository.deleteByDossier_Id(dossier.getId());

        // Supprime les documents
        log.debug("Suppression des documents du dossier {}", dossier.getId());
        for (Document doc : documents) {
            documentRepository.delete(doc);
            log.debug("Document supprimé ID: {}", doc.getId());
        }

        log.debug("Suppression terminée pour le dossier {}", dossier.getId());
    }

    /**
     * Récupère tous les documents associés à un dossier de visa.
     *
     * @param dossierId L'ID du dossier de visa
     * @return Liste des documents associés au dossier
     */
    @Transactional(readOnly = true)
    public List<Document> findByDossierId(Long dossierId) {
        // Utiliser l'ancienne méthode qui fonctionne pour récupérer les documents
        List<Document> documents = documentRepository.findByDossierId(dossierId);
        log.debug("Documents trouvés via l'ancienne méthode pour le dossier {}: {}", dossierId, documents.size());

        for (Document doc : documents) {
            log.debug("Document ID: {}, Type: {}, Filename: {}", doc.getId(), doc.getType(), doc.getFilename());
        }
        
        return documents;
    }


    /**
     * Expose le repository pour un usage interne si vraiment nécessaire.
     *
     * <p><strong>Attention :</strong> Cette méthode est exposée uniquement
     * pour des cas d'usage internes spécifiques où l'accès direct au repository
     * est nécessaire. Elle doit être utilisée avec précaution et uniquement
     * dans des contextes où les méthodes publiques du service ne sont pas suffisantes.</p>
     *
     * @return Le repository des documents pour un usage interne
     */
    public DocumentRepository repository() { return documentRepository; }
}
