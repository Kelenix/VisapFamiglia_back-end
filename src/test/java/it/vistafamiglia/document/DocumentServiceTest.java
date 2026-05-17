package it.vistafamiglia.document;

import it.vistafamiglia.document.entity.Document;
import it.vistafamiglia.document.entity.DocumentAssignment;
import it.vistafamiglia.document.entity.DocumentType;
import it.vistafamiglia.document.repository.DocumentAssignmentRepository;
import it.vistafamiglia.document.repository.DocumentRepository;
import it.vistafamiglia.document.service.DocumentService;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock  DocumentRepository              documentRepository;
    @Mock  DocumentAssignmentRepository    documentAssignmentRepository;
    @InjectMocks DocumentService           service;

    @TempDir Path tempDir;

    private VisaDossier dossier;
    private User        uploader;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "uploadBasePath", tempDir.toString());

        uploader = new User();
        uploader.setId(UUID.randomUUID());
        uploader.setEmail("etudiant@test.com");

        dossier = new VisaDossier();
        dossier.setId(UUID.randomUUID());
        dossier.setOwner(uploader);
    }

    /** Configure les mocks pour un test store() réussi. */
    private void stubForStore() {
        lenient().when(documentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(documentAssignmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    // ─── Magic bytes : PDF valide ───────────────────────────────────────────
    @Test
    void store_validPdf_succeeds() throws IOException {
        stubForStore();
        byte[] pdf = { 0x25, 0x50, 0x44, 0x46, 0x2D, 0x31, 0x2E, 0x34 }; // %PDF-1.4
        var file = new MockMultipartFile("file", "test.pdf", "application/pdf", pdf);

        Document result = service.store(dossier, DocumentType.PASSPORT, file, uploader);

        assertNotNull(result);
        assertEquals("application/pdf", result.getContentType());
        verify(documentRepository, times(1)).save(any());
    }

    // ─── Magic bytes : JPEG valide ──────────────────────────────────────────
    @Test
    void store_validJpeg_succeeds() throws IOException {
        stubForStore();
        byte[] jpeg = { (byte)0xFF, (byte)0xD8, (byte)0xFF, (byte)0xE0, 0x00, 0x10, 0x4A, 0x46 };
        var file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", jpeg);

        Document result = service.store(dossier, DocumentType.PASSPORT, file, uploader);

        assertEquals("image/jpeg", result.getContentType());
    }

    // ─── Type invalide (EXE déguisé) ───────────────────────────────────────
    @Test
    void store_executableDisguisedAsPdf_throws() {
        byte[] exe = { 0x4D, 0x5A, 0x00, 0x00 }; // MZ header (Windows EXE)
        var file = new MockMultipartFile("file", "virus.pdf", "application/pdf", exe);

        assertThrows(IllegalArgumentException.class,
                () -> service.store(dossier, DocumentType.PASSPORT, file, uploader));
        verify(documentRepository, never()).save(any());
    }

    // ─── Fichier trop grand ─────────────────────────────────────────────────
    @Test
    void store_fileTooLarge_throws() {
        byte[] bigFile = new byte[11_000_001]; // > 10 MB
        bigFile[0] = 0x25; bigFile[1] = 0x50; bigFile[2] = 0x44; bigFile[3] = 0x46; // PDF magic
        var file = new MockMultipartFile("file", "big.pdf", "application/pdf", bigFile);

        assertThrows(IllegalArgumentException.class,
                () -> service.store(dossier, DocumentType.PASSPORT, file, uploader));
    }

    // ─── Path Traversal bloqué ──────────────────────────────────────────────
    @Test
    void safeResolve_pathTraversal_throws() {
        // Tenter de sortir du répertoire d'upload
        assertThrows(SecurityException.class, () ->
                invokePrivateSafeResolve("../../etc/passwd"));
    }

    @Test
    void safeResolve_normalPath_succeeds() {
        // Un chemin légal ne doit pas lever d'exception
        assertDoesNotThrow(() -> invokePrivateSafeResolve("dossier-123/uuid-456"));
    }

    // ─── Sanitisation du nom de fichier ────────────────────────────────────
    @Test
    void store_maliciousFilename_sanitized() throws IOException {
        stubForStore();
        byte[] pdf = { 0x25, 0x50, 0x44, 0x46, 0x2D };
        var file = new MockMultipartFile("file",
                "../../../etc/cron.d/evil.pdf", "application/pdf", pdf);

        Document result = service.store(dossier, DocumentType.PASSPORT, file, uploader);

        // Le sanitizer supprime les séparateurs de chemin (/, \) — pas les ".."
        // La protection path traversal est assurée au niveau du storage par safeResolve()
        assertFalse(result.getOriginalFilename().contains("/"),
                "Les slash doivent être supprimés du nom de fichier affiché");
        assertFalse(result.getOriginalFilename().contains("\\"),
                "Les antislash doivent être supprimés du nom de fichier affiché");
    }

    // ─── Lecture sécurisée ──────────────────────────────────────────────────
    @Test
    void readFileBytes_nonExistentFile_throws() {
        Document doc = new Document();
        doc.setFilename("nonexistent/file.pdf");

        assertThrows(Exception.class, () -> service.readFileBytes(doc));
    }

    // Utilitaire pour tester la méthode privée safeResolve
    private Path invokePrivateSafeResolve(String storageKey) {
        try {
            var method = DocumentService.class.getDeclaredMethod("safeResolve", String.class);
            method.setAccessible(true);
            return (Path) method.invoke(service, storageKey);
        } catch (java.lang.reflect.InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof SecurityException se) throw se;
            if (cause instanceof RuntimeException re) throw re;
            throw new RuntimeException(cause);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
