package it.vistafamiglia.document.entity;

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
     * Extrait d'acte de naissance.
     *
     * <p>Ce type de document représente les extraits d'acte de naissance
     * officiels, généralement traduits en italien et légalisés par
     * l'ambassade italienne. Ces documents sont requis pour toutes les
     * demandes de visa étudiant.</p>
     *
     * <p>Les documents doivent être des copies certifiées conformes
     * et traduits par un traducteur assermenté.</p>
     */
    BIRTH_CERTIFICATE,

    /**
     * Relevé de notes académiques.
     *
     * <p>Ce type de document représente les relevés de notes officiels
     * des études précédentes, traduits en italien et légalisés par
     * l'ambassade italienne. Ces documents sont requis pour les
     * demandes de visa étudiant.</p>
     *
     * <p>Les relevés doivent couvrir toutes les années d'études
     * et être émis par l'établissement d'origine.</p>
     */
    ACADEMIC_TRANSCRIPT,

    /**
     * Relevés bancaires et justificatifs financiers.
     *
     * <p>Ce type de document représente les relevés bancaires des
     * 3 derniers mois montrant les ressources financières disponibles
     * pour couvrir les frais d'études et de séjour en Italie.</p>
     *
     * <p>Ces documents sont essentiels pour prouver la capacité
     * financière de l'étudiant et de sa famille.</p>
     */
    BANK_STATEMENTS,

    /**
     * Attestation d'hébergement.
     *
     * <p>Ce type de document représente les contrats de location
     * ou attestations d'hébergement en Italie. Ces documents
     * prouvent que l'étudiant a un logement garanti pendant
     * son séjour d'études.</p>
     *
     * <p>Les attestations doivent être signées par le propriétaire
     * ou l'organisme d'hébergement et inclure les détails du logement.</p>
     */
    ACCOMMODATION_PROOF,

    /**
     * Justificatif de domicile en Italie.
     *
     * <p>Ce type de document représente les justificatifs de domicile
     * ou de résidence en Italie. Ces documents peuvent inclure
     * des contrats de location, des attestations d'hébergement
     * ou des déclarations de domicile.</p>
     *
     * <p>Ces documents sont requis pour prouver la résidence
     * légale en Italie pendant les études.</p>
     */
    RESIDENCE_PROOF,

    /**
     * Attestation d'assurance maladie.
     *
     * <p>Ce type de document représente les attestations d'assurance
     * maladie avec une couverture minimale de 30 000€. Ces documents
     * sont obligatoires pour tous les étudiants étrangers en Italie.</p>
     *
     * <p>L'assurance doit couvrir les frais médicaux, d'hospitalisation
     * et de rapatriement pendant toute la durée du séjour.</p>
     */
    HEALTH_INSURANCE,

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
    VISA_SUPPORTING_DOC,

    /**
     * Passeport valide.
     *
     * <p>Ce type de document représente les passeports en cours de validité
     * avec une durée de validité d'au moins 15 mois. Ces documents sont
     * obligatoires pour toutes les demandes de visa étudiant.</p>
     *
     * <p>Le passeport doit être valide et inclure au moins 2 pages vides
     * pour les visas et tampons d'entrée/sortie.</p>
     */
    PASSPORT,

    /**
     * Diplôme ou certificat de fin d'études.
     *
     * <p>Ce type de document représente les diplômes officiels obtenus
     * dans les établissements d'enseignement précédents. Ces documents
     * doivent être traduits en italien et légalisés par l'ambassade.</p>
     *
     * <p>Les diplômes doivent être émis par des institutions reconnues
     * et couvrir le niveau d'études requis pour la formation en Italie.</p>
     */
    DIPLOMA,

    /**
     * Justificatifs financiers et preuves de ressources.
     *
     * <p>Ce type de document englobe tous les justificatifs financiers
     * démontrant la capacité économique de l'étudiant et de sa famille
     * à couvrir les frais d'études et de séjour en Italie.</p>
     *
     * <p>Cela inclut les relevés bancaires, les attestations de revenus,
     * les lettres de prise en charge et les attestations de bourse.</p>
     */
    FINANCIAL_PROOF,

    /**
     * Certificat médical et attestations de santé.
     *
     * <p>Ce type de document représente les certificats médicaux attestant
     * de l'état de santé de l'étudiant. Ces documents sont requis
     * pour certaines formations et peuvent inclure des examens spécifiques.</p>
     *
     * <p>Les certificats doivent être émis par des médecins agréés
     * et traduits en italien si nécessaire.</p>
     */
    MEDICAL_CERTIFICATE,

    /**
     * Casier judiciaire et attestations de bonne conduite.
     *
     * <p>Ce type de document représente les attestations de casier judiciaire
     * vierge ou les certificats de bonne conduite. Ces documents sont
     * requis pour certaines demandes de visa et formations.</p>
     *
     * <p>Les attestations doivent être récentes (moins de 6 mois)
     * et émaner des autorités compétentes du pays d'origine.</p>
     */
    CRIMINAL_RECORD,

    /**
     * Autres documents non catégorisés.
     *
     * <p>Ce type de document englobe tous les autres documents nécessaires
     * qui ne correspondent pas aux catégories spécifiques définies.
     * Cela peut inclure des lettres de recommandation, des attestations
     * particulières, ou tout autre document requis par les autorités.</p>
     *
     * <p>Ces documents sont soumis aux règles générales de validation
     * et de vérification du système.</p>
     */
    OTHER
}
