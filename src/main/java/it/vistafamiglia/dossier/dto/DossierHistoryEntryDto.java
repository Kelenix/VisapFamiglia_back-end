package it.vistafamiglia.dossier.dto;

import it.vistafamiglia.dossier.entity.DossierStatusHistory;

import java.time.Instant;
import java.util.UUID;

public record DossierHistoryEntryDto(
        UUID    id,
        String  oldStatus,
        String  newStatus,
        String  changedByName,
        Instant changedAt,
        String  comment
) {
    public static DossierHistoryEntryDto from(DossierStatusHistory h) {
        String changedByName = null;
        if (h.getChangedBy() != null) {
            changedByName = h.getChangedBy().getFirstName() + " " + h.getChangedBy().getLastName();
        }
        return new DossierHistoryEntryDto(
                h.getId(),
                h.getOldStatus() != null ? h.getOldStatus().name() : null,
                h.getNewStatus().name(),
                changedByName,
                h.getChangedAt(),
                h.getComment()
        );
    }
}
