import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../services/auth.service';
import { DossierService, DossierResponse } from '../../../services/dossier.service';
import { DocumentService, DocumentResponse, DocumentType } from '../../../services/document.service';
import { StudentNavComponent } from '../../../components/student-nav/student-nav';
import { DialogService } from '../../../services/dialog.service';
import { MessageService } from '../../../services/message.service';

@Component({
  selector: 'app-student-documents',
  standalone: true,
  imports: [CommonModule, FormsModule, StudentNavComponent],
  templateUrl: './documents.html',
  styleUrls: ['./documents.css']
})
export class StudentDocumentsComponent implements OnInit {
  dossier: DossierResponse | null = null;
  documents: DocumentResponse[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  
  // Upload
  selectedFile: File | null = null;
  selectedDocumentType: string = '';
  
  // Types de documents requis
  requiredDocuments = [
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
  ];

  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private authService: AuthService,
    private dossierService: DossierService,
    private documentService: DocumentService,
    private dialogService: DialogService,
    private messageService: MessageService
  ) {}

  ngOnInit() {
    console.log('=== DEBUG: Initialisation du composant documents ===');
    // Attendre un peu pour s'assurer que la route est prête
    setTimeout(() => {
      this.loadDossier();
    }, 100);
  }

  /**
   * Charge les informations du dossier
   */
  loadDossier() {
    console.log('=== DEBUG: Chargement du dossier ===');
    const dossierId = this.route.snapshot.paramMap.get('dossierId');
    console.log('ID du dossier depuis l\'URL:', dossierId);
    console.log('URL complète:', window.location.href);
    console.log('Paramètres de route:', this.route.snapshot.params);
    
    if (!dossierId) {
      this.error = 'ID du dossier non fourni';
      console.log('Erreur: ID du dossier non fourni');
      console.log('Paramètres disponibles:', this.route.snapshot.params);
      return;
    }

    this.isLoading = true;
    this.error = null;
    console.log('Appel de getDossierById avec ID:', parseInt(dossierId));

    this.dossierService.getDossierById(dossierId).subscribe({
      next: (dossier: DossierResponse) => {
        console.log('Dossier chargé avec succès:', dossier);
        this.dossier = dossier;
        this.loadDocuments();
        this.isLoading = false;
      },
      error: (error: any) => {
        this.isLoading = false;
        console.error('Erreur lors du chargement du dossier:', error);
        console.error('Détails de l\'erreur:', error.status, error.message);
        this.error = 'Erreur lors du chargement du dossier';
      }
    });
  }

  /**
   * Charge les documents du dossier
   */
  loadDocuments() {
    if (!this.dossier) return;

    this.documentService.getDocumentsByDossier(this.dossier.id).subscribe({
      next: (documents) => {
        console.log('Documents chargés:', documents);
        // Debug: Vérifier le statut de chaque document
        documents.forEach((doc, index) => {
          console.log(`Document ${index}:`, {
            id: doc.id,
            type: doc.type,
            verificationStatus: doc.verificationStatus,
            originalFilename: doc.originalFilename
          });
        });
        this.documents = documents;
        this.updateProgress();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des documents:', error);
        this.error = 'Erreur lors du chargement des documents';
      }
    });
  }

  /**
   * Retourne à la liste des dossiers
   */
  goBack() {
    this.router.navigate(['/student/dossier']);
  }

  /**
   * Met à jour la progression
   */
  updateProgress() {
    console.log('=== DEBUG: Mise à jour de la progression ===');
    console.log('Documents actuels:', this.documents.length);
    console.log('Documents requis:', this.requiredDocuments.filter(doc => doc.required).length);
  }

  /**
   * Calcule le pourcentage de progression
   */
  getProgressPercentage(): number {
    const requiredCount = this.requiredDocuments.filter(doc => doc.required).length;
    const uploadedCount = this.documents.length;
    const percentage = requiredCount > 0 ? Math.round((uploadedCount / requiredCount) * 100) : 0;
    console.log('Progression calculée:', percentage + '%');
    return percentage;
  }

  /**
   * Retourne le nombre de documents uploadés
   */
  getUploadedCount(): number {
    return this.documents.length;
  }

  /**
   * Retourne le nombre de documents requis
   */
  getRequiredCount(): number {
    return this.requiredDocuments.filter(doc => doc.required).length;
  }

  /**
   * Retourne la classe CSS du statut du dossier
   */
  getStatusClass(status: string | undefined): string {
    if (!status) return '';
    return `status-${status.toLowerCase()}`;
  }

  /**
   * Retourne le libellé du statut du dossier
   */
  getStatusLabel(status: string | undefined): string {
    if (!status) return '';
    const labels: { [key: string]: string } = {
      'DRAFT': 'Brouillon',
      'SUBMITTED': 'Soumis',
      'APPROVED': 'Approuvé',
      'REJECTED': 'Rejeté'
    };
    return labels[status] || status;
  }

  /**
   * Retourne la classe CSS du statut du document
   */
  getDocumentStatusClass(status: string | undefined): string {
    if (!status) return '';
    return `status-${status.toLowerCase()}`;
  }

  /**
   * Retourne le libellé du statut du document
   */
  getDocumentStatusLabel(status: string | undefined): string {
    console.log('getDocumentStatusLabel appelé avec status:', status, 'type:', typeof status);
    if (!status) {
      console.log('Status est null/undefined, retourne Inconnu');
      return 'Inconnu';
    }
    const labels: { [key: string]: string } = {
      'UPLOADED': 'En attente',
      'VERIFIED': 'Vérifié',
      'REJECTED': 'Rejeté'
    };
    const result = labels[status] || status;
    console.log('Status mappé:', status, '->', result);
    return result;
  }

  /**
   * Retourne le libellé du type de document
   */
  getDocumentTypeLabel(type: string | undefined): string {
    if (!type) return '';
    const doc = this.requiredDocuments.find(d => d.type === type);
    return doc ? doc.name : type;
  }

  /**
   * Formate la taille du fichier
   */
  formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 B';
    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }

  /**
   * Formate la date
   */
  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  /**
   * Gère la sélection d'un fichier
   */
  onFileSelected(event: any) {
    console.log('=== DEBUG: Sélection de fichier ===');
    console.log('Event:', event);
    console.log('Event target:', event.target);
    console.log('Files:', event.target.files);
    
    const file = event.target.files[0];
    console.log('Fichier sélectionné:', file);
    
    if (file) {
      console.log('Nom du fichier:', file.name);
      console.log('Taille du fichier:', file.size);
      console.log('Type du fichier:', file.type);
      
      // Vérifier la taille (max 1MB)
      if (file.size > 1024 * 1024) {
        this.error = 'Le fichier ne doit pas dépasser 1 MB';
        console.log('Erreur: Fichier trop volumineux');
        return;
      }
      
      // Vérifier le type
      const allowedTypes = ['application/pdf', 'image/jpeg', 'image/png'];
      if (!allowedTypes.includes(file.type)) {
        this.error = 'Seuls les fichiers PDF, JPEG et PNG sont acceptés';
        console.log('Erreur: Type de fichier non autorisé');
        return;
      }
      
      this.selectedFile = file;
      this.error = null;
      console.log('Fichier assigné avec succès:', this.selectedFile);
    } else {
      console.log('Aucun fichier sélectionné');
      this.selectedFile = null;
    }
  }

  /**
   * Upload un document
   */
  uploadDocument() {
    console.log('=== DEBUG: Upload de document ===');
    console.log('selectedFile:', this.selectedFile);
    console.log('selectedDocumentType:', this.selectedDocumentType);
    console.log('dossier:', this.dossier);
    
    if (!this.selectedFile || !this.selectedDocumentType) {
      this.error = 'Veuillez sélectionner un fichier et un type de document';
      console.log('Erreur: Fichier ou type de document manquant');
      return;
    }
    
    if (!this.dossier) {
      console.log('Dossier non chargé, tentative de rechargement...');
      this.loadDossier();
      this.error = 'Dossier en cours de chargement. Veuillez réessayer dans quelques secondes.';
      return;
    }

    this.isLoading = true;
    this.error = null;

    this.documentService.uploadDocument(this.dossier.id, this.selectedDocumentType, this.selectedFile).subscribe({
      next: (response) => {
        console.log('Document uploadé avec succès:', response);
        this.success = 'Document uploadé avec succès';
        this.selectedFile = null;
        this.selectedDocumentType = '';
        this.loadDocuments(); // Cela va automatiquement mettre à jour la progression
        this.isLoading = false;
        
        // Masquer le message de succès après 3 secondes
        setTimeout(() => {
          this.success = null;
        }, 3000);
      },
      error: (error) => {
        this.isLoading = false;
        console.error('Erreur lors de l\'upload:', error);
        this.error = 'Erreur lors de l\'upload du document';
      }
    });
  }

  /**
   * Télécharge un document
   */
  downloadDocument(document: DocumentResponse) {
    this.documentService.downloadDocument(document.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = window.document.createElement('a');
        link.href = url;
        link.download = document.originalFilename || document.filename || 'document';
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: (error) => {
        console.error('Erreur lors du téléchargement:', error);
        this.error = 'Erreur lors du téléchargement du document';
      }
    });
  }

  /**
   * Modifie un document
   */
  editDocument(document: DocumentResponse) {
    // Pour l'instant, on redirige vers l'upload avec le type pré-sélectionné
    this.selectedDocumentType = document.type;
    // Scroll vers le formulaire d'upload
    const uploadSection = window.document.querySelector('.upload-section');
    if (uploadSection) {
      uploadSection.scrollIntoView({ behavior: 'smooth' });
    }
  }

  /**
   * Supprime un document
   */
  deleteDocument(document: DocumentResponse) {
    this.dialogService.showDocumentDeletionConfirm(document.type).then(result => {
      if (result.confirmed) {
        this.documentService.deleteDocument(document.id).subscribe({
          next: () => {
            console.log('Document supprimé avec succès');
            this.success = this.messageService.getDocumentDeletionMessage(document.type);
            this.loadDocuments(); // Cela va automatiquement mettre à jour la progression
            
            // Masquer le message de succès après 3 secondes
            setTimeout(() => {
              this.success = null;
            }, 3000);
          },
          error: (error) => {
            console.error('Erreur lors de la suppression:', error);
            this.error = 'Erreur lors de la suppression du document';
          }
        });
      }
    });
  }
}