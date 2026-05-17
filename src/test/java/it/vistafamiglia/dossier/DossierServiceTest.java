package it.vistafamiglia.dossier;

import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.DossierStatusHistoryRepository;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.document.repository.DocumentRepository;
import it.vistafamiglia.document.service.DocumentService;
import it.vistafamiglia.notification.repository.NotificationRepository;
import it.vistafamiglia.notification.service.NotificationService;
import it.vistafamiglia.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DossierServiceTest {

    @Mock VisaDossierRepository           repo;
    @Mock DocumentRepository              documentRepository;
    @Mock DocumentService                 documentService;
    @Mock NotificationRepository          notificationRepository;
    @Mock NotificationService             notificationService;
    @Mock DossierStatusHistoryRepository  historyRepo;

    @InjectMocks DossierService service;

    private User  owner;
    private VisaDossier dossier;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(UUID.randomUUID());
        owner.setEmail("etudiant@test.com");

        dossier = new VisaDossier();
        dossier.setId(UUID.randomUUID());
        dossier.setOwner(owner);
        dossier.setDossierStatus(DossierStatus.DRAFT);

        // Repo de l'historique : sauvegarder sans retour particulier
        lenient().when(historyRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        // repo.findTopByOrderByDossierNumberDesc() → vide (premier dossier)
        lenient().when(repo.findTopByOrderByDossierNumberDesc()).thenReturn(Optional.empty());
        // repo.save → renvoie le dossier
        lenient().when(repo.save(any(VisaDossier.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    // ─── Création ───────────────────────────────────────────────────────────
    @Test
    void create_newDossier_hasStatusDraft() {
        VisaDossier created = service.create(owner, "Italie", null);

        assertEquals(DossierStatus.DRAFT, created.getDossierStatus());
        assertEquals(owner, created.getOwner());
        assertNotNull(created.getDossierNumber());
        assertTrue(created.getDossierNumber().startsWith("DOS-"));
    }

    // ─── Récupération ───────────────────────────────────────────────────────
    @Test
    void get_existingDossier_returns() {
        when(repo.findById(dossier.getId())).thenReturn(Optional.of(dossier));
        VisaDossier result = service.get(dossier.getId());
        assertEquals(dossier.getId(), result.getId());
    }

    @Test
    void get_nonExistentDossier_throws() {
        when(repo.findById(any())).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> service.get(UUID.randomUUID()));
    }

    // ─── Soumission ─────────────────────────────────────────────────────────
    @Test
    void submit_withDocuments_changesStatus() {
        when(documentService.findByDossierId(dossier.getId()))
                .thenReturn(List.of(new it.vistafamiglia.document.entity.Document()));

        service.submit(dossier);

        assertEquals(DossierStatus.SUBMITTED, dossier.getDossierStatus());
        assertNotNull(dossier.getSubmittedAt());
    }

    @Test
    void submit_withoutDocuments_throws() {
        when(documentService.findByDossierId(dossier.getId())).thenReturn(List.of());

        assertThrows(IllegalStateException.class, () -> service.submit(dossier));
        assertEquals(DossierStatus.DRAFT, dossier.getDossierStatus());
    }

    // ─── Mise en révision ───────────────────────────────────────────────────
    @Test
    void review_dossier_changesStatusToInReview() {
        dossier.setDossierStatus(DossierStatus.SUBMITTED);
        when(repo.findById(dossier.getId())).thenReturn(Optional.of(dossier));
        when(documentService.findByDossierId(any())).thenReturn(List.of());

        service.review(dossier.getId());

        assertEquals(DossierStatus.IN_REVIEW, dossier.getDossierStatus());
    }

    // ─── Approbation ────────────────────────────────────────────────────────
    @Test
    void approve_submittedDossier_changesStatusToApproved() {
        dossier.setDossierStatus(DossierStatus.SUBMITTED);
        when(repo.findById(dossier.getId())).thenReturn(Optional.of(dossier));

        service.approve(dossier.getId());

        assertEquals(DossierStatus.APPROVED, dossier.getDossierStatus());
    }

    @Test
    void approve_draftDossier_throws() {
        dossier.setDossierStatus(DossierStatus.DRAFT);
        when(repo.findById(dossier.getId())).thenReturn(Optional.of(dossier));

        assertThrows(IllegalStateException.class, () -> service.approve(dossier.getId()));
    }

    // ─── Rejet ──────────────────────────────────────────────────────────────
    @Test
    void reject_submittedDossier_storesReason() {
        dossier.setDossierStatus(DossierStatus.SUBMITTED);
        when(repo.findById(dossier.getId())).thenReturn(Optional.of(dossier));

        service.reject(dossier.getId(), "Documents incomplets");

        assertEquals(DossierStatus.REJECTED, dossier.getDossierStatus());
        assertEquals("Documents incomplets", dossier.getRejectionReason());
    }

    // ─── Renouvellement ─────────────────────────────────────────────────────
    @Test
    void renew_rejectedDossier_backsToDraft() {
        dossier.setDossierStatus(DossierStatus.REJECTED);
        dossier.setRejectionReason("Ancien motif");
        when(repo.findById(dossier.getId())).thenReturn(Optional.of(dossier));

        service.renew(dossier.getId());

        assertEquals(DossierStatus.DRAFT, dossier.getDossierStatus());
        assertNull(dossier.getRejectionReason());
    }

    @Test
    void renew_approvedDossier_throws() {
        dossier.setDossierStatus(DossierStatus.APPROVED);
        when(repo.findById(dossier.getId())).thenReturn(Optional.of(dossier));

        assertThrows(IllegalStateException.class, () -> service.renew(dossier.getId()));
    }

    // ─── Historique enregistré ──────────────────────────────────────────────
    @Test
    void create_recordsHistoryEntry() {
        service.create(owner, "France", null);
        verify(historyRepo, times(1)).save(argThat(h ->
                h.getNewStatus() == DossierStatus.DRAFT && h.getOldStatus() == null));
    }

    @Test
    void approve_recordsHistoryEntry() {
        dossier.setDossierStatus(DossierStatus.SUBMITTED);
        when(repo.findById(dossier.getId())).thenReturn(Optional.of(dossier));

        service.approve(dossier.getId());

        verify(historyRepo, times(1)).save(argThat(h ->
                h.getNewStatus() == DossierStatus.APPROVED));
    }
}
