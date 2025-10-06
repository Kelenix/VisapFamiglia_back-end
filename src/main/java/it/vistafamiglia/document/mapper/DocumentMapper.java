package it.vistafamiglia.document.mapper;

import it.vistafamiglia.document.dto.DocumentResponse;
import it.vistafamiglia.document.entity.Document;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper pour convertir entre les entités {@link Document} et les DTOs {@link DocumentResponse}.
 *
 * <p>Cette interface utilise MapStruct pour générer automatiquement le code de mapping
 * entre les objets de domaine et les objets de transfert de données. MapStruct génère
 * une implémentation concrète au moment de la compilation, offrant des performances
 * optimales sans réflexion.</p>
 *
 * <p>Le mapper gère les conversions complexes comme la transformation du type de document
 * énuméré en chaîne de caractères pour l'exposition via l'API. Il inclut également
 * une gestion de sécurité en filtrant les informations sensibles comme les chemins
 * de stockage internes et les hashes cryptographiques.</p>
 *
 * <p>Cette approche garantit que seules les informations appropriées sont exposées
 * aux clients de l'API, respectant ainsi les principes de sécurité et de confidentialité.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see Document
 * @see DocumentResponse
 */
@Mapper(componentModel = "spring")
public interface DocumentMapper {

    /**
     * Convertit une entité {@link Document} en DTO {@link DocumentResponse}.
     *
     * <p>Cette méthode mappe les champs publics et sécurisés de l'entité Document
     * vers le DTO DocumentResponse. Le mapping inclut une transformation spéciale
     * pour le type de document, convertissant l'énumération en chaîne de caractères.</p>
     *
     * <p>Le mapping utilise une expression personnalisée pour le champ {@code type} :
     * <ul>
     *   <li>Si le type de document existe, il est converti en chaîne via {@code .name()}</li>
     *   <li>Si le type est {@code null}, la valeur résultante sera également {@code null}</li>
     * </ul></p>
     *
     * <p><strong>Champs mappés :</strong>
     * <ul>
     *   <li><strong>id :</strong> Identifiant unique du document</li>
     *   <li><strong>type :</strong> Type de document converti en chaîne</li>
     *   <li><strong>contentType :</strong> Type MIME du fichier</li>
     *   <li><strong>sizeBytes :</strong> Taille du fichier en octets</li>
     * </ul></p>
     *
     * <p><strong>Champs exclus pour la sécurité :</strong>
     * <ul>
     *   <li>storageKey (chemin de stockage interne)</li>
     *   <li>sha256 (hash cryptographique)</li>
     *   <li>dossier (référence interne)</li>
     *   <li>uploadedBy (informations utilisateur sensibles)</li>
     * </ul></p>
     *
     * @param document L'entité Document à convertir
     * @return Le DTO DocumentResponse correspondant avec les informations publiques
     */
    @Mapping(target = "type", expression = "java(document.getType() != null ? document.getType().name() : null)")
    @Mapping(target = "verificationStatus", expression = "java(getVerificationStatusName(document))")
    @Mapping(target = "originalFilename", source = "originalFilename")
    @Mapping(target = "createdAt", source = "createdAt")
    DocumentResponse toResponse(Document document);
    
    /**
     * Méthode utilitaire pour mapper le statut de vérification avec des logs de débogage
     */
    default String getVerificationStatusName(Document document) {
        System.out.println("=== DEBUG: Mapping verificationStatus pour document ID: " + document.getId() + " ===");
        System.out.println("VerificationStatus object: " + document.getVerificationStatus());
        System.out.println("VerificationStatus class: " + (document.getVerificationStatus() != null ? document.getVerificationStatus().getClass() : "null"));
        
        if (document.getVerificationStatus() != null) {
            String result = document.getVerificationStatus().name();
            System.out.println("VerificationStatus name: " + result);
            return result;
        } else {
            System.out.println("VerificationStatus est null, utilise la valeur par défaut UPLOADED");
            return "UPLOADED"; // Valeur par défaut au lieu de null
        }
    }
}
