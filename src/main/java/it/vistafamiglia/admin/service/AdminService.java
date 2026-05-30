package it.vistafamiglia.admin.service;

import it.vistafamiglia.admin.dto.DossierStatisticsDto;
import it.vistafamiglia.admin.dto.UserStatisticsDto;
import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.messaging.entity.Conversation;
import it.vistafamiglia.messaging.repository.ConversationRepository;
import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.notification.repository.NotificationRepository;
import it.vistafamiglia.notification.repository.PremiumAssignmentRepository;
import it.vistafamiglia.student.entity.StudentOnboarding;
import it.vistafamiglia.student.entity.StudentProfile;
import it.vistafamiglia.student.service.StudentOnboardingService;
import it.vistafamiglia.student.service.StudentService;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import it.vistafamiglia.user.service.UserService;
import it.vistafamiglia.parent.entity.ParentLink;
import it.vistafamiglia.parent.service.ParentLinkService;
import it.vistafamiglia.parent.service.ParentProfileService;
import it.vistafamiglia.parent.repository.ParentLinkRepository;
import it.vistafamiglia.parent.repository.ParentProfileRepository;
import it.vistafamiglia.parent.dto.ParentLinkAdminDto;
import it.vistafamiglia.guarent.entity.GuarantAssignment;
import it.vistafamiglia.guarent.repository.GuarantAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final VisaDossierRepository visaDossierRepository;
    private final UserRepository userRepository;
    private final StudentService studentService;
    private final StudentOnboardingService studentOnboardingService;
    private final DossierService dossierService;
    private final NotificationRepository notificationRepository;
    private final PremiumAssignmentRepository premiumAssignmentRepository;
    private final ConversationRepository conversationRepository;
    private final UserService userService;
    private final ParentLinkService parentLinkService;
    private final ParentProfileService parentProfileService;
    private final ParentLinkRepository parentLinkRepository;
    private final ParentProfileRepository parentProfileRepository;
    private final GuarantAssignmentRepository guarantAssignmentRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Retourne les statistiques de dossiers sous forme typée.
     * Remplace le cast non sécurisé du Map.
     */
    @Transactional(readOnly = true)
    public DossierStatisticsDto getDossierStatistics() {
        return new DossierStatisticsDto(
            visaDossierRepository.count(),
            visaDossierRepository.countByDossierStatus(DossierStatus.SUBMITTED),
            visaDossierRepository.countByDossierStatus(DossierStatus.IN_REVIEW),
            visaDossierRepository.countByDossierStatus(DossierStatus.APPROVED),
            visaDossierRepository.countByDossierStatus(DossierStatus.REJECTED),
            visaDossierRepository.countByDossierStatus(DossierStatus.DRAFT)
        );
    }

    /**
     * Retourne les statistiques utilisateur sous forme typée.
     * Remplace le cast non sécurisé du Map.
     */
    @Transactional(readOnly = true)
    public UserStatisticsDto getUserStatistics() {
        return new UserStatisticsDto(
            userRepository.count(),
            userRepository.countByRolesContaining(RoleName.ROLE_ETUDIANT),
            userRepository.countByRolesContaining(RoleName.ROLE_PARENT),
            userRepository.countByRolesContaining(RoleName.ROLE_GARANT),
            userRepository.countByRolesContaining(RoleName.ROLE_AGENT),
            userRepository.countByRolesContaining(RoleName.ROLE_ADMIN)
        );
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getGlobalStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // Statistiques des dossiers
        Map<String, Long> dossierStats = new HashMap<>();
        dossierStats.put("total", visaDossierRepository.count());
        dossierStats.put("submitted", visaDossierRepository.countByDossierStatus(DossierStatus.SUBMITTED));
        dossierStats.put("inReview", visaDossierRepository.countByDossierStatus(DossierStatus.IN_REVIEW));
        dossierStats.put("approved", visaDossierRepository.countByDossierStatus(DossierStatus.APPROVED));
        dossierStats.put("rejected", visaDossierRepository.countByDossierStatus(DossierStatus.REJECTED));
        dossierStats.put("draft", visaDossierRepository.countByDossierStatus(DossierStatus.DRAFT));
        stats.put("dossiers", dossierStats);

        // Statistiques des utilisateurs
        Map<String, Long> userStats = new HashMap<>();
        userStats.put("total", userRepository.count());
        userStats.put("students", userRepository.countByRolesContaining(RoleName.ROLE_ETUDIANT));
        userStats.put("parents", userRepository.countByRolesContaining(RoleName.ROLE_PARENT));
        userStats.put("guarantors", userRepository.countByRolesContaining(RoleName.ROLE_GARANT));
        userStats.put("agents", userRepository.countByRolesContaining(RoleName.ROLE_AGENT));
        userStats.put("admins", userRepository.countByRolesContaining(RoleName.ROLE_ADMIN));
        stats.put("users", userStats);

        // Statistiques de performance
        long totalDossiers = dossierStats.get("total");
        long approvedDossiers = dossierStats.get("approved");
        long rejectedDossiers = dossierStats.get("rejected");

        Map<String, Double> performanceStats = new HashMap<>();
        performanceStats.put("approvalRate", totalDossiers > 0 ? (double) approvedDossiers / totalDossiers * 100 : 0.0);
        performanceStats.put("rejectionRate", totalDossiers > 0 ? (double) rejectedDossiers / totalDossiers * 100 : 0.0);
        performanceStats.put("pendingRate", totalDossiers > 0 ? (double) (totalDossiers - approvedDossiers - rejectedDossiers) / totalDossiers * 100 : 0.0);
        stats.put("performance", performanceStats);

        return stats;
    }

    @Transactional(readOnly = true)
    public List<User> getAllStudents() {
        try {
            return userRepository.findByRolesContaining(RoleName.ROLE_ETUDIANT);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des étudiants", e);
            return List.of(); // Retourner une liste vide plutôt que de lever une exception
        }
    }

    /**
     * Recherche/filtre des étudiants côté serveur.
     *
     * <p>Méthode additive : si {@code search} est null/vide, retourne tous les étudiants
     * (comportement identique à {@link #getAllStudents()}). Sinon, filtre par prénom,
     * nom ou email (insensible à la casse).</p>
     *
     * @param search Terme de recherche optionnel (prénom, nom ou email)
     * @return Liste des étudiants correspondants
     */
    @Transactional(readOnly = true)
    public List<User> searchStudents(String search) {
        try {
            List<User> students = userRepository.findByRolesContaining(RoleName.ROLE_ETUDIANT);
            if (search == null || search.isBlank()) {
                return students;
            }
            final String term = search.trim().toLowerCase();
            return students.stream()
                    .filter(u -> {
                        String first = u.getFirstName() != null ? u.getFirstName().toLowerCase() : "";
                        String last  = u.getLastName()  != null ? u.getLastName().toLowerCase()  : "";
                        String email = u.getEmail()     != null ? u.getEmail().toLowerCase()     : "";
                        return first.contains(term) || last.contains(term) || email.contains(term);
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Erreur lors de la recherche des étudiants (search={})", search, e);
            return List.of();
        }
    }

    @Transactional(readOnly = true)
    public User getStudentDetails(UUID studentId) {
        return userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'ID: " + studentId));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllStudentsWithOnboardingStatus() {
        return getAllStudentsWithOnboardingStatus(null);
    }

    /**
     * Variante avec recherche serveur optionnelle.
     * Si {@code search} est null/vide, comportement identique à la méthode sans paramètre.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllStudentsWithOnboardingStatus(String search) {
        List<User> students = userRepository.findByRolesContaining(RoleName.ROLE_ETUDIANT);
        if (search != null && !search.isBlank()) {
            final String term = search.trim().toLowerCase();
            students = students.stream()
                    .filter(u -> {
                        String first = u.getFirstName() != null ? u.getFirstName().toLowerCase() : "";
                        String last  = u.getLastName()  != null ? u.getLastName().toLowerCase()  : "";
                        String email = u.getEmail()     != null ? u.getEmail().toLowerCase()     : "";
                        return first.contains(term) || last.contains(term) || email.contains(term);
                    })
                    .collect(Collectors.toList());
        }
        return students.stream()
                .map(student -> {
                    Map<String, Object> studentInfo = new HashMap<>();
                    studentInfo.put("userId", student.getId());
                    studentInfo.put("firstName", student.getFirstName());
                    studentInfo.put("lastName", student.getLastName());
                    studentInfo.put("email", student.getEmail());
                    studentInfo.put("messagingActivated", Boolean.TRUE.equals(student.getMessagingActivated()));
                    // Indique si le compte a été supprimé (soft delete)
                    studentInfo.put("deleted", Boolean.TRUE.equals(student.getDeleted()));

                    // Phone depuis StudentProfile (seulement si contient des chiffres)
                    try {
                        StudentProfile sp = studentService.getByUser(student);
                        String rawPhone = sp != null ? sp.getPhone() : null;
                        boolean isRealPhone = rawPhone != null && rawPhone.matches(".*\\d.*");
                        studentInfo.put("phone", isRealPhone ? rawPhone : null);
                    } catch (Exception e) {
                        studentInfo.put("phone", null);
                    }

                    // Récupérer les informations d'onboarding
                    try {
                        StudentOnboarding onboarding = studentOnboardingService.getOnboardingStatus(student.getId());
                        studentInfo.put("currentStep", onboarding.getCurrentStep());
                        studentInfo.put("stepDescription", onboarding.getCurrentStep().getDescription());
                        studentInfo.put("b2CertificateProvided", onboarding.getB2CertificateProvided());
                        studentInfo.put("b2CertificateValidated", onboarding.getB2CertificateValidated());
                        studentInfo.put("b2CertificateType", onboarding.getB2CertificateType());
                        studentInfo.put("b2CertificateScore", onboarding.getB2CertificateScore());
                        studentInfo.put("b2CertificateFilename", onboarding.getB2CertificateFilename());
                        studentInfo.put("submittedAt", onboarding.getB2CertificateSubmittedAt());
                        studentInfo.put("validatedAt", onboarding.getB2CertificateValidatedAt());
                        studentInfo.put("validationNotes", onboarding.getValidationNotes());
                        studentInfo.put("updatedAt", onboarding.getUpdatedAt());
                        // Date d'inscription : user.createdAt en priorité, fallback sur onboarding.createdAt
                        String createdAt = student.getCreatedAt() != null
                                ? student.getCreatedAt().toString()
                                : (onboarding.getCreatedAt() != null ? onboarding.getCreatedAt().toString() : null);
                        studentInfo.put("createdAt", createdAt);
                    } catch (Exception e) {
                        // Si pas d'onboarding, utiliser uniquement user.createdAt
                        studentInfo.put("createdAt", student.getCreatedAt() != null ? student.getCreatedAt().toString() : null);
                        studentInfo.put("currentStep", "ACCOUNT_CREATED");
                        studentInfo.put("stepDescription", "Compte créé - En attente du diplôme B2");
                        studentInfo.put("b2CertificateProvided", false);
                        studentInfo.put("b2CertificateValidated", false);
                    }
                    
                    // Statut premium de l'étudiant
                    studentInfo.put("premiumActive", Boolean.TRUE.equals(student.getPremiumActive()));

                    return studentInfo;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentProfile> getAllStudentProfiles() {
        return studentService.getAllProfiles();
    }

    @Transactional(readOnly = true)
    public List<VisaDossier> getAllDossiers() {
        return visaDossierRepository.findAll();
    }

    @Transactional(readOnly = true)
    public java.util.Optional<VisaDossier> getDossierById(UUID id) {
        return visaDossierRepository.findById(id);
    }

    /** Statistiques utilisateurs incluant soft-deleted (pour l'audit admin) */
    @Transactional(readOnly = true)
    public Map<String, Object> getDetailedUserStatistics() {
        Map<String, Object> stats = new HashMap<>();
        long total   = userRepository.count();
        long deleted = userRepository.countByDeletedTrue();
        stats.put("total",      total);
        stats.put("active",     total - deleted);
        stats.put("deleted",    deleted);
        stats.put("students",   userRepository.countByRolesContaining(it.vistafamiglia.user.entity.RoleName.ROLE_ETUDIANT));
        stats.put("parents",    userRepository.countByRolesContaining(it.vistafamiglia.user.entity.RoleName.ROLE_PARENT));
        stats.put("guarantors", userRepository.countByRolesContaining(it.vistafamiglia.user.entity.RoleName.ROLE_GARANT));
        stats.put("agents",     userRepository.countByRolesContaining(it.vistafamiglia.user.entity.RoleName.ROLE_AGENT));
        stats.put("admins",     userRepository.countByRolesContaining(it.vistafamiglia.user.entity.RoleName.ROLE_ADMIN));
        return stats;
    }

    @Transactional(readOnly = true)
    public List<VisaDossier> getDossiersByStatus(DossierStatus status) {
        return visaDossierRepository.findByDossierStatus(status);
    }

    @Transactional
    public VisaDossier assignDossierToAgent(UUID dossierId, UUID agentId) {
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));

        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent non trouvé"));
        
        // Vérifier que l'agent a le rôle AGENT
        if (!agent.getRoles().contains(RoleName.ROLE_AGENT)) {
            throw new RuntimeException("L'utilisateur n'est pas un agent");
        }
        
        // Permettre la réassignation : si le dossier est déjà assigné, on peut le réassigner à un autre agent
        // (utile pour réassigner après suppression d'un agent ou changement d'agent)
        if (dossier.getAssignedAgent() != null && !dossier.getAssignedAgent().getId().equals(agentId)) {
            log.debug("Réassignation du dossier {} de l'agent {} à l'agent {}", dossierId, dossier.getAssignedAgent().getId(), agentId);
        }
        
        // Vérifier que le dossier est en statut SUBMITTED ou IN_REVIEW (pour permettre la réassignation)
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED && dossier.getDossierStatus() != DossierStatus.IN_REVIEW) {
            throw new RuntimeException("Ce dossier ne peut pas être assigné dans son état actuel");
        }
        
        dossier.setAssignedAgent(agent);
        // Si le dossier était en SUBMITTED, le mettre en IN_REVIEW lors de l'assignation
        if (dossier.getDossierStatus() == DossierStatus.SUBMITTED) {
            dossier.setDossierStatus(DossierStatus.IN_REVIEW);
        }
        return visaDossierRepository.save(dossier);
    }

    @Transactional
    public VisaDossier reviewDossier(UUID dossierId) {
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
        
        // Vérifier que le dossier est en statut SUBMITTED
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED) {
            throw new RuntimeException("Ce dossier ne peut pas être mis en révision dans son état actuel");
        }
        
        dossier.setDossierStatus(DossierStatus.IN_REVIEW);
        VisaDossier savedDossier = visaDossierRepository.save(dossier);
        
        // Créer une notification pour l'étudiant
        try {
            User student = savedDossier.getOwner();
            Notification notification = Notification.builder()
                .user(student)
                .type(Notification.NotificationType.DOSSIER_IN_REVIEW)
                .title("Dossier en Révision")
                .message("Votre dossier " + savedDossier.getDossierNumber() + " a été mis en révision par l'administrateur.")
                .metadata("{\"dossierId\": \"" + savedDossier.getId() + "\"}")
                .isRead(false)
                .createdAt(Instant.now())
                .build();
            notificationRepository.save(notification);
        } catch (Exception e) {
            log.warn("Erreur lors de la création de la notification: {}", e.getMessage());
        }

        return savedDossier;
    }

    @Transactional
    public VisaDossier approveDossier(UUID dossierId) {
        log.debug("Approbation du dossier {} via AdminService — délègue à DossierService", dossierId);

        // Délègue la logique core : validation statut + changement + historique + archivage documents
        dossierService.approve(dossierId);

        // Recharge le dossier mis à jour pour les notifications et le retour
        VisaDossier savedDossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé après approbation"));

        // Notifications admin-specific (étudiant + agent)
        try {
            User student = savedDossier.getOwner();
            log.debug("Notification d'approbation pour l'étudiant: {}", student.getEmail());

            notificationRepository.save(Notification.builder()
                .user(student)
                .type(Notification.NotificationType.DOSSIER_APPROVED)
                .title("Dossier Approuvé")
                .message("Félicitations ! Votre dossier " + savedDossier.getDossierNumber() + " a été approuvé par l'administrateur.")
                .metadata("{\"dossierId\": \"" + savedDossier.getId() + "\"}")
                .isRead(false)
                .createdAt(Instant.now())
                .build());

            if (savedDossier.getAssignedAgent() != null) {
                notificationRepository.save(Notification.builder()
                    .user(savedDossier.getAssignedAgent())
                    .type(Notification.NotificationType.AGENT_DOSSIER_APPROVED)
                    .title("Dossier Approuvé")
                    .message("Le dossier " + savedDossier.getDossierNumber() + " de " + student.getFirstName() + " " + student.getLastName() + " a été approuvé par l'administrateur.")
                    .metadata("{\"dossierId\": \"" + savedDossier.getId() + "\", \"studentId\": \"" + student.getId() + "\"}")
                    .isRead(false)
                    .createdAt(Instant.now())
                    .build());
            }
        } catch (Exception e) {
            log.error("Erreur lors de la création des notifications d'approbation: {}", e.getMessage(), e);
        }

        log.debug("Dossier {} approuvé avec succès", dossierId);
        return savedDossier;
    }

    @Transactional
    public VisaDossier rejectDossier(UUID dossierId, String reason) {
        log.debug("Rejet du dossier {} via AdminService — délègue à DossierService", dossierId);

        // Délègue la logique core : validation statut + changement + historique + archivage documents
        dossierService.reject(dossierId, reason);

        // Recharge le dossier mis à jour pour les notifications et le retour
        VisaDossier savedDossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé après rejet"));

        // Notifications admin-specific (étudiant + agent)
        try {
            User student = savedDossier.getOwner();
            notificationRepository.save(Notification.builder()
                .user(student)
                .type(Notification.NotificationType.DOSSIER_REJECTED)
                .title("Dossier Rejeté")
                .message("Votre dossier " + savedDossier.getDossierNumber() + " a été rejeté par l'administrateur. Raison: " + reason)
                .metadata("{\"dossierId\": \"" + savedDossier.getId() + "\", \"reason\": \"" + reason + "\"}")
                .isRead(false)
                .createdAt(Instant.now())
                .build());

            if (savedDossier.getAssignedAgent() != null) {
                notificationRepository.save(Notification.builder()
                    .user(savedDossier.getAssignedAgent())
                    .type(Notification.NotificationType.AGENT_DOSSIER_REJECTED)
                    .title("Dossier Rejeté")
                    .message("Le dossier " + savedDossier.getDossierNumber() + " de " + student.getFirstName() + " " + student.getLastName() + " a été rejeté par l'administrateur. Raison: " + reason)
                    .metadata("{\"dossierId\": \"" + savedDossier.getId() + "\", \"studentId\": \"" + student.getId() + "\", \"reason\": \"" + reason + "\"}")
                    .isRead(false)
                    .createdAt(Instant.now())
                    .build());
            }
        } catch (Exception e) {
            log.warn("Erreur lors de la création des notifications de rejet: {}", e.getMessage());
        }

        return savedDossier;
    }

    /**
     * Supprime un dossier et tous ses documents associés (Admin uniquement)
     */
    @Transactional
    public void deleteDossier(UUID dossierId) {
        log.debug("AdminService - Tentative de suppression du dossier {}", dossierId);

        // Utiliser le service de dossier existant qui gère déjà la suppression complète
        dossierService.delete(dossierId);

        log.debug("AdminService - Dossier {} supprimé avec succès", dossierId);
    }

    /**
     * Récupère tous les agents
     */
    @Transactional(readOnly = true)
    public List<User> getAllAgents() {
        try {
            List<User> agents = userRepository.findByRolesContaining(RoleName.ROLE_AGENT);
            return agents != null ? agents : List.of();
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des agents", e);
            return List.of(); // Retourner une liste vide plutôt que de lever une exception
        }
    }

    /**
     * Récupère tous les administrateurs
     */
    @Transactional(readOnly = true)
    public List<User> getAllAdmins() {
        try {
            List<User> admins = userRepository.findByRolesContaining(RoleName.ROLE_ADMIN);
            return admins != null ? admins : List.of();
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des administrateurs", e);
            return List.of(); // Retourner une liste vide plutôt que de lever une exception
        }
    }

    /**
     * Récupère les détails d'un agent
     */
    @Transactional(readOnly = true)
    public User getAgentDetails(UUID agentId) {
        log.debug("AdminService - Récupération des détails de l'agent {}", agentId);
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent non trouvé"));
        
        // Vérifier que l'utilisateur est bien un agent
        if (!agent.getRoles().contains(RoleName.ROLE_AGENT)) {
            throw new RuntimeException("L'utilisateur n'est pas un agent");
        }
        
        return agent;
    }

    /**
     * Met à jour les informations d'un agent
     */
    @Transactional
    public void updateAgent(UUID agentId, Map<String, String> updateData) {
        log.debug("AdminService - Mise à jour de l'agent {}", agentId);

        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent non trouvé"));
        
        // Vérifier que l'utilisateur est bien un agent
        if (!agent.getRoles().contains(RoleName.ROLE_AGENT)) {
            throw new RuntimeException("L'utilisateur n'est pas un agent");
        }
        
        // Mettre à jour les champs fournis
        if (updateData.containsKey("firstName")) {
            agent.setFirstName(updateData.get("firstName"));
        }
        if (updateData.containsKey("lastName")) {
            agent.setLastName(updateData.get("lastName"));
        }
        if (updateData.containsKey("email")) {
            // Vérifier que l'email n'est pas déjà utilisé
            String newEmail = updateData.get("email");
            if (!newEmail.equals(agent.getEmail())) {
                if (userRepository.existsByEmail(newEmail)) {
                    throw new RuntimeException("Cet email est déjà utilisé");
                }
                agent.setEmail(newEmail);
            }
        }
        // Note: Le champ phone n'est pas encore implémenté dans l'entité User
        // if (updateData.containsKey("phone")) {
        //     agent.setPhone(updateData.get("phone"));
        // }
        
        // Mettre à jour le timestamp
        agent.setUpdatedAt(java.time.Instant.now());
        
        userRepository.save(agent);
        log.debug("AdminService - Agent {} mis à jour avec succès", agentId);
    }

    /**
     * Supprime un agent et toutes ses données associées
     * 
     * Cette méthode supprime :
     * - Toutes les assignations premium (PremiumAssignment) où l'agent est impliqué
     * - Dissocie tous les dossiers assignés à cet agent (met assignedAgent à null)
     * - Supprime toutes les conversations où l'agent est participant (cela supprime aussi les messages grâce au cascade)
     * - Supprime toutes les notifications liées à l'agent
     * - Supprime l'agent lui-même
     */
    @Transactional
    public void deleteAgent(UUID agentId) {
        log.info("=== DEBUG: AdminService - Tentative de suppression de l'agent {} ===", agentId);

        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent non trouvé"));
        
        // Vérifier que l'utilisateur est bien un agent
        if (!agent.getRoles().contains(RoleName.ROLE_AGENT)) {
            throw new RuntimeException("L'utilisateur n'est pas un agent");
        }
        
        // 1. Supprimer toutes les assignations premium où l'agent est impliqué
        List<it.vistafamiglia.notification.entity.PremiumAssignment> assignments = premiumAssignmentRepository.findByAgent(agent);
        log.info("=== DEBUG: Suppression de {} assignations premium pour l'agent {} ===", assignments.size(), agentId);
        premiumAssignmentRepository.deleteAll(assignments);
        
        // 2. Dissocier tous les dossiers assignés à cet agent (mettre assignedAgent à null)
        List<VisaDossier> assignedDossiers = visaDossierRepository.findByAssignedAgent(agent);
        log.info("=== DEBUG: Dissociation de {} dossiers assignés à l'agent {} ===", assignedDossiers.size(), agentId);
        for (VisaDossier dossier : assignedDossiers) {
            dossier.setAssignedAgent(null);
            visaDossierRepository.save(dossier);
        }
        
        // 3. Supprimer toutes les conversations où l'agent est participant (cela supprimera aussi les messages grâce au cascade)
        List<Conversation> conversations = conversationRepository.findByParticipant(agentId);
        log.info("=== DEBUG: Suppression de {} conversations pour l'agent {} ===", conversations.size(), agentId);
        conversationRepository.deleteAll(conversations);
        
        // 4. Supprimer toutes les notifications liées à l'agent
        List<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(agent);
        log.info("=== DEBUG: Suppression de {} notifications pour l'agent {} ===", notifications.size(), agentId);
        notificationRepository.deleteAll(notifications);
        
        // 5. Supprimer l'agent lui-même
        userService.deleteUser(agentId);
        log.info("=== DEBUG: AdminService - Agent {} supprimé avec succès ===", agentId);
    }

    /**
     * Récupère tous les étudiants disponibles pour assignation
     * Exclut les étudiants qui ont déjà une assignation active
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPremiumStudents() {
        try {
            log.debug("AdminService - Récupération de tous les étudiants");

            // Récupérer tous les étudiants (pas seulement premium)
            List<User> allStudents = userRepository.findByRolesContaining(RoleName.ROLE_ETUDIANT);
            log.debug("AdminService - {} étudiants trouvés au total", allStudents.size());

            if (allStudents == null || allStudents.isEmpty()) {
                log.debug("AdminService - Aucun étudiant trouvé dans le système");
                return List.of();
            }

            // Filtrer les étudiants qui n'ont pas déjà une assignation active
            List<Map<String, Object>> result = allStudents.stream()
                    .filter(student -> {
                        try {
                            boolean hasActiveAssignment = premiumAssignmentRepository.existsActiveByStudent(student);
                            if (hasActiveAssignment) {
                                log.debug("Étudiant {} a déjà une assignation active, exclu", student.getEmail());
                            }
                            return !hasActiveAssignment;
                        } catch (Exception e) {
                            log.warn("Erreur lors de la vérification de l'assignation pour l'étudiant {}: {}", student.getEmail(), e.getMessage());
                            // En cas d'erreur, inclure l'étudiant pour ne pas le perdre
                            return true;
                        }
                    })
                    .map(student -> {
                        try {
                            Map<String, Object> studentMap = new HashMap<>();
                            studentMap.put("id", student.getId());
                            studentMap.put("firstName", student.getFirstName() != null ? student.getFirstName() : "");
                            studentMap.put("lastName", student.getLastName() != null ? student.getLastName() : "");
                            studentMap.put("email", student.getEmail() != null ? student.getEmail() : "");
                            studentMap.put("premiumActive", student.getPremiumActive() != null ? student.getPremiumActive() : false);
                            studentMap.put("createdAt", student.getCreatedAt() != null ? student.getCreatedAt().toString() : null);
                            studentMap.put("updatedAt", student.getUpdatedAt() != null ? student.getUpdatedAt().toString() : null);
                            log.debug("Étudiant ajouté: {} (ID: {}, Premium: {})", student.getEmail(), student.getId(), student.getPremiumActive());
                            return studentMap;
                        } catch (Exception e) {
                            log.warn("Erreur lors de la création du map pour l'étudiant {}: {}", student != null ? student.getEmail() : "null", e.getMessage());
                            return null;
                        }
                    })
                    .filter(map -> map != null)
                    .toList();

            log.debug("AdminService - {} étudiants disponibles pour assignation", result.size());
            return result;
        } catch (Exception e) {
            log.error("Erreur dans getPremiumStudents(): {}", e.getMessage(), e);
            // Retourner une liste vide plutôt que de lever une exception
            return List.of();
        }
    }

    /**
     * Récupère toutes les relations Parent-Enfant avec les informations complètes pour l'administration.
     */
    @Transactional(readOnly = true)
    public List<ParentLinkAdminDto> getAllParentLinksForAdmin() {
        try {
            log.debug("AdminService.getAllParentLinksForAdmin() - Début");
            List<ParentLink> links = parentLinkService.getAll();
            log.debug("Nombre de liens trouvés: {}", links.size());

            if (links.isEmpty()) {
                log.debug("Aucun lien Parent-Enfant trouvé en base de données");
                return List.of();
            }

            List<ParentLinkAdminDto> result = links.stream().map(link -> {
                try {
                    // Initialiser les relations lazy pour éviter les erreurs
                    User parent = link.getParent();
                    User child = link.getChild();

                    // Forcer l'initialisation des propriétés
                    if (parent != null) {
                        log.debug("Parent - ID: {}, Email: {}", parent.getId(), parent.getEmail());
                    }
                    if (child != null) {
                        log.debug("Child - ID: {}, Email: {}", child.getId(), child.getEmail());
                    }
                    
                    return new ParentLinkAdminDto(
                        link.getId(),
                        new ParentLinkAdminDto.ParentInfo(
                            parent != null ? parent.getId() : null,
                            parent != null && parent.getFirstName() != null ? parent.getFirstName() : "",
                            parent != null && parent.getLastName() != null ? parent.getLastName() : "",
                            parent != null && parent.getEmail() != null ? parent.getEmail() : ""
                        ),
                        new ParentLinkAdminDto.ChildInfo(
                            child != null ? child.getId() : null,
                            child != null && child.getFirstName() != null ? child.getFirstName() : "",
                            child != null && child.getLastName() != null ? child.getLastName() : "",
                            child != null && child.getEmail() != null ? child.getEmail() : ""
                        ),
                        link.getStatus(),
                        link.getVerifiedAt()
                    );
                } catch (Exception e) {
                    log.error("Erreur lors du mapping d'un lien (ID: {}): {}", link.getId(), e.getMessage(), e);
                    return null;
                }
            })
            .filter(dto -> dto != null)
            .toList();

            log.debug("Nombre de DTOs créés: {}", result.size());
            return result;
        } catch (Exception e) {
            log.error("Erreur dans getAllParentLinksForAdmin(): {}", e.getMessage(), e);
            return List.of();
        }
    }

    /**
     * Récupère tous les parents
     */
    @Transactional(readOnly = true)
    public List<User> getAllParents() {
        try {
            List<User> parents = userRepository.findByRolesContaining(RoleName.ROLE_PARENT);
            return parents != null ? parents : List.of();
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des parents", e);
            return List.of();
        }
    }

    /**
     * Récupère les détails d'un parent
     */
    @Transactional(readOnly = true)
    public User getParentDetails(UUID parentId) {
        User parent = userRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Parent non trouvé"));
        
        // Vérifier que l'utilisateur est bien un parent
        if (!parent.getRoles().contains(RoleName.ROLE_PARENT)) {
            throw new RuntimeException("L'utilisateur n'est pas un parent");
        }
        
        return parent;
    }

    /**
     * Crée un nouveau parent
     */
    @Transactional
    public User createParent(String email, String password, String firstName, String lastName, String phone) {
        // Vérifier que l'email n'est pas déjà utilisé
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        // Créer l'utilisateur parent
        User parent = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .firstName(firstName)
                .lastName(lastName)
                .roles(Set.of(RoleName.ROLE_PARENT))
                .build();
        
        parent = userRepository.save(parent);

        // Créer le profil parent
        String relationship = "Parent"; // Valeur par défaut
        parentProfileService.createProfile(parent, firstName, lastName, phone, relationship);

        return parent;
    }

    /**
     * Crée un nouveau compte administrateur
     * 
     * Cette méthode permet à un administrateur de créer un autre compte administrateur.
     * L'email est automatiquement vérifié et l'utilisateur est créé avec le rôle ROLE_ADMIN.
     * 
     * @param email Email unique de l'administrateur
     * @param password Mot de passe en clair (sera haché)
     * @param firstName Prénom de l'administrateur
     * @param lastName Nom de famille de l'administrateur
     * @param phone Numéro de téléphone (optionnel)
     * @return L'utilisateur administrateur créé
     * @throws RuntimeException Si l'email est déjà utilisé
     */
    @Transactional
    public User createAdmin(String email, String password, String firstName, String lastName, String phone) {
        // Vérifier que l'email n'est pas déjà utilisé
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        // Créer l'utilisateur administrateur
        User admin = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .firstName(firstName)
                .lastName(lastName)
                .roles(Set.of(RoleName.ROLE_ADMIN))
                .emailVerified(true) // Les admins créés par un autre admin sont automatiquement vérifiés
                .build();
        
        return userRepository.save(admin);
    }

    /**
     * Met à jour les informations d'un parent
     */
    @Transactional
    public void updateParent(UUID parentId, Map<String, String> updateData) {
        User parent = userRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Parent non trouvé"));
        
        // Vérifier que l'utilisateur est bien un parent
        if (!parent.getRoles().contains(RoleName.ROLE_PARENT)) {
            throw new RuntimeException("L'utilisateur n'est pas un parent");
        }
        
        // Mettre à jour les champs fournis
        if (updateData.containsKey("firstName")) {
            parent.setFirstName(updateData.get("firstName"));
        }
        if (updateData.containsKey("lastName")) {
            parent.setLastName(updateData.get("lastName"));
        }
        if (updateData.containsKey("email")) {
            // Vérifier que l'email n'est pas déjà utilisé
            String newEmail = updateData.get("email");
            if (!newEmail.equals(parent.getEmail())) {
                if (userRepository.existsByEmail(newEmail)) {
                    throw new RuntimeException("Cet email est déjà utilisé");
                }
                parent.setEmail(newEmail);
            }
        }
        if (updateData.containsKey("password")) {
            parent.setPasswordHash(passwordEncoder.encode(updateData.get("password")));
        }
        
        // Mettre à jour le timestamp
        parent.setUpdatedAt(java.time.Instant.now());
        
        userRepository.save(parent);
    }

    /**
     * Supprime un parent et toutes ses données associées
     */
    @Transactional
    public void deleteParent(UUID parentId) {
        log.info("=== DEBUG: AdminService - Tentative de suppression du parent {} ===", parentId);

        User parent = userRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Parent non trouvé"));
        
        // Vérifier que l'utilisateur est bien un parent
        if (!parent.getRoles().contains(RoleName.ROLE_PARENT)) {
            throw new RuntimeException("L'utilisateur n'est pas un parent");
        }
        
        // 1. Supprimer tous les liens parent-enfant
        List<ParentLink> parentLinks = parentLinkRepository.findByParent(parent);
        log.info("=== DEBUG: Suppression de {} liens parent-enfant pour le parent {} ===", parentLinks.size(), parentId);
        parentLinkRepository.deleteAll(parentLinks);
        
        // 2. Supprimer le profil parent
        parentProfileRepository.findByUser(parent).ifPresent(profile -> {
            parentProfileRepository.delete(profile);
            log.info("=== DEBUG: Profil parent supprimé pour le parent {} ===", parentId);
        });
        
        // 3. Supprimer toutes les notifications liées au parent
        List<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(parent);
        log.info("=== DEBUG: Suppression de {} notifications pour le parent {} ===", notifications.size(), parentId);
        notificationRepository.deleteAll(notifications);
        
        // 4. Supprimer toutes les conversations où le parent est participant
        List<Conversation> conversations = conversationRepository.findByParticipant(parentId);
        log.info("=== DEBUG: Suppression de {} conversations pour le parent {} ===", conversations.size(), parentId);
        conversationRepository.deleteAll(conversations);
        
        // 5. Supprimer le parent lui-même
        userService.deleteUser(parentId);
        log.info("=== DEBUG: AdminService - Parent {} supprimé avec succès ===", parentId);
    }

    /**
     * Supprime un garant et toutes ses données associées
     */
    @Transactional
    public void deleteGuarantor(UUID guarantorId) {
        log.info("=== DEBUG: AdminService - Tentative de suppression du garant {} ===", guarantorId);

        User guarantor = userRepository.findById(guarantorId)
                .orElseThrow(() -> new RuntimeException("Garant non trouvé"));
        
        // Vérifier que l'utilisateur est bien un garant
        if (!guarantor.getRoles().contains(RoleName.ROLE_GARANT)) {
            throw new RuntimeException("L'utilisateur n'est pas un garant");
        }
        
        // 1. Supprimer toutes les assignations de garant
        List<GuarantAssignment> assignments = guarantAssignmentRepository.findByGuarant(guarantor);
        log.info("=== DEBUG: Suppression de {} assignations pour le garant {} ===", assignments.size(), guarantorId);
        guarantAssignmentRepository.deleteAll(assignments);
        
        // 2. Supprimer toutes les notifications liées au garant
        List<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(guarantor);
        log.info("=== DEBUG: Suppression de {} notifications pour le garant {} ===", notifications.size(), guarantorId);
        notificationRepository.deleteAll(notifications);
        
        // 3. Supprimer toutes les conversations où le garant est participant
        List<Conversation> conversations = conversationRepository.findByParticipant(guarantorId);
        log.info("=== DEBUG: Suppression de {} conversations pour le garant {} ===", conversations.size(), guarantorId);
        conversationRepository.deleteAll(conversations);
        
        // 4. Supprimer le garant lui-même (cela supprimera aussi le rôle ROLE_GARANT)
        userService.deleteUser(guarantorId);
        log.info("=== DEBUG: AdminService - Garant {} supprimé avec succès ===", guarantorId);
    }

    /**
     * Récupère tous les garants
     */
    @Transactional(readOnly = true)
    public List<User> getAllGuarantors() {
        try {
            List<User> guarantors = userRepository.findByRolesContaining(RoleName.ROLE_GARANT);
            return guarantors != null ? guarantors : List.of();
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des garants", e);
            return List.of();
        }
    }

    /**
     * Récupère les garants en attente d'activation
     */
    @Transactional(readOnly = true)
    public List<User> getPendingGuarantors() {
        try {
            List<User> allGuarantors = userRepository.findByRolesContaining(RoleName.ROLE_GARANT);
            return allGuarantors.stream()
                    .filter(guarantor -> guarantor.getAccountActivated() == null || !guarantor.getAccountActivated())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des garants en attente", e);
            return List.of();
        }
    }

    /**
     * Active un compte garant
     */
    @Transactional
    public User activateGuarantor(UUID guarantorId) {
        User guarantor = userRepository.findById(guarantorId)
                .orElseThrow(() -> new RuntimeException("Garant non trouvé"));
        
        // Vérifier que l'utilisateur est bien un garant
        if (!guarantor.getRoles().contains(RoleName.ROLE_GARANT)) {
            throw new RuntimeException("L'utilisateur n'est pas un garant");
        }
        
        // Activer le compte
        guarantor.setAccountActivated(Boolean.TRUE);
        guarantor.setUpdatedAt(java.time.Instant.now());
        
        return userRepository.save(guarantor);
    }
}
