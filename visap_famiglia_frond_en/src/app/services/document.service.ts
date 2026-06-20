import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

export enum DocumentType {
  BIRTH_CERTIFICATE = 'BIRTH_CERTIFICATE',
  LANGUAGE_CERTIFICATE = 'LANGUAGE_CERTIFICATE',
  ADMISSION_RIEPILOGO = 'ADMISSION_RIEPILOGO',
  ACADEMIC_TRANSCRIPT = 'ACADEMIC_TRANSCRIPT',
  BANK_STATEMENTS = 'BANK_STATEMENTS',
  ACCOMMODATION_PROOF = 'ACCOMMODATION_PROOF',
  RESIDENCE_PROOF = 'RESIDENCE_PROOF',
  HEALTH_INSURANCE = 'HEALTH_INSURANCE',
  VISA_SUPPORTING_DOC = 'VISA_SUPPORTING_DOC',
  PASSPORT = 'PASSPORT',
  DIPLOMA = 'DIPLOMA',
  FINANCIAL_PROOF = 'FINANCIAL_PROOF',
  MEDICAL_CERTIFICATE = 'MEDICAL_CERTIFICATE',
  CRIMINAL_RECORD = 'CRIMINAL_RECORD',
  OTHER = 'OTHER'
}

/** Définition d'un type de document requis pour un dossier de visa. */
export interface RequiredDocumentDef {
  type: DocumentType;
  name: string;
  required: boolean;
}

/**
 * Liste de référence des documents requis pour un dossier de visa étudiant.
 * Source unique de vérité utilisée par les pages `documents` et `dossier`.
 */
export const REQUIRED_DOCUMENTS: ReadonlyArray<RequiredDocumentDef> = [
  { type: DocumentType.PASSPORT, name: 'Passeport valide (15 mois + 2 photocopies)', required: true },
  { type: DocumentType.BIRTH_CERTIFICATE, name: 'Acte de naissance légalisé au Minrex', required: true },
  { type: DocumentType.LANGUAGE_CERTIFICATE, name: 'Certificat de langue B2 Italien ou Anglais', required: true },
  { type: DocumentType.ADMISSION_RIEPILOGO, name: 'Lettre de préinscription universitaire (Universitaly)', required: true },
  { type: DocumentType.HEALTH_INSURANCE, name: 'Assurance santé (plafond minimum 30 000 €)', required: true },
  { type: DocumentType.ACCOMMODATION_PROOF, name: 'Déclaration d\'hébergement en Italie (alloggio)', required: true },
  { type: DocumentType.BANK_STATEMENTS, name: 'Justificatifs de capacité économique', required: true },
  { type: DocumentType.DIPLOMA, name: 'BAC et relevé de notes légalisés au Minrex', required: true },
  { type: DocumentType.ACADEMIC_TRANSCRIPT, name: 'Relevés de notes académiques', required: true },
  { type: DocumentType.FINANCIAL_PROOF, name: 'Justificatifs financiers et preuves de ressources', required: true },
  { type: DocumentType.RESIDENCE_PROOF, name: 'Justificatif de domicile en Italie', required: true },
  { type: DocumentType.MEDICAL_CERTIFICATE, name: 'Certificat médical et attestations de santé', required: true },
  { type: DocumentType.CRIMINAL_RECORD, name: 'Casier judiciaire et attestations de bonne conduite', required: true },
  { type: DocumentType.VISA_SUPPORTING_DOC, name: 'Autres documents de support visa', required: true }
] as const;

export interface DocumentResponse {
  id: string;
  type: string;
  contentType: string;
  sizeBytes: number;
  originalFilename: string;
  createdAt: string;
  filename?: string;
  verificationStatus?: string;
  uploadedAt?: string;
  verifiedAt?: string;
  uploadedBy?: {
    id: string;
    email: string;
    firstName: string;
    lastName: string;
  };
  dossier?: {
    id: string;
    dossierNumber: string;
  };
}

export interface DocumentUploadRequest {
  type: string;
  file: File;
}

export interface VerifyDocumentRequest {
  status: string;
  reason?: string;
}

@Injectable({
  providedIn: 'root'
})
export class DocumentService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient, private authService: AuthService) { }

  /**
   * Upload un document pour un dossier
   */
  uploadDocument(dossierId: string, type: string, file: File): Observable<DocumentResponse> {
    const url = `${this.apiUrl}/documents/${dossierId}`;
    const formData = new FormData();
    formData.append('type', type);
    formData.append('file', file);
    const headers = this.authService.getAuthHeaders();
    
    console.log('Upload du document pour le dossier:', dossierId, 'Type:', type, 'Fichier:', file.name);
    console.log('Headers d\'authentification:', headers);
    return this.http.post<DocumentResponse>(url, formData, { headers });
  }

  /**
   * Récupère tous les documents
   */
  getAllDocuments(): Observable<DocumentResponse[]> {
    const url = `${this.apiUrl}/documents`;
    const headers = this.authService.getAuthHeaders();
    console.log('Récupération de tous les documents');
    return this.http.get<DocumentResponse[]>(url, { headers });
  }

  /**
   * Récupère un document par son ID
   */
  getDocumentById(id: string): Observable<DocumentResponse> {
    const url = `${this.apiUrl}/documents/${id}`;
    const headers = this.authService.getAuthHeaders();
    console.log('Récupération du document:', id);
    return this.http.get<DocumentResponse>(url, { headers });
  }

  /**
   * Télécharge un document
   */
  downloadDocument(id: string): Observable<Blob> {
    const url = `${this.apiUrl}/documents/${id}/download`;
    const headers = this.authService.getAuthHeaders();
    console.log('Téléchargement du document:', id);
    return this.http.get(url, { headers, responseType: 'blob' });
  }

  /**
   * Vérifie un document (admin/agent)
   */
  verifyDocument(id: string, request: VerifyDocumentRequest): Observable<DocumentResponse> {
    const url = `${this.apiUrl}/documents/${id}/verify`;
    const headers = this.authService.getAuthHeaders();
    console.log('Vérification du document:', id, request);
    return this.http.post<DocumentResponse>(url, request, { headers });
  }

  /**
   * Met à jour les métadonnées d'un document
   */
  updateDocument(id: string, originalFilename: string, contentType: string): Observable<DocumentResponse> {
    const url = `${this.apiUrl}/documents/${id}`;
    const body = { originalFilename, contentType };
    const headers = this.authService.getAuthHeaders();
    console.log('Mise à jour du document:', id, body);
    return this.http.patch<DocumentResponse>(url, body, { headers });
  }

  /**
   * Supprime un document
   */
  deleteDocument(id: string): Observable<void> {
    const url = `${this.apiUrl}/documents/${id}`;
    const headers = this.authService.getAuthHeaders();
    console.log('Suppression du document:', id);
    return this.http.delete<void>(url, { headers });
  }

  /**
   * Obtient les types de documents disponibles
   */
  getDocumentTypes(): string[] {
    return [
      'BIRTH_CERTIFICATE',
      'LANGUAGE_CERTIFICATE',
      'ADMISSION_RIEPILOGO',
      'ACADEMIC_TRANSCRIPT',
      'BANK_STATEMENTS',
      'ACCOMMODATION_PROOF',
      'RESIDENCE_PROOF',
      'HEALTH_INSURANCE',
      'VISA_SUPPORTING_DOC',
      'PASSPORT',
      'DIPLOMA',
      'FINANCIAL_PROOF',
      'MEDICAL_CERTIFICATE',
      'CRIMINAL_RECORD',
      'OTHER'
    ];
  }

  /**
   * Obtient les statuts de vérification disponibles
   */
  getVerificationStatuses(): string[] {
    return [
      'PENDING',
      'VERIFIED',
      'REJECTED'
    ];
  }

  /**
   * Récupère tous les documents d'un dossier spécifique
   */
  getDocumentsByDossier(dossierId: string): Observable<DocumentResponse[]> {
    const params = new HttpParams().set('dossierId', dossierId.toString());
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DocumentResponse[]>(`${this.apiUrl}/documents`, { params, headers });
  }
}
