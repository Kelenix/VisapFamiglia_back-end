package it.vistafamiglia.dossier.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ArchivingScheduler {
    private final DossierService dossierService;

    /** Chaque nuit à 2h00 : archive les dossiers fermés depuis plus de 2 ans. */
    @Scheduled(cron = "0 0 2 * * ?")
    public void autoArchive() {
        log.info("Démarrage de l'archivage automatique...");
        int count = dossierService.archiveOldDossiers();
        log.info("Archivage automatique terminé : {} dossier(s) archivé(s)", count);
    }
}
