package it.vistafamiglia.user.service;

import it.vistafamiglia.parent.entity.ParentLink;
import it.vistafamiglia.student.entity.StudentProfile;
import it.vistafamiglia.auth.dto.GuarantorRegisterRequest;
import it.vistafamiglia.auth.dto.StudentRegisterRequest;
import it.vistafamiglia.auth.dto.AgentCreationRequest;
import it.vistafamiglia.auth.service.SecretCodeGenerator;
import it.vistafamiglia.student.repository.StudentProfileRepository;
import it.vistafamiglia.student.repository.StudentOnboardingRepository;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.document.service.DocumentService;
import it.vistafamiglia.parent.service.ParentProfileService;
import it.vistafamiglia.parent.service.ParentLinkService;
import it.vistafamiglia.parent.repository.ParentProfileRepository;
import it.vistafamiglia.parent.repository.ParentLinkRepository;
import it.vistafamiglia.notification.repository.PremiumAssignmentRepository;
import it.vistafamiglia.messaging.repository.ConversationRepository;
import it.vistafamiglia.notification.repository.NotificationRepository;
import it.vistafamiglia.guarent.repository.GuarantAssignmentRepository;
import it.vistafamiglia.messaging.repository.MessagingActivationCodeRepository;
import it.vistafamiglia.configuration.EmailService;
import it.vistafamiglia.securite.PasswordValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service de gestion des utilisateurs
 *
 * Cette classe implémente la logique métier pour la gestion des utilisateurs :
 * - Inscription de nouveaux utilisateurs avec différents rôles
 * - Authentification via Spring Security (UserDetailsService)
 * - Gestion des profils utilisateur
 * - Validation des données et règles métier
 *
 * Implémente UserDetailsService pour l'intégration avec Spring Security :
 * - Chargement des utilisateurs pour l'authentification
 * - Gestion des autorités et rôles
 * - Support de l'authentification JWT
 *
 * Caractéristiques :
 * - Gestion transactionnelle des opérations
 * - Encodage sécurisé des mots de passe avec BCrypt
 * - Validation de l'unicité des emails
 * - Attribution automatique des rôles par défaut
 * - Support de différents types d'inscription (étudiant, parent, garant)
 *
 * Utilise @RequiredArgsConstructor pour l'injection automatique des dépendances
 * et @Transactional pour la gestion des transactions.
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentOnboardingRepository studentOnboardingRepository;
    private final VisaDossierRepository visaDossierRepository;
    private final DossierService dossierService;
    private final DocumentService documentService;
    private final SecretCodeGenerator secretCodeGenerator;
    private final ParentProfileService parentProfileService;
    private final ParentLinkService parentLinkService;
    private final ParentProfileRepository parentProfileRepository;
    private final ParentLinkRepository parentLinkRepository;
    private final PremiumAssignmentRepository premiumAssignmentRepository;
    private final ConversationRepository conversationRepository;
    private final NotificationRepository notificationRepository;
    private final GuarantAssignmentRepository guarantAssignmentRepository;
    private final MessagingActivationCodeRepository messagingActivationCodeRepository;
    private final EmailService emailService;

    /**
     * Charge un utilisateur par son nom d'utilisateur pour Spring Security
     *
     * Cette méthode est appelée automatiquement par Spring Security lors de :
     * - L'authentification des utilisateurs
     * - La validation des tokens JWT
     * - La vérification des autorités
     *
     * Implémentation :
     * - Utilise le repository pour rechercher l'utilisateur par email
     * - Lance une exception si l'utilisateur n'existe pas
     * - Retourne l'utilisateur avec ses rôles chargés
     *
     * @param /username Le nom d'utilisateur (email dans notre cas)
     * @return UserDetails de l'utilisateur
     * @throws UsernameNotFoundException Si l'utilisateur n'existe pas
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)//username
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
    }

    /**
     * Récupère un utilisateur par son ID
     *
     * @param userId L'ID de l'utilisateur
     * @return L'utilisateur trouvé ou null si non trouvé
     */
    @Transactional(readOnly = true)
    public User getUserById(UUID userId) {
        return userRepository.findById(userId).orElse(null);
    }

    /**
     * Inscription d'un utilisateur avec informations personnelles et rôles
     *
     * Cette méthode permet de créer des comptes utilisateurs avec des rôles
     * personnalisés. Elle est principalement utilisée pour :
     * - Créer des comptes administrateurs
     * - Créer des comptes système
     * - Créer des comptes avec des rôles non standard
     * - Créer des comptes avec informations personnelles complètes
     *
     * Processus d'inscription :
     * 1. Vérification de l'unicité de l'email
     * 2. Encodage sécurisé du mot de passe avec BCrypt
     * 3. Création de l'entité User avec les informations fournies
     * 4. Attribution des rôles spécifiés ou rôle étudiant par défaut
     * 5. Sauvegarde en base de données
     *
     * @param email Email unique de l'utilisateur
     * @param rawPassword Mot de passe en clair (sera encodé)
     * @param /firstName Prénom de l'utilisateur
     * @param /lastName Nom de famille de l'utilisateur
     * @param roles Ensemble des rôles à attribuer
     * @return L'utilisateur créé et sauvegardé
     * @throws IllegalArgumentException Si l'email est déjà utilisé
     */

    /**
     * 1. Première fonction register  - Surcharge simple :
     *  C'est une surcharge de méthode qui fournit des valeurs par défaut pour firstName et lastName
     *  Elle appelle la deuxième fonction avec des valeurs par défaut ("Prénom", "Nom")
     *  Utilisée dans AuthController.register() pour l'inscription générique
     */
    @Transactional
    public User register(String email, String rawPassword, Set<RoleName> roles) {
        return register(email, rawPassword, "Prénom", "Nom", roles);
    }

    /**
     * 2. Deuxième fonction register - Implémentation complète
     *  C'est l'implémentation principale qui fait le vrai travail
     *  Elle accepte tous les paramètres nécessaires
     *  Elle gère la logique métier (vérification email, encodage mot de passe, etc.)
     */
    @Transactional
    public User register(String email, String rawPassword, String firstName, String lastName, Set<RoleName> roles) {
        return register(email, rawPassword, firstName, lastName, null, roles);
    }

    @Transactional
    public User register(String email, String rawPassword, String firstName, String lastName, String phone, Set<RoleName> roles) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail déjà enregistré");
        }
        User user = User.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .roles(roles == null || roles.isEmpty() ? Set.of(RoleName.ROLE_ETUDIANT) : roles)
                .build();
        user = userRepository.save(user);

        // Si l'utilisateu a le rôle étudiant, créer automatiquement le profil étudiant minimal
        if (user.getRoles().contains(RoleName.ROLE_ETUDIANT)) {
            StudentProfile.StudentProfileBuilder profileBuilder = StudentProfile.builder()
                    .user(user)
                    .firstName(firstName)
                    .lastName(lastName);
            
            // Ajoute le téléphone seulement s'il est fourni
            if (phone != null && !phone.trim().isEmpty()) {
                profileBuilder.phone(phone);
            }
            
            StudentProfile profile = profileBuilder.build();
            studentProfileRepository.save(profile);
        }

        return user;
    }

    /**
     * Inscription d'un étudiant avec profil complet
     *
     * Cette méthode crée un compte étudiant avec toutes les informations
     * nécessaires pour le processus de visa. Elle inclut :
     * - Création du compte utilisateur avec rôle ROLE_ETUDIANT
     * - Configuration de la langue préférée
     * - Préparation pour la création du profil étudiant (TODO)
     *
     * Informations traitées :
     * - Données d'authentification (email, mot de passe)
     * - Informations personnelles (prénom, nom)
     * - Informations de visa (pays, niveau d'études, langue)
     * - Certificat de langue (structure préparée)
     *
     * TODO : Implémentation complète
     * - Création du profil étudiant (StudentProfile)
     * - Création du dossier de visa (VisaDossier)
     * - Gestion des documents et certificats
     *
     * @param email Email unique de l'étudiant
     * @param rawPassword Mot de passe en clair
     * @param firstName Prénom de l'étudiant
     * @param lastName Nom de famille de l'étudiant
     * @param birthDate Date de naissance
     * @param birthCountry Pays de naissance
     * @param visaDepositCountry Pays de dépôt de visa
     * @param currentStudyLevel Niveau d'études actuel
     * @param preferredLanguage Langue préférée
     * @param languageCert Informations du certificat de langue
     * @return L'utilisateur étudiant créé
     * @throws IllegalArgumentException Si l'email est déjà utilisé
     */
    @Transactional
    public User registerStudent(String email, String rawPassword, String firstName, String lastName,
                                java.time.LocalDate birthDate, String birthCountry, String visaDepositCountry,
                                String currentStudyLevel, String preferredLanguage, String phone,
                                StudentRegisterRequest.LanguageCertificateRequest languageCert) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail déjà enregistré");
        }
        PasswordValidator.validate(rawPassword);

        // Créer l'utilisateur
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .firstName(firstName)
                .lastName(lastName)
                .roles(Set.of(RoleName.ROLE_ETUDIANT))
                .preferredLocale(preferredLanguage)
                .build();
        user = userRepository.save(user);

        // Créer automatiquement le profil étudiant avec seulement les informations fournies
        StudentProfile.StudentProfileBuilder profileBuilder = StudentProfile.builder()
                .user(user)
                .firstName(firstName)
                .lastName(lastName);
        
        // Ajoute seulement les informations qui ne sont pas null
        if (birthDate != null) profileBuilder.birthDate(birthDate);
        if (birthCountry != null) profileBuilder.birthCountry(birthCountry);
        if (visaDepositCountry != null) profileBuilder.visaSubmissionCountry(visaDepositCountry);
        if (currentStudyLevel != null) profileBuilder.currentStudyLevel(currentStudyLevel);
        if (preferredLanguage != null) profileBuilder.preferredLanguage(preferredLanguage);
        if (phone != null && !phone.trim().isEmpty()) profileBuilder.phone(phone);
        if (languageCert != null && languageCert.getLevel() != null) profileBuilder.languageLevel(languageCert.getLevel());
        
        StudentProfile profile = profileBuilder.build();
        studentProfileRepository.save(profile);

        return user;
    }

    /**
     * Inscription d'un parent/tuteur
     *
     * Cette méthode crée un compte parent qui sera lié à un étudiant
     * existant. Elle inclut :
     * - Création du compte utilisateur avec rôle ROLE_PARENT
     * - Informations de contact (téléphone)
     * - Relation avec l'étudiant
     * - Préparation pour la création du lien parent-étudiant (TODO)
     *
     * TODO : Implémentation complète
     * - Création du profil parent
     * - Établissement du lien avec l'étudiant
     * - Validation de l'existence de l'étudiant
     * - Gestion des notifications parent-étudiant
     *
     * @param email Email unique du parent
     * @param rawPassword Mot de passe en clair
     * @param firstName Prénom du parent
     * @param lastName Nom de famille du parent
     * @param phone Numéro de téléphone du parent
     * @param relationshipWithStudent Relation avec l'étudiant
     * @param studentEmail Email de l'étudiant à lier
     * @return L'utilisateur parent créé
     * @throws IllegalArgumentException Si l'email est déjà utilisé
     */
    @Transactional
    public User registerParent(String email, String rawPassword, String firstName, String lastName,
                               String phone, String relationshipWithStudent, String studentEmail) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail déjà enregistré");
        }
        PasswordValidator.validate(rawPassword);

        // Crée l'utilisateur parent
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .firstName(firstName)
                .lastName(lastName)
                .roles(Set.of(RoleName.ROLE_PARENT))
                .build();
        user = userRepository.save(user);

        // Créer le profil parent
        String relationship = (relationshipWithStudent != null && !relationshipWithStudent.trim().isEmpty()) 
            ? relationshipWithStudent 
            : "Parent"; // Valeur par défaut
        parentProfileService.createProfile(user, firstName, lastName, phone, relationship);
        
        // Créer le lien avec l'étudiant si l'email est fourni
        if (studentEmail != null && !studentEmail.trim().isEmpty()) {
            try {
                log.debug("Tentative de liaison parent-enfant - Email étudiant: {}", studentEmail);

                User student = userRepository.findByEmail(studentEmail)
                    .orElseThrow(() -> new IllegalArgumentException("Étudiant avec l'email " + studentEmail + " non trouvé"));

                log.debug("Étudiant trouvé: {} (ID: {}), Parent: {} (ID: {})", student.getEmail(), student.getId(), user.getEmail(), user.getId());

                // Créer le lien parent-enfant
                ParentLink link = parentLinkService.create(user, student.getId());
                log.debug("Lien créé avec succès: {}", link.getId());

            } catch (Exception e) {
                // Log l'erreur mais ne pas faire échouer l'inscription
                log.error("Erreur lors de la création du lien parent-enfant: {}", e.getMessage(), e);
            }
        } else {
            log.debug("Aucun email étudiant fourni");
        }

        return user;
    }

    /**
     * Inscription d'un garant/conseiller
     *
     * Cette méthode crée un compte garant qui accompagnera les étudiants
     * dans leur processus de visa. Elle inclut :
     * - Création du compte utilisateur avec rôle ROLE_GARANT
     * - Informations professionnelles et financières
     * - Préparation pour la création du profil garant (TODO)
     *
     * TODO : Implémentation complète
     * - Création du profil garant avec :
     *   * Profession et expertise
     *   * Pays de résidence
     *   * Revenus annuels
     *   * Justificatif de revenus
     * - Validation des informations financières
     * - Gestion des documents de garantie
     *
     * @param request DTO contenant toutes les informations du garant
     * @return L'utilisateur garant créé
     * @throws IllegalArgumentException Si l'email est déjà utilisé
     */
    @Transactional
    public User registerGuarantor(GuarantorRegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        PasswordValidator.validate(request.getPassword());
        // Crée l'utilisateur garant avec le compte inactif (doit être activé par l'admin)
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .roles(Set.of(RoleName.ROLE_GARANT))
                .accountActivated(Boolean.FALSE) // Compte inactif par défaut, doit être activé par l'admin
                .build();
        user = userRepository.save(user);
        return user;
    }

    /**
     * Crée un compte agent avec code secret généré automatiquement
     *
     * Cette méthode est utilisée par l'administrateur pour créer des comptes agents.
     * Elle génère automatiquement un code secret unique pour l'agent.
     *
     * @param request DTO contenant les informations de l'agent
     * @return L'utilisateur agent créé avec son code secret
     * @throws IllegalArgumentException Si l'email est déjà utilisé
     */
    @Transactional
    public User createAgent(AgentCreationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        // Générer un code secret unique en clair (affiché une seule fois à l'admin)
        String clearCode = secretCodeGenerator.generateSecretCodeWithPrefix("AGENT");

        // Créer l'utilisateur agent en stockant le code haché (BCrypt)
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .secretCode(passwordEncoder.encode(clearCode))
                .clearSecretCode(clearCode) // transient : renvoyé à l'admin, jamais persisté
                .roles(Set.of(RoleName.ROLE_AGENT))
                .emailVerified(true)
                .build();

        return userRepository.save(user);
    }

    /**
     * Met à jour le profil d'un utilisateur existant
     *
     * Cette méthode permet de mettre à jour les informations de profil
     * d'un utilisateur connecté. Seuls les champs fournis dans la requête
     * seront mis à jour, les autres resteront inchangés.
     *
     * Champs modifiables :
     * - preferredLocale : Langue et format préférés
     *
     * @param user L'utilisateur à mettre à jour
     * @param request Les nouvelles données à appliquer
     * @return L'utilisateur mis à jour
     */
    @Transactional
    public User updateProfile(User user, it.vistafamiglia.user.dto.MiseAJourUserRequest request) {
        if (request.getPreferredLocale() != null) user.setPreferredLocale(request.getPreferredLocale());
        if (request.getFirstName() != null && !request.getFirstName().isBlank()) user.setFirstName(request.getFirstName());
        if (request.getLastName()  != null && !request.getLastName().isBlank())  user.setLastName(request.getLastName());
        user.setUpdatedAt(java.time.Instant.now());
        return userRepository.save(user);
    }

    /**
     * Supprime un utilisateur et toutes ses données associées
     *
     * @param userId L'ID de l'utilisateur à supprimer
     * @throws IllegalArgumentException Si l'utilisateur n'existe pas
     */
    @Transactional
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable avec l'ID: " + userId));

        // 1. Supprime tous les liens de parenté où l'utilisateur est parent ou enfant (AVANT le ParentProfile)
        List<ParentLink> parentLinks = parentLinkRepository.findByParent(user);
        if (!parentLinks.isEmpty()) {
            parentLinkRepository.deleteAll(parentLinks);
            parentLinkRepository.flush(); // Force le flush pour s'assurer que la suppression est effectuée
        }
        
        List<ParentLink> childLinks = parentLinkRepository.findByChild(user);
        if (!childLinks.isEmpty()) {
            parentLinkRepository.deleteAll(childLinks);
            parentLinkRepository.flush(); // Force le flush pour s'assurer que la suppression est effectuée
        }

        // 2. Supprime les assignations premium où l'utilisateur est étudiant ou agent
        List<it.vistafamiglia.notification.entity.PremiumAssignment> studentAssignments = 
            premiumAssignmentRepository.findHistoryByStudent(user);
        if (!studentAssignments.isEmpty()) {
            premiumAssignmentRepository.deleteAll(studentAssignments);
            premiumAssignmentRepository.flush();
        }
        
        List<it.vistafamiglia.notification.entity.PremiumAssignment> agentAssignments = 
            premiumAssignmentRepository.findByAgent(user);
        if (!agentAssignments.isEmpty()) {
            premiumAssignmentRepository.deleteAll(agentAssignments);
            premiumAssignmentRepository.flush();
        }

        // 3. Supprime le profil parent s'il existe (APRÈS les ParentLink et PremiumAssignments)
        Optional<it.vistafamiglia.parent.entity.ParentProfile> parentProfileOpt = parentProfileRepository.findByUser(user);
        if (parentProfileOpt.isPresent()) {
            it.vistafamiglia.parent.entity.ParentProfile parentProfile = parentProfileOpt.get();
            UUID parentProfileId = parentProfile.getId();
            parentProfileRepository.deleteById(parentProfileId);
            parentProfileRepository.flush(); // Force le flush pour s'assurer que la suppression est effectuée
        }

        // 4a. Supprime le processus d'onboarding étudiant s'il existe (FK vers users)
        studentOnboardingRepository.findByUser(user).ifPresent(onboarding -> {
            studentOnboardingRepository.delete(onboarding);
            studentOnboardingRepository.flush();
        });

        // 4b. Supprime le profil étudiant s'il existe
        studentProfileRepository.findByUser(user).ifPresent(profile -> {
            studentProfileRepository.delete(profile);
            studentProfileRepository.flush();
        });

        // 4.2. Supprime tous les codes d'activation de messagerie pour l'utilisateur (en tant qu'étudiant ou admin)
        // Supprimer les codes où l'utilisateur est étudiant
        List<it.vistafamiglia.messaging.entity.MessagingActivationCode> studentActivationCodes = 
            messagingActivationCodeRepository.findByStudentOrderByCreatedAtDesc(user);
        if (!studentActivationCodes.isEmpty()) {
            messagingActivationCodeRepository.deleteAll(studentActivationCodes);
            messagingActivationCodeRepository.flush();
        }
        
        // Supprimer les codes où l'utilisateur est admin (générateur)
        List<it.vistafamiglia.messaging.entity.MessagingActivationCode> adminActivationCodes = 
            messagingActivationCodeRepository.findByAdmin(user);
        if (!adminActivationCodes.isEmpty()) {
            messagingActivationCodeRepository.deleteAll(adminActivationCodes);
            messagingActivationCodeRepository.flush();
        }

        // 4.5. Supprime toutes les assignations de garant où l'utilisateur est garant (AVANT les dossiers)
        List<it.vistafamiglia.guarent.entity.GuarantAssignment> guarantAssignments = guarantAssignmentRepository.findByGuarant(user);
        if (!guarantAssignments.isEmpty()) {
            guarantAssignmentRepository.deleteAll(guarantAssignments);
            guarantAssignmentRepository.flush();
        }

        // 5a. Nullifier assignedAgent sur les dossiers où l'utilisateur est agent assigné (évite FK violation)
        List<VisaDossier> assignedDossiers = visaDossierRepository.findByAssignedAgent(user);
        for (VisaDossier dossier : assignedDossiers) {
            dossier.setAssignedAgent(null);
        }
        if (!assignedDossiers.isEmpty()) {
            visaDossierRepository.saveAll(assignedDossiers);
            visaDossierRepository.flush();
        }

        // 5b. Supprime tous les dossiers dont l'utilisateur est propriétaire (cascade sur les documents)
        List<VisaDossier> dossiers = visaDossierRepository.findByOwner(user);
        for (VisaDossier dossier : dossiers) {
            dossierService.delete(dossier.getId());
        }

        // 6. Supprime toutes les conversations où l'utilisateur est participant (cela supprimera aussi les messages grâce au cascade)
        List<it.vistafamiglia.messaging.entity.Conversation> conversations = conversationRepository.findByParticipant(userId);
        if (!conversations.isEmpty()) {
            conversationRepository.deleteAll(conversations);
            conversationRepository.flush();
        }

        // 7. Supprime toutes les notifications liées à l'utilisateur
        List<it.vistafamiglia.notification.entity.Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user);
        if (!notifications.isEmpty()) {
            notificationRepository.deleteAll(notifications);
            notificationRepository.flush();
        }

        // 8. Supprimer l'utilisateur
        userRepository.delete(user);
        userRepository.flush(); // Force le flush final
    }

    /**
     * Suppression logique (soft delete) — préserve les données pour les statistiques.
     * L'utilisateur ne peut plus se connecter mais les données historiques sont conservées.
     *
     * @param userId ID de l'utilisateur à désactiver
     * @param reason Raison de la suppression (audit trail)
     */
    @Transactional
    public void softDeleteUser(UUID userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable avec l'ID: " + userId));

        if (Boolean.TRUE.equals(user.getDeleted())) {
            throw new IllegalStateException("Ce compte a déjà été supprimé.");
        }

        user.softDelete(reason != null ? reason : "Suppression demandée par l'utilisateur");
        user.setAccountActivated(false);
        userRepository.save(user);
        log.info("Soft delete du compte userId={} ({})", userId, user.getEmail());
    }

    /**
     * Change le mot de passe de l'utilisateur connecté après vérification du mot de passe actuel.
     *
     * @param userId          ID de l'utilisateur
     * @param currentPassword Mot de passe actuel (pour confirmation)
     * @param newPassword     Nouveau mot de passe (validé par PasswordValidator)
     * @throws IllegalArgumentException si le mot de passe actuel est incorrect ou le nouveau invalide
     */
    @Transactional
    public void changePassword(UUID userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable avec l'ID: " + userId));

        if (currentPassword == null || currentPassword.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe actuel est requis.");
        }
        if (user.getPasswordHash() == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Le mot de passe actuel est incorrect.");
        }

        // Valide la robustesse du nouveau mot de passe (mêmes règles que la réinitialisation)
        it.vistafamiglia.securite.PasswordValidator.validate(newPassword);

        if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Le nouveau mot de passe doit être différent de l'ancien.");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Mot de passe modifié pour userId={} ({})", userId, user.getEmail());
    }

    /**
     * Restaure un compte soft-deleted (admin uniquement).
     */
    @Transactional
    public void restoreUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable avec l'ID: " + userId));

        user.setDeleted(false);
        user.setDeletedAt(null);
        user.setDeletedReason(null);
        user.setAccountActivated(true);
        user.setUpdatedAt(java.time.Instant.now());
        userRepository.save(user);
        log.info("Restauration du compte userId={} ({})", userId, user.getEmail());
    }
}
