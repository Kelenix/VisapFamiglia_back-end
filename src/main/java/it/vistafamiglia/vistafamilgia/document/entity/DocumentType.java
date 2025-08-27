package it.vistafamiglia.vistafamilgia.document.entity;

/**
 * Énumération des types de documents supportés par le système VisApp Famiglia.
 *
 * <p>Cette énumération définit les catégories de documents que les utilisateurs
 * peuvent uploader dans le cadre de leurs dossiers de visa. Chaque type de document
 * peut avoir des règles de validation, des exigences de format et des processus
 * de vérification spécifiques.</p>
 *
 * <p>Les types de documents sont utilisés pour :
 * <ul>
 *   <li>Catégoriser et organiser les documents par dossier</li>
 *   <li>Appliquer des règles de validation spécifiques au type</li>
 *   <li>Déterminer les processus de vérification appropriés</li>
 *   <li>Faciliter la recherche et le filtrage des documents</li>
 *   <li>Adapter l'interface utilisateur selon le type de document</li>
 * </ul></p>
 *
 * <p><strong>Note :</strong> Cette énumération peut être étendue à l'avenir
 * pour supporter de nouveaux types de documents selon les besoins métier.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see Document
 */
public enum DocumentType {

    /**
     * Certificat de compétence linguistique.
     *
     * <p>Ce type de document représente les certificats officiels attestant
     * du niveau de maîtrise d'une langue étrangère (ex: DELF, DALF, CELI, etc.).
     * Ces documents sont généralement requis pour les demandes de visa étudiant
     * et doivent respecter des standards internationaux.</p>
     *
     * <p>Exemples de formats acceptés : PDF, images numérisées de certificats
     * officiels avec filigranes et signatures.</p>
     */
    LANGUAGE_CERT,

    /**
     * Document d'admission universitaire (RIEPILOGO).
     *
     * <p>Ce type de document représente les confirmations d'admission dans
     * des établissements d'enseignement supérieur italiens. Le RIEPILOGO est
     * un document officiel émis par l'université d'accueil.</p>
     *
     * <p>Ces documents sont essentiels pour les demandes de visa étudiant
     * et doivent être émis par des institutions reconnues par les autorités
     * italiennes.</p>
     */
    ADMISSION_RIEPILOGO,

    /**
     * Certificat linguistique (alias pour compatibilité).
     *
     * <p>Ce type est un alias de LANGUAGE_CERT pour maintenir la compatibilité
     * avec d'anciennes versions du système. Il est recommandé d'utiliser
     * LANGUAGE_CERT pour les nouvelles implémentations.</p>
     *
     * <p><strong>Note :</strong> Ce type pourrait être déprécié dans les
     * futures versions pour simplifier l'énumération.</p>
     */
    LANGUAGE_CERTIFICATE,

    /**
     * Document de support pour la demande de visa.
     *
     * <p>Ce type de document englobe tous les autres documents nécessaires
     * pour appuyer une demande de visa qui ne correspondent pas aux catégories
     * spécifiques définies. Cela peut inclure des justificatifs financiers,
     * des attestations de logement, des lettres de motivation, etc.</p>
     *
     * <p>Ces documents sont soumis aux règles générales de validation
     * et de vérification du système.</p>
     */
    VISA_SUPPORTING_DOC
}
