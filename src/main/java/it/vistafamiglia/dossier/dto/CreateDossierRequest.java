package it.vistafamiglia.dossier.dto;

import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.service.DossierService;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO de requête pour la création d'un nouveau dossier de visa.
 *
 * <p>Cette classe encapsule les données nécessaires pour créer un nouveau
 * dossier de visa dans le système VisApp Famiglia. Elle utilise des annotations
 * de validation Jakarta pour garantir l'intégrité des données avant traitement.</p>
 *
 * <p>La création d'un dossier de visa est le point de départ du processus
 * de demande de visa. Une fois créé, le dossier est initialement en statut
 * DRAFT et peut être complété progressivement par l'utilisateur avant
 * d'être soumis pour traitement.</p>
 *
 * <p>Cette classe est utilisée dans le processus de workflow de création
 * des dossiers, permettant aux utilisateurs de commencer leur demande
 * de visa avec les informations de base essentielles.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see VisaDossier
 * @see DossierService#create
 */
@Data
public class CreateDossierRequest {


    /**
     * Pays de destination pour le visa demandé.
     *
     * <p>Ce champ spécifie le pays où l'utilisateur souhaite obtenir un visa.
     * Cette information est fondamentale car elle détermine l'ensemble du
     * processus de demande et les exigences spécifiques.</p>
     *
     * <p>L'impact du pays de destination sur le processus inclut :
     * <ul>
     *   <li><strong>Exigences administratives :</strong> Procédures spécifiques au pays</li>
     *   <li><strong>Types de visa :</strong> Étudiant, travail, tourisme, etc.</li>
     *   <li><strong>Documents requis :</strong> Certificats, justificatifs, traductions</li>
     *   <li><strong>Délais de traitement :</strong> Variables selon le pays</li>
     *   <li><strong>Exigences linguistiques :</strong> Niveau de langue requis</li>
     *   <li><strong>Coûts et frais :</strong> Tarifs spécifiques au pays</li>
     * </ul></p>
     *
     * <p>La validation {@code @NotBlank} garantit qu'une chaîne non vide
     * est fournie, évitant la création de dossiers sans destination définie.</p>
     *
     * <p><strong>Exemples de valeurs :</strong> "Italie", "France", "Espagne",
     * "Allemagne", etc. Le système peut être étendu pour supporter des
     * codes de pays standardisés (ISO 3166-1) à l'avenir.</p>
     */
    @NotBlank
    private String visaCountry;
}
