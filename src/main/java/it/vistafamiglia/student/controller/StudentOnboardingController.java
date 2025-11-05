package it.vistafamiglia.student.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.student.entity.StudentOnboarding;
import it.vistafamiglia.student.service.OnboardingStats;
import it.vistafamiglia.student.service.StudentOnboardingService;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.service.UserService;
import it.vistafamiglia.securite.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Contrôleur pour la gestion du processus d'onboarding des étudiants
 *
 * <p>Ce contrôleur gère les étapes d'onboarding des étudiants,
 * en particulier la soumission et la validation du diplôme de langue B2.</p>
 */
@RestController
@RequestMapping("/api/student/onboarding")
@RequiredArgsConstructor
@Tag(name = "Student Onboarding", description = "Gestion du processus d'onboarding des étudiants")
public class StudentOnboardingController {

    private final StudentOnboardingService onboardingService;
    private final UserService userService;
    private final JwtService jwtService;

    /**
     * Initialise le processus d'onboarding pour un étudiant existant
     *
     * @param user L'utilisateur connecté
     * @return Le statut d'onboarding initialisé
     */

    @PostMapping("/initialize")
    @Operation(summary = "Initialiser l'onboarding", description = "Initialise le processus d'onboarding pour un étudiant existant")
    public ResponseEntity<Map<String, Object>> initializeOnboarding(@AuthenticationPrincipal User user) {
        // Vérification de sécurité
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Non authentifié"));
        }
        
        // Vérifie que l'utilisateur est un étudiant
        boolean isStudent = user.getRoles() != null && 
            user.getRoles().stream().anyMatch(role -> role.name().equals("ROLE_ETUDIANT"));
        
        if (!isStudent) {
            return ResponseEntity.status(403).body(Map.of("error", "Accès refusé. Rôle étudiant requis."));
        }
        StudentOnboarding onboarding = onboardingService.initializeOnboarding(user);
        String message = onboardingService.getOnboardingStatusMessage(user.getId());
        boolean canAccessDashboard = onboardingService.canAccessFullDashboard(user.getId());
        boolean isBlocked = onboardingService.isBlockedWaitingForB2Certificate(user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("currentStep", onboarding.getCurrentStep());
        response.put("stepDescription", onboarding.getCurrentStep().getDescription());
        response.put("b2CertificateProvided", onboarding.getB2CertificateProvided());
        response.put("b2CertificateValidated", onboarding.getB2CertificateValidated());
        response.put("canAccessDashboard", canAccessDashboard);
        response.put("isBlocked", isBlocked);
        response.put("message", message);
        response.put("submittedAt", onboarding.getB2CertificateSubmittedAt());
        response.put("validatedAt", onboarding.getB2CertificateValidatedAt());
        
        // Ajoute les détails du diplôme B2 si fourni
        if (Boolean.TRUE.equals(onboarding.getB2CertificateProvided())) {
            response.put("b2CertificateType", onboarding.getB2CertificateType());
            response.put("b2CertificateScore", onboarding.getB2CertificateScore());
            response.put("b2CertificateFilename", onboarding.getB2CertificateFilename());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Récupère le statut d'onboarding de l'étudiant connecté
     *
     * @param user L'utilisateur connecté
     * @return Le statut d'onboarding
     */
    @GetMapping("/status")
    @Operation(summary = "Statut d'onboarding", description = "Récupère le statut d'onboarding de l'étudiant connecté")
    public ResponseEntity<Map<String, Object>> getOnboardingStatus(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        // Vérification manuelle du token JWT
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(Map.of("error", "Token d'authentification manquant"));
        }
        
        String token = authHeader.substring(7);
        String email;
        try {
            email = jwtService.extraitUsername(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Token invalide"));
        }
        
        // Charge l'utilisateur depuis la base de données
        UserDetails userDetails = userService.loadUserByUsername(email);
        if (userDetails == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Utilisateur non trouvé"));
        }
        
        // Converti UserDetails en User
        User user = (User) userDetails;
        
        // Vérifier que l'utilisateur est un étudiant
        boolean isStudent = user.getRoles() != null && 
            user.getRoles().stream().anyMatch(role -> role.name().equals("ROLE_ETUDIANT"));
        
        if (!isStudent) {
            return ResponseEntity.status(403).body(Map.of("error", "Accès refusé. Rôle étudiant requis."));
        }
        
        // Logs de débogage
        System.out.println("=== DEBUG ONBOARDING STATUS ===");
        System.out.println("User ID: " + user.getId());
        System.out.println("User Email: " + user.getEmail());
        System.out.println("User Roles: " + user.getRoles());
        System.out.println("===============================");
        
        // Crée l'onboarding s'il n'existe pas
        StudentOnboarding onboarding;
        try {
            onboarding = onboardingService.getOnboardingStatus(user.getId());
            System.out.println("Onboarding existant trouvé pour l'utilisateur " + user.getId());
        } catch (Exception e) {
            System.out.println("Onboarding n'existe pas pour l'utilisateur " + user.getId() + ", création...");
            // Si l'onboarding n'existe pas, le créer
            onboarding = onboardingService.initializeOnboarding(user);
            System.out.println("Onboarding créé avec succès pour l'utilisateur " + user.getId());
        }
        
        String message;
        boolean canAccessDashboard;
        boolean isBlocked;
        
        try {
            message = onboardingService.getOnboardingStatusMessage(user.getId());
            canAccessDashboard = onboardingService.canAccessFullDashboard(user.getId());
            isBlocked = onboardingService.isBlockedWaitingForB2Certificate(user.getId());
        } catch (Exception e) {
            System.out.println("Erreur lors de la récupération des informations d'onboarding: " + e.getMessage());
            e.printStackTrace(); // Log complet de l'erreur
            // Valeurs par défaut en cas d'erreur
            message = "Soumettez votre diplôme B2 pour continuer";
            canAccessDashboard = false;
            isBlocked = true;
        }

        Map<String, Object> response = new HashMap<>();
        response.put("currentStep", onboarding.getCurrentStep());
        response.put("stepDescription", onboarding.getCurrentStep().getDescription());
        response.put("b2CertificateProvided", onboarding.getB2CertificateProvided());
        response.put("b2CertificateValidated", onboarding.getB2CertificateValidated());
        response.put("canAccessDashboard", canAccessDashboard);
        response.put("isBlocked", isBlocked);
        response.put("message", message);
        response.put("submittedAt", onboarding.getB2CertificateSubmittedAt());
        response.put("validatedAt", onboarding.getB2CertificateValidatedAt());
        
        // Ajoute les détails du diplôme B2 si fourni
        if (Boolean.TRUE.equals(onboarding.getB2CertificateProvided())) {
            response.put("b2CertificateType", onboarding.getB2CertificateType());
            response.put("b2CertificateScore", onboarding.getB2CertificateScore());
            response.put("b2CertificateFilename", onboarding.getB2CertificateFilename());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Soumet un diplôme de langue B2 avec upload du fichier
     *
     * @param user L'utilisateur connecté
     * @param certificateType Le type de certificat
     * @param score Le score obtenu (optionnel)
     * @param file Le fichier du certificat
     * @return Le statut d'onboarding mis à jour
     */
    @PostMapping(value = "/submit-b2-certificate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Soumettre un diplôme B2", description = "Soumet un diplôme de langue B2 avec fichier pour validation")
    public ResponseEntity<Map<String, Object>> submitB2Certificate(
            @AuthenticationPrincipal User user,
            @RequestParam("certificateType") String certificateType,
            @RequestParam(value = "score", required = false) String score,
            @RequestParam("file") MultipartFile file) throws IOException {

        // Valider le fichier
        if (file == null || file.isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Le fichier du certificat est requis");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        // Valider le type de fichier
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("application/pdf") || 
            contentType.equals("image/jpeg") || contentType.equals("image/png"))) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Type de fichier non supporté. Formats acceptés: PDF, JPEG, PNG");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        // Valider la taille (max 5 MB)
        if (file.getSize() > 5 * 1024 * 1024) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Le fichier dépasse la taille maximale de 5 MB");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        // Stocker le fichier
        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "certificate";
        String extension = "";
        int lastDot = originalFilename.lastIndexOf('.');
        if (lastDot > 0) {
            extension = originalFilename.substring(lastDot);
        }

        // Créer le répertoire pour l'utilisateur
        Path uploadDir = Path.of("uploads", "b2-certificates", user.getId().toString());
        Files.createDirectories(uploadDir);

        // Générer un nom de fichier unique pour le stockage
        String uniqueFilename = UUID.randomUUID().toString() + extension;
        Path filePath = uploadDir.resolve(uniqueFilename);
        Files.write(filePath, file.getBytes());

        // Stocker le nom original pour l'affichage (format: "nom_original|nom_unique")
        String filenameForStorage = originalFilename + "|" + uniqueFilename;

        // Soumettre les métadonnées avec le nom original et le nom de fichier stocké
        StudentOnboarding onboarding = onboardingService.submitB2Certificate(
                user.getId(),
                filenameForStorage, // Stocker à la fois le nom original et le nom unique
                certificateType,
                score
        );

        String message = onboardingService.getOnboardingStatusMessage(user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("currentStep", onboarding.getCurrentStep());
        response.put("stepDescription", onboarding.getCurrentStep().getDescription());
        response.put("message", message);
        response.put("submittedAt", onboarding.getB2CertificateSubmittedAt());

        return ResponseEntity.ok(response);
    }

    /**
     * Vérifie si l'étudiant peut accéder au dashboard complet
     *
     * @param user L'utilisateur connecté
     * @return Le statut d'accès au dashboard
     */
    @GetMapping("/dashboard-access")
    @Operation(summary = "Accès au dashboard", description = "Vérifie si l'étudiant peut accéder au dashboard complet")
    public ResponseEntity<Map<String, Object>> checkDashboardAccess(@AuthenticationPrincipal User user) {
        boolean canAccess = onboardingService.canAccessFullDashboard(user.getId());
        boolean isBlocked = onboardingService.isBlockedWaitingForB2Certificate(user.getId());
        String message = onboardingService.getOnboardingStatusMessage(user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("canAccessDashboard", canAccess);
        response.put("isBlocked", isBlocked);
        response.put("message", message);

        return ResponseEntity.ok(response);
    }

    /**
     * Récupère les statistiques d'onboarding (pour les administrateurs)
     *
     * @return Les statistiques d'onboarding
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Statistiques d'onboarding", description = "Récupère les statistiques d'onboarding (admin seulement)")
    public ResponseEntity<OnboardingStats> getOnboardingStats() {
        return ResponseEntity.ok(onboardingService.getOnboardingStats());
    }

    /**
     * Récupère la liste de tous les étudiants avec leur statut d'onboarding (pour les administrateurs)
     *
     * @return La liste des étudiants avec leur statut d'onboarding
     */
    @GetMapping("/admin/students")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Liste des étudiants", description = "Récupère la liste de tous les étudiants avec leur statut d'onboarding (admin seulement)")
    public ResponseEntity<List<Map<String, Object>>> getAllStudentsWithOnboardingStatus() {
        try {
            List<Map<String, Object>> students = onboardingService.getAllStudentsWithOnboardingStatus();
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Erreur lors du chargement des étudiants: " + e.getMessage());
            return ResponseEntity.status(500).body(List.of(error));
        }
    }

    /**
     * Récupère les détails d'un étudiant spécifique (pour les administrateurs)
     *
     * @param userId L'ID de l'utilisateur
     * @return Les détails de l'étudiant avec son statut d'onboarding
     */
    @GetMapping("/admin/students/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Détails d'un étudiant", description = "Récupère les détails d'un étudiant spécifique (admin seulement)")
    public ResponseEntity<Map<String, Object>> getStudentDetails(@PathVariable Long userId) {
        Map<String, Object> studentDetails = onboardingService.getStudentDetails(userId);
        return ResponseEntity.ok(studentDetails);
    }

    /**
     * Rejette un diplôme B2 (pour les administrateurs)
     *
     * @param userId L'ID de l'utilisateur
     * @param request Les notes de rejet
     * @return Le statut d'onboarding mis à jour
     */
    @PostMapping("/admin/reject-b2-certificate/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Rejeter un diplôme B2", description = "Rejette un diplôme de langue B2 (admin seulement)")
    public ResponseEntity<Map<String, Object>> rejectB2Certificate(
            @PathVariable Long userId,
            @RequestBody ValidationRequest request) {

        StudentOnboarding onboarding = onboardingService.rejectB2Certificate(
                userId,
                request.getNotes()
        );

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("currentStep", onboarding.getCurrentStep());
        response.put("stepDescription", onboarding.getCurrentStep().getDescription());
        response.put("rejectedAt", onboarding.getB2CertificateValidatedAt());
        response.put("rejectionNotes", onboarding.getValidationNotes());

        return ResponseEntity.ok(response);
    }

    /**
     * Télécharge le certificat B2 d'un étudiant (pour les administrateurs)
     *
     * @param userId L'ID de l'étudiant
     * @return Le fichier du certificat B2
     * @throws IOException en cas d'erreur lors de la lecture du fichier
     */
    @GetMapping("/admin/download-b2-certificate/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Télécharger le certificat B2", description = "Télécharge le fichier du certificat B2 d'un étudiant (admin seulement)")
    public ResponseEntity<byte[]> downloadB2Certificate(@PathVariable Long userId) throws IOException {
        // Récupérer les détails de l'étudiant
        Map<String, Object> studentDetails = onboardingService.getStudentDetails(userId);
        
        String filename = (String) studentDetails.get("b2CertificateFilename");
        if (filename == null || filename.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        // Extraire le nom de fichier unique (format: "nom_original|nom_unique" ou juste "nom_unique")
        String uniqueFilename = filename;
        String originalFilename = filename;
        if (filename.contains("|")) {
            String[] parts = filename.split("\\|", 2);
            originalFilename = parts[0];
            uniqueFilename = parts[1];
        }
        
        // Chercher le fichier dans uploads/b2-certificates/{userId}/{uniqueFilename}
        Path filePath = Path.of("uploads", "b2-certificates", userId.toString(), uniqueFilename);
        
        // Si le fichier n'existe pas, chercher dans d'autres emplacements (pour compatibilité)
        if (!Files.exists(filePath)) {
            Path userPath = Path.of("uploads", userId.toString(), uniqueFilename);
            if (Files.exists(userPath)) {
                filePath = userPath;
            } else {
                Path directPath = Path.of("uploads", uniqueFilename);
                if (Files.exists(directPath)) {
                    filePath = directPath;
                } else {
                    return ResponseEntity.notFound().build();
                }
            }
        }
        
        byte[] bytes = Files.readAllBytes(filePath);
        
        // Déterminer le type MIME basé sur l'extension du nom original
        String contentType = "application/octet-stream";
        String lowerOriginalFilename = originalFilename.toLowerCase();
        if (lowerOriginalFilename.endsWith(".pdf")) {
            contentType = "application/pdf";
        } else if (lowerOriginalFilename.endsWith(".jpg") || lowerOriginalFilename.endsWith(".jpeg")) {
            contentType = "image/jpeg";
        } else if (lowerOriginalFilename.endsWith(".png")) {
            contentType = "image/png";
        }
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + originalFilename + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(bytes);
    }

    /**
     * Valide un diplôme B2 (pour les administrateurs)
     *
     * @param userId L'ID de l'utilisateur
     * @param request Les notes de validation
     * @return Le statut d'onboarding mis à jour
     */
    @PostMapping("/validate-b2-certificate/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Valider un diplôme B2", description = "Valide un diplôme de langue B2 (admin seulement)")
    public ResponseEntity<Map<String, Object>> validateB2Certificate(
            @PathVariable Long userId,
            @RequestBody ValidationRequest request) {

        try {
            System.out.println("=== DEBUG: Validation B2 Certificate ===");
            System.out.println("User ID: " + userId);
            System.out.println("Notes: " + request.getNotes());
            System.out.println("================================");

            // Récupérer l'utilisateur cible par son ID
            User targetUser = userService.getUserById(userId);
            if (targetUser == null) {
                throw new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId);
            }
            System.out.println("Utilisateur trouvé: " + targetUser.getFirstName() + " " + targetUser.getLastName());
            
            // Créer l'onboarding s'il n'existe pas
            StudentOnboarding onboarding;
            try {
                onboarding = onboardingService.getOnboardingStatus(userId);
                System.out.println("Onboarding existant trouvé");
            } catch (Exception e) {
                System.out.println("Onboarding n'existe pas, création automatique...");
                onboarding = onboardingService.initializeOnboarding(targetUser);
                System.out.println("Onboarding créé avec succès");
            }

            onboarding = onboardingService.validateB2Certificate(
                    userId,
                    request.getNotes()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("currentStep", onboarding.getCurrentStep());
            response.put("stepDescription", onboarding.getCurrentStep().getDescription());
            response.put("validatedAt", onboarding.getB2CertificateValidatedAt());
            response.put("validationNotes", onboarding.getValidationNotes());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la validation ===");
            System.out.println("Erreur: " + e.getMessage());
            e.printStackTrace();
            System.out.println("================================");
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Erreur lors de la validation: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * DTO pour la soumission d'un diplôme B2
     */

    /**
     *

    public static class B2CertificateRequest {
        private String filename;
        private String certificateType;
        private String score;

        // Getters et setters
        public String getFilename() { return filename; }
        public void setFilename(String filename) { this.filename = filename; }
        public String getCertificateType() { return certificateType; }
        public void setCertificateType(String certificateType) { this.certificateType = certificateType; }
        public String getScore() { return score; }
        public void setScore(String score) { this.score = score; }
    }
*/


    /**
     * Endpoint de debug pour vérifier l'utilisateur actuel
     */
    @GetMapping("/admin/debug/user")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Debug utilisateur", description = "Debug pour vérifier l'utilisateur actuel")
    public ResponseEntity<Map<String, Object>> debugCurrentUser(@AuthenticationPrincipal User user) {
        Map<String, Object> debug = new HashMap<>();
        debug.put("userId", user.getId());
        debug.put("email", user.getEmail());
        debug.put("firstName", user.getFirstName());
        debug.put("lastName", user.getLastName());
        debug.put("roles", user.getRoles());
        debug.put("passwordHash", user.getPasswordHash().substring(0, 10) + "...");
        return ResponseEntity.ok(debug);
    }

    /**
     * DTO pour la validation d'un diplôme B2
     */
    public static class ValidationRequest {
        private String notes;

        // Getters et setters
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}

