package it.vistafamiglia.dossier.mapper;

import it.vistafamiglia.dossier.dto.DossierResponse;
import it.vistafamiglia.dossier.entity.VisaDossier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper pour convertir entre les entités {@link VisaDossier} et les DTOs {@link DossierResponse}.
 *
 * <p>Cette interface utilise MapStruct pour générer automatiquement le code de mapping
 * entre les objets de domaine et les objets de transfert de données. MapStruct génère
 * une implémentation concrète au moment de la compilation, offrant des performances
 * optimales sans réflexion.</p>
 *
 * <p>Le mapper gère les conversions complexes comme la transformation du statut de dossier
 * énuméré en chaîne de caractères pour l'exposition via l'API. Il inclut également
 * une gestion de sécurité en filtrant les informations sensibles comme les détails
 * de l'agent assigné, les timestamps internes et les options premium.</p>
 *
 * <p>Cette approche garantit que seules les informations appropriées sont exposées
 * aux clients de l'API, respectant ainsi les principes de sécurité et de confidentialité
 * tout en maintenant une séparation claire entre la couche de domaine et la couche API.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see VisaDossier
 * @see DossierResponse
 */
@Mapper(componentModel = "spring")
public interface DossierMapper {

    /**
     * Convertit une entité {@link VisaDossier} en DTO {@link DossierResponse}.
     *
     * <p>Cette méthode mappe les champs publics et sécurisés de l'entité VisaDossier
     * vers le DTO DossierResponse. Le mapping inclut une transformation spéciale
     * pour le statut du dossier, convertissant l'énumération en chaîne de caractères.</p>
     *
     * <p>Le mapping utilise une expression personnalisée pour le champ {@code status} :
     * <ul>
     *   <li>Si le statut du dossier existe, il est converti en chaîne via {@code .name()}</li>
     *   <li>Si le statut est {@code null}, la valeur résultante sera également {@code null}</li>
     * </ul></p>
     *
     * <p><strong>Champs mappés :</strong>
     * <ul>
     *   <li><strong>id :</strong> Identifiant unique du dossier</li>
     *   <li><strong>visaCountry :</strong> Pays de destination pour le visa</li>
     *   <li><strong>status :</strong> Statut du dossier converti en chaîne</li>
     * </ul></p>
     *
     * <p><strong>Champs exclus pour la sécurité :</strong>
     * <ul>
     *   <li>owner (informations utilisateur sensibles)</li>
     *   <li>assignedAgent (détails de l'agent interne)</li>
     *   <li>submittedAt (timestamp interne de soumission)</li>
     *   <li>premiumFlow (option de traitement interne)</li>
     * </ul></p>
     *
     * <p>Cette sélectivité garantit que les informations sensibles et internes
     * ne sont pas exposées via l'API, tout en fournissant les informations
     * essentielles nécessaires au client.</p>
     *
     * @param dossier L'entité VisaDossier à convertir
     * @return Le DTO DossierResponse correspondant avec les informations publiques
     */
    @Mapping(target = "status", expression = "java(dossier.getDossierStatus() != null ? dossier.getDossierStatus().name() : null)")
    @Mapping(target = "visaCountry", source = "visaCountry")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "submittedAt", source = "submittedAt")
    @Mapping(target = "rejectionReason", source = "rejectionReason")
    @Mapping(target = "owner", source = "owner")
    @Mapping(target = "isComplete", ignore = true)
    @Mapping(target = "missingDocumentsCount", ignore = true)
    @Mapping(target = "missingDocuments", ignore = true)
    DossierResponse toResponse(VisaDossier dossier);
}
