package it.vistafamiglia.configuration.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.configuration.entity.SiteConfig;
import it.vistafamiglia.configuration.repository.SiteConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Site Config", description = "Configuration du site (hero, textes)")
public class SiteConfigController {

    private final SiteConfigRepository repo;

    @Value("${app.upload.path:uploads}")
    private String uploadBasePath;

    /**
     * Endpoint d'initialisation CSRF — public, non ignoré par le filtre CSRF.
     * Appelé par Angular au démarrage pour forcer l'émission du cookie XSRF-TOKEN
     * avant toute requête POST/PUT/DELETE. Résout le "Forbidden au premier clic".
     */
    @GetMapping("/api/v1/csrf-init")
    public ResponseEntity<Map<String, String>> csrfInit() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    /** Endpoint public — retourne toutes les configs du hero + social. */
    @GetMapping("/api/v1/reference/site-config/hero")
    @Operation(summary = "Récupérer la configuration hero")
    public ResponseEntity<Map<String, String>> getHeroConfig() {
        Map<String, String> config = new HashMap<>();
        repo.findByKeyStartingWith("hero.").forEach(c -> config.put(c.getKey(), c.getValue()));
        repo.findByKeyStartingWith("social.").forEach(c -> config.put(c.getKey(), c.getValue()));
        return ResponseEntity.ok(config);
    }

    /** Endpoint admin — met à jour une ou plusieurs clés hero ou social. */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/api/v1/admin/site-config/hero")
    @Operation(summary = "Mettre à jour la configuration hero (admin)")
    public ResponseEntity<Map<String, String>> updateHeroConfig(
            @RequestBody Map<String, String> updates) {

        List<SiteConfig> toSave = updates.entrySet().stream()
                .filter(e -> e.getKey().startsWith("hero.") || e.getKey().startsWith("social."))
                .map(e -> repo.findById(e.getKey())
                        .map(existing -> { existing.setValue(e.getValue()); return existing; })
                        .orElse(SiteConfig.builder()
                                .key(e.getKey())
                                .value(e.getValue())
                                .build()))
                .collect(Collectors.toList());

        repo.saveAll(toSave);

        Map<String, String> result = new HashMap<>();
        repo.findByKeyStartingWith("hero.").forEach(c -> result.put(c.getKey(), c.getValue()));
        repo.findByKeyStartingWith("social.").forEach(c -> result.put(c.getKey(), c.getValue()));
        return ResponseEntity.ok(result);
    }

    /** Endpoint public — retourne la configuration du bandeau ticker. */
    @GetMapping("/api/v1/reference/site-config/ticker")
    @Operation(summary = "Récupérer la configuration du ticker")
    public ResponseEntity<Map<String, String>> getTickerConfig() {
        Map<String, String> config = repo.findByKeyStartingWith("ticker.")
                .stream()
                .collect(Collectors.toMap(SiteConfig::getKey, SiteConfig::getValue));
        return ResponseEntity.ok(config);
    }

    /** Endpoint admin — met à jour la configuration du ticker. */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/api/v1/admin/site-config/ticker")
    @Operation(summary = "Mettre à jour la configuration du ticker (admin)")
    public ResponseEntity<Map<String, String>> updateTickerConfig(
            @RequestBody Map<String, String> updates) {

        List<SiteConfig> toSave = updates.entrySet().stream()
                .filter(e -> e.getKey().startsWith("ticker."))
                .map(e -> repo.findById(e.getKey())
                        .map(existing -> { existing.setValue(e.getValue()); return existing; })
                        .orElse(SiteConfig.builder()
                                .key(e.getKey()).value(e.getValue()).build()))
                .collect(Collectors.toList());

        repo.saveAll(toSave);

        Map<String, String> result = repo.findByKeyStartingWith("ticker.")
                .stream()
                .collect(Collectors.toMap(SiteConfig::getKey, SiteConfig::getValue));
        return ResponseEntity.ok(result);
    }

    /** Endpoint public — retourne toutes les configs de la navbar. */
    @GetMapping("/api/v1/reference/site-config/navbar")
    @Operation(summary = "Récupérer la configuration navbar")
    public ResponseEntity<Map<String, String>> getNavbarConfig() {
        Map<String, String> config = repo.findByKeyStartingWith("navbar.")
                .stream()
                .collect(Collectors.toMap(SiteConfig::getKey, SiteConfig::getValue));
        return ResponseEntity.ok(config);
    }

    /** Endpoint admin — met à jour une ou plusieurs clés navbar. */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/api/v1/admin/site-config/navbar")
    @Operation(summary = "Mettre à jour la configuration navbar (admin)")
    public ResponseEntity<Map<String, String>> updateNavbarConfig(
            @RequestBody Map<String, String> updates) {

        List<SiteConfig> toSave = updates.entrySet().stream()
                .filter(e -> e.getKey().startsWith("navbar."))
                .map(e -> repo.findById(e.getKey())
                        .map(existing -> { existing.setValue(e.getValue()); return existing; })
                        .orElse(SiteConfig.builder()
                                .key(e.getKey())
                                .value(e.getValue())
                                .build()))
                .collect(Collectors.toList());

        repo.saveAll(toSave);

        Map<String, String> result = repo.findByKeyStartingWith("navbar.")
                .stream()
                .collect(Collectors.toMap(SiteConfig::getKey, SiteConfig::getValue));
        return ResponseEntity.ok(result);
    }

    /**
     * Upload du logo du site (admin seulement).
     * Accepte PNG, JPG, JPEG, WebP, SVG.
     * Retourne l'URL publique de l'image.
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(value = "/api/v1/admin/site-config/upload-logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Uploader le logo du site (admin)")
    public ResponseEntity<Map<String, String>> uploadLogo(
            @RequestParam("file") MultipartFile file) throws IOException {

        // Validation type par magic bytes
        byte[] bytes = file.getBytes();
        String mimeType = detectImageMime(bytes, file.getOriginalFilename());
        if (mimeType == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Format non supporté. Utilisez PNG, JPG, WebP ou SVG."));
        }

        // Taille max 5 MB
        if (file.getSize() > 5_000_000) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Le fichier dépasse 5 MB."));
        }

        // Créer le répertoire site/
        Path siteDir = Paths.get(uploadBasePath, "site").toAbsolutePath().normalize();
        Files.createDirectories(siteDir);

        // Nom de fichier unique avec extension correcte
        String ext = getExtension(mimeType);
        String filename = "logo-" + UUID.randomUUID() + ext;
        Path target = siteDir.resolve(filename);
        Files.write(target, bytes);

        // Sauvegarder l'URL en base
        String url = "/api/v1/reference/site-image/" + filename;
        SiteConfig config = repo.findById("hero.logo.url")
                .map(c -> { c.setValue(url); return c; })
                .orElse(SiteConfig.builder().key("hero.logo.url").value(url).build());
        repo.save(config);

        log.info("Logo uploadé : {}", target);
        return ResponseEntity.ok(Map.of("url", url));
    }

    /**
     * Endpoint public pour servir les images du site (logo, etc.).
     */
    @GetMapping("/api/v1/reference/site-image/{filename}")
    @Operation(summary = "Accéder à une image du site")
    public ResponseEntity<byte[]> getSiteImage(@PathVariable String filename) throws IOException {
        // Sécurité : pas de path traversal
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return ResponseEntity.badRequest().build();
        }

        Path imagePath = Paths.get(uploadBasePath, "site", filename).toAbsolutePath().normalize();
        Path siteDir   = Paths.get(uploadBasePath, "site").toAbsolutePath().normalize();

        if (!imagePath.startsWith(siteDir) || !Files.exists(imagePath)) {
            return ResponseEntity.notFound().build();
        }

        byte[] bytes = Files.readAllBytes(imagePath);
        String contentType = Files.probeContentType(imagePath);
        if (contentType == null) contentType = "application/octet-stream";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(bytes);
    }

    private String detectImageMime(byte[] bytes, String originalName) {
        if (bytes == null || bytes.length < 4) return null;
        // PNG
        if (bytes[0] == (byte)0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47)
            return "image/png";
        // JPG
        if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF)
            return "image/jpeg";
        // WebP : "RIFF....WEBP"
        if (bytes.length >= 12 && bytes[0]=='R' && bytes[1]=='I' && bytes[2]=='F' && bytes[3]=='F'
                && bytes[8]=='W' && bytes[9]=='E' && bytes[10]=='B' && bytes[11]=='P')
            return "image/webp";
        // SVG (texte XML)
        String head = new String(bytes, 0, Math.min(bytes.length, 200));
        if (head.contains("<svg") || head.contains("<?xml"))
            return "image/svg+xml";
        return null;
    }

    private String getExtension(String mime) {
        return switch (mime) {
            case "image/png"     -> ".png";
            case "image/jpeg"    -> ".jpg";
            case "image/webp"    -> ".webp";
            case "image/svg+xml" -> ".svg";
            default              -> ".img";
        };
    }
}
