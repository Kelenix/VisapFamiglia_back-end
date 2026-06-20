import { Component, OnInit, AfterViewInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, NavigationEnd } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../../services/auth.service';
import { DossierService, DossierResponse, CreateDossierRequest } from '../../../services/dossier.service';
import { environment } from '../../../../environments/environment';
import { DocumentService, DocumentType, REQUIRED_DOCUMENTS } from '../../../services/document.service';
import { MessageService } from '../../../services/message.service';
import { DialogService } from '../../../services/dialog.service';
import { ReferenceDataService } from '../../../services/reference-data.service';
import { StudentNavComponent } from '../../../components/student-nav/student-nav';
import { DossierTimelineComponent } from '../../../components/dossier-timeline/dossier-timeline';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-student-dossier',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, StudentNavComponent, DossierTimelineComponent],
  templateUrl: './dossier.html',
  styleUrls: ['./dossier.css']
})
export class StudentDossierComponent implements OnInit, AfterViewInit {
  dossiers: DossierResponse[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  
  // Formulaire de création
  newDossier: CreateDossierRequest = {
    visaCountry: ''
  };
  showCreateForm = false;
  
  // Workflow intégré : Dossier + Documents
  currentDossier: DossierResponse | null = null;
  // Types de documents requis — source unique : REQUIRED_DOCUMENTS dans document.service.ts
  requiredDocuments = REQUIRED_DOCUMENTS;

  // Données de référence
  countries: any[] = [];
  referenceDataLoaded = false;

  // Cache pour les informations de progression des dossiers
  private dossierProgressCache: Map<string, any> = new Map();
  
  // Statut premium de l'étudiant (activé par l'admin)
  isPremium = false;

  // Demandes de contact de l'étudiant (statut par dossier)
  contactStatusMap: Map<string, { status: string; agentName?: string }> = new Map();

  // État pour l'affichage des documents manquants
  showAllMissingDocuments: Map<string, boolean> = new Map();
  
  // Mapping des types de documents vers leurs noms localisés
  documentTypeNames: { [key: string]: string } = {
    'BIRTH_CERTIFICATE': 'Acte de naissance légalisé au Minrex',
    'LANGUAGE_CERTIFICATE': 'Certificat de langue B2 Italien ou Anglais',
    'ADMISSION_RIEPILOGO': 'Lettre de préinscription universitaire (Universitaly)',
    'HEALTH_INSURANCE': 'Assurance santé (plafond minimum 30 000 €)',
    'ACCOMMODATION_PROOF': 'Déclaration d\'hébergement en Italie (alloggio)',
    'BANK_STATEMENTS': 'Justificatifs de capacité économique',
    'DIPLOMA': 'BAC et relevé de notes légalisés au Minrex',
    'ACADEMIC_TRANSCRIPT': 'Relevés de notes académiques',
    'FINANCIAL_PROOF': 'Justificatifs financiers et preuves de ressources',
    'RESIDENCE_PROOF': 'Justificatif de domicile en Italie',
    'MEDICAL_CERTIFICATE': 'Certificat médical et attestations de santé',
    'CRIMINAL_RECORD': 'Casier judiciaire et attestations de bonne conduite',
    'PASSPORT': 'Passeport valide (15 mois + 2 photocopies)',
    'VISA_SUPPORTING_DOC': 'Autres documents de support visa',
    'OTHER': 'Autres documents'
  };

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private dossierService: DossierService,
    private documentService: DocumentService,
    private referenceDataService: ReferenceDataService,
    private messageService: MessageService,
    private dialogService: DialogService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    // Charger le statut premium de l'étudiant connecté
    const user = this.authService.getCurrentUserValue();
    this.isPremium = user?.premiumActive === true;
    // Aussi écouter les mises à jour du profil (ex: après refresh)
    this.authService.currentUser$.subscribe(u => {
      this.isPremium = u?.premiumActive === true;
    });

    this.loadDossiers();
    this.loadReferenceData();
    this.loadContactStatuses();

    // Écouter les changements de route pour recharger la progression
    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe((event: NavigationEnd) => {
        if (event.url === '/student/dossier') {
          console.log('Retour sur la page des dossiers, rechargement de la progression...');
          // Vider le cache et recharger la progression
          this.dossierProgressCache.clear();
          setTimeout(() => {
            if (this.dossiers.length > 0) {
              this.dossiers.forEach(dossier => {
                this.forceReloadProgress(dossier.id);
              });
            }
          }, 500);
        }
      });
    
    // Recharger automatiquement les dossiers toutes les 30 secondes pour voir les mises à jour
    setInterval(() => {
      if (this.dossiers.length > 0) {
        console.log('=== DEBUG: Rechargement automatique des dossiers pour vérifier les mises à jour ===');
        this.loadDossiers();
      }
    }, 30000); // 30 secondes
  }

  /**
   * Méthode appelée quand l'utilisateur revient sur la page
   */
  ngAfterViewInit() {
    // Recharger la progression quand la vue est initialisée
    setTimeout(() => {
      if (this.dossiers.length > 0) {
        this.dossiers.forEach(dossier => {
          this.forceReloadProgress(dossier.id);
        });
      }
    }, 1000);
  }

  /**
   * Charge la liste des dossiers
   */
  loadDossiers() {
    this.isLoading = true;
    this.error = null;

    this.dossierService.getAllDossiers().subscribe({
      next: (dossiers: DossierResponse[]) => {
        console.log('=== DEBUG: Dossiers chargés ===');
        console.log('Nombre de dossiers:', dossiers.length);
        dossiers.forEach((dossier, index) => {
          console.log(`Dossier ${index + 1}:`, {
            id: dossier.id,
            status: dossier.status,
            dossierNumber: dossier.dossierNumber,
            rejectionReason: dossier.rejectionReason
          });
        });
        this.dossiers = dossiers;
        this.isLoading = false;
        
        // Charger la progression pour chaque dossier
        this.dossiers.forEach(dossier => {
          this.forceReloadProgress(dossier.id);
        });
      },
      error: (error: any) => {
        this.isLoading = false;
        console.error('Erreur lors du chargement des dossiers:', error);
        this.error = 'Erreur lors du chargement des dossiers';
      }
    });
  }

  /**
   * Charge les données de référence
   */
  loadReferenceData() {
    this.referenceDataService.getCountries().subscribe({
      next: (countries: any[]) => {
        this.countries = countries;
        this.referenceDataLoaded = true;
      },
      error: (error: any) => {
        console.error('Erreur lors du chargement des pays:', error);
        this.referenceDataLoaded = true; // Continuer même en cas d'erreur
      }
    });
  }

  /**
   * Affiche le formulaire de création de dossier
   */
  showCreateDossierForm() {
    this.showCreateForm = true;
    this.newDossier = { visaCountry: '' };
  }

  /**
   * Annule la création de dossier
   */
  cancelCreate() {
    this.showCreateForm = false;
    this.newDossier = { visaCountry: '' };
  }

  /**
   * Crée un nouveau dossier
   */
  createDossier() {
    if (!this.newDossier.visaCountry) {
      this.error = 'Veuillez sélectionner un pays de destination';
      return;
    }

    this.isLoading = true;
    this.error = null;
    this.success = null;

    this.dossierService.createDossier(this.newDossier).subscribe({
      next: (dossier) => {
        console.log('Dossier créé avec succès:', dossier);
        this.dossiers.unshift(dossier); // Ajouter en début de liste
        this.newDossier = { visaCountry: '' };
        this.showCreateForm = false;
        this.isLoading = false;
        this.success = this.messageService.getDossierCreationMessage(dossier.dossierNumber);
        
        // Masquer le message de succès après 5 secondes
        setTimeout(() => {
          this.success = null;
        }, 5000);
      },
      error: (error) => {
        this.isLoading = false;
        console.error('Erreur lors de la création du dossier:', error);
        this.error = 'Erreur lors de la création du dossier: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Soumet un dossier
   */
  submitDossier(dossier: DossierResponse) {
    this.dialogService.showDossierSubmissionConfirm(dossier.dossierNumber).then(result => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;
        this.success = null;

        this.dossierService.submitDossier(dossier.id).subscribe({
          next: (response) => {
            console.log('=== DEBUG: Dossier soumis avec succès ===');
            console.log('Response complète:', response);
            console.log('Statut retourné:', response.status);
            console.log('Dossier complet:', response.isComplete);
            
            // Message adapté selon la complétude du dossier
            this.success = this.messageService.getDossierSubmissionMessage(dossier.dossierNumber, response.isComplete);
            
            console.log('=== DEBUG: Rechargement des dossiers ===');
            this.loadDossiers(); // Recharger la liste des dossiers
            this.isLoading = false;
            
            // Masquer le message de succès après 8 secondes (plus long pour le message incomplet)
            setTimeout(() => {
              this.success = null;
            }, 8000);
          },
          error: (error) => {
            this.isLoading = false;
            console.error('Erreur lors de la soumission du dossier:', error);
            this.error = 'Erreur lors de la soumission du dossier: ' + (error.error?.message || error.message);
          }
        });
      }
    });
  }

  /**
   * Supprime un dossier
   */
  deleteDossier(dossier: DossierResponse) {
    this.dialogService.showDossierDeletionConfirm(dossier.dossierNumber, dossier.status).then(result => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;
        this.success = null;

        this.dossierService.deleteDossier(dossier.id).subscribe({
          next: () => {
            console.log('Dossier supprimé avec succès');
            this.dossiers = this.dossiers.filter(d => d.id !== dossier.id);
            this.isLoading = false;
            this.success = this.messageService.getDossierDeletionMessage(dossier.dossierNumber);
            setTimeout(() => { this.success = null; }, 3000);
          },
          error: (error) => {
            this.isLoading = false;
            console.error('Erreur lors de la suppression du dossier:', error);
            
            if (error.status === 403) {
              this.error = 'Vous n\'avez pas l\'autorisation de supprimer ce dossier';
            } else if (error.status === 404) {
              this.error = 'Dossier introuvable';
            } else if (error.status === 500) {
              this.error = 'Erreur serveur lors de la suppression du dossier';
            } else {
              this.error = 'Erreur lors de la suppression du dossier: ' + (error.error?.message || error.message || 'Erreur inconnue');
            }
          }
        });
      }
    });
  }

  /**
   * Retourne la classe CSS du statut
   */
  getStatusClass(status: string): string {
    const statusClasses: { [key: string]: string } = {
      'DRAFT': 'status-draft',
      'SUBMITTED': 'status-submitted',
      'IN_REVIEW': 'status-review',
      'APPROVED': 'status-approved',
      'REJECTED': 'status-rejected'
    };
    return statusClasses[status] || 'status-unknown';
  }

  /**
   * Retourne le libellé du statut
   */
  getStatusLabel(status: string): string {
    const statusLabels: { [key: string]: string } = {
      'DRAFT': 'Brouillon',
      'SUBMITTED': 'Soumis',
      'IN_REVIEW': 'En révision',
      'APPROVED': 'Approuvé',
      'REJECTED': 'Rejeté'
    };
    return statusLabels[status] || status;
  }

  /**
   * Vérifie si un dossier peut être soumis
   * Permet la soumission des dossiers DRAFT, REJECTED et la re-soumission des dossiers SUBMITTED
   */
  canSubmit(dossier: DossierResponse): boolean {
    return dossier.status === 'DRAFT' || dossier.status === 'REJECTED' || dossier.status === 'SUBMITTED';
  }

  /**
   * Vérifie si un dossier peut être supprimé
   */
  canDelete(dossier: DossierResponse): boolean {
    // Permettre la suppression de tous les dossiers, mais avec des restrictions selon le statut
    return true;
  }

  /**
   * Retourne le titre d'aide du bouton de soumission selon le statut du dossier
   */
  getSubmitButtonTitle(dossier: DossierResponse): string {
    if (this.isLoading) {
      return 'Chargement...';
    }
    
    if (!this.isDossierComplete(dossier)) {
      return 'Ajoutez au moins un document pour soumettre le dossier';
    }
    
    return '';
  }

  /**
   * Retourne le texte du bouton de soumission selon le statut du dossier
   */
  getSubmitButtonText(dossier: DossierResponse): string {
    if (dossier.status === 'REJECTED') {
      return 'Renouveler';
    } else if (dossier.status === 'SUBMITTED') {
      return 'Re-soumettre';
    } else {
      return 'Soumettre';
    }
  }

  /**
   * Récupère les documents manquants pour un dossier
   */
  getMissingDocuments(dossier: DossierResponse): string[] {
    const progress = this.dossierProgressCache.get(dossier.id);
    if (!progress || !progress.missingTypes) {
      return [];
    }
    return progress.missingTypes;
  }


  /**
   * Vérifie si il y a plus d'un document manquant
   */
  hasMultipleMissingDocuments(dossier: DossierResponse): boolean {
    const missingDocs = this.getMissingDocuments(dossier);
    return missingDocs.length > 1;
  }

  /**
   * Bascule l'affichage de la liste complète des documents manquants
   */
  toggleShowAllMissingDocuments(dossier: DossierResponse) {
    const currentState = this.showAllMissingDocuments.get(dossier.id) || false;
    this.showAllMissingDocuments.set(dossier.id, !currentState);
  }

  /**
   * Vérifie si la liste complète des documents manquants est affichée
   */
  isShowingAllMissingDocuments(dossier: DossierResponse): boolean {
    return this.showAllMissingDocuments.get(dossier.id) || false;
  }

  /**
   * Retourne le nom localisé d'un type de document
   */
  getDocumentTypeName(documentType: string): string {
    return this.documentTypeNames[documentType] || documentType;
  }


  /**
   * Retourne les documents manquants avec leurs noms localisés
   */
  getMissingDocumentsLocalized(dossier: DossierResponse): string[] {
    const missingDocs = this.getMissingDocuments(dossier);
    return missingDocs.map(doc => this.getDocumentTypeName(doc));
  }

  /**
   * Vérifie si un dossier a des documents manquants
   */
  hasMissingDocuments(dossier: DossierResponse): boolean {
    const missingDocs = this.getMissingDocuments(dossier);
    return missingDocs.length > 0;
  }


  /**
   * Retourne le pourcentage de progression des documents pour un dossier
   */
  getDocumentProgress(dossier: DossierResponse): number {
    const progress = this.dossierProgressCache.get(dossier.id);
    console.log('Progression pour le dossier', dossier.id, ':', progress);
    
    // Si la progression n'est pas dans le cache, la charger
    if (!progress) {
      console.log('Progression non trouvée dans le cache, rechargement...');
      this.loadDossierProgress(dossier.id);
      return 0;
    }
    
    return progress.progressPercentage;
  }

  /**
   * Retourne le nombre de documents téléchargés pour un dossier
   */
  getUploadedDocumentsCount(dossier: DossierResponse): number {
    const progress = this.dossierProgressCache.get(dossier.id);
    
    // Si la progression n'est pas dans le cache, la charger
    if (!progress) {
      console.log('Progression non trouvée dans le cache, rechargement...');
      this.loadDossierProgress(dossier.id);
      return 0;
    }
    
    return progress.uploadedCount;
  }

  /**
   * Retourne le nombre total de documents requis
   */
  getRequiredDocumentsCount(): number {
    // Retourner le nombre fixe de documents requis (14)
    return 14;
  }

  /**
   * Détermine si la barre de progression doit être affichée
   * Masquée pour les dossiers approuvés, rejetés et en révision car plus aucune action n'est requise
   */
  shouldShowProgress(dossier: DossierResponse): boolean {
    return dossier.status !== 'APPROVED' && dossier.status !== 'REJECTED' && dossier.status !== 'IN_REVIEW';
  }

  /**
   * Vérifie si un dossier peut être soumis (au moins 1 document requis)
   * Nouvelle règle métier : soumission partielle autorisée
   */
  isDossierComplete(dossier: DossierResponse): boolean {
    const progress = this.dossierProgressCache.get(dossier.id);
    
    // Si la progression n'est pas dans le cache, la charger
    if (!progress) {
      console.log('Progression non trouvée dans le cache, rechargement...');
      this.loadDossierProgress(dossier.id);
      return false;
    }
    
    // Nouvelle règle : au moins 1 document requis pour tous les dossiers
    const canSubmit = progress.uploadedCount > 0;
    console.log(`=== DEBUG: Dossier ${dossier.id} - uploadedCount: ${progress.uploadedCount}, canSubmit: ${canSubmit} ===`);
    return canSubmit;
  }

  /**
   * Gère le clic sur le bouton Documents
   */
  goToDocuments(dossier: DossierResponse) {
    // Forcer le rechargement de la progression avant de naviguer
    this.forceReloadProgress(dossier.id);
    // Naviguer vers la page des documents
    this.router.navigate(['/student/documents', dossier.id]);
  }

  /**
   * Force le rechargement de la progression pour tous les dossiers
   */
  forceReloadAllProgress() {
    console.log('=== FORCE RELOAD ALL: Rechargement forcé de la progression pour tous les dossiers ===');
    if (this.dossiers.length > 0) {
      this.dossiers.forEach(dossier => {
        this.forceReloadProgress(dossier.id);
      });
    }
  }

  /**
   * Force le rechargement de la progression pour un dossier spécifique
   */
  public forceReloadProgress(dossierId: string) {
    console.log('=== FORCE RELOAD: Rechargement forcé de la progression pour le dossier', dossierId, '===');
    this.dossierService.getDossierProgress(dossierId).subscribe({
      next: (progress) => {
        this.dossierProgressCache.set(dossierId, progress);
        console.log('=== FRONTEND DEBUG: Progression rechargée pour le dossier', dossierId, '===');
        console.log('Progression complète:', progress);
        console.log('Pourcentage:', progress.progressPercentage);
        console.log('Documents uploadés:', progress.uploadedCount);
        console.log('Documents requis:', progress.requiredCount);
        console.log('Types uploadés:', progress.uploadedTypes);
        console.log('Types manquants:', progress.missingTypes);
        
        // Forcer la détection de changement
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du rechargement de la progression du dossier', dossierId, ':', error);
        // En cas d'erreur, mettre une progression par défaut
        this.dossierProgressCache.set(dossierId, {
          uploadedCount: 0,
          requiredCount: 14,
          progressPercentage: 0,
          isComplete: false,
          uploadedTypes: [],
          missingTypes: []
        });
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * Charge la progression pour un dossier spécifique
   */
  private loadDossierProgress(dossierId: string) {
    // Éviter les appels multiples pour le même dossier
    if (this.dossierProgressCache.has(dossierId)) {
      console.log('Progression déjà en cache pour le dossier', dossierId);
      return;
    }
    
    console.log('=== DEBUG: Chargement de la progression pour le dossier', dossierId, '===');
    this.dossierService.getDossierProgress(dossierId).subscribe({
      next: (progress) => {
        this.dossierProgressCache.set(dossierId, progress);
        console.log('=== FRONTEND DEBUG: Progression chargée pour le dossier', dossierId, '===');
        console.log('Progression complète:', progress);
        console.log('Pourcentage:', progress.progressPercentage);
        console.log('Documents uploadés:', progress.uploadedCount);
        console.log('Documents requis:', progress.requiredCount);
        console.log('Types uploadés:', progress.uploadedTypes);
        console.log('Types manquants:', progress.missingTypes);
        
        // Forcer la détection de changement
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du chargement de la progression du dossier', dossierId, ':', error);
        // En cas d'erreur, mettre une progression par défaut
        this.dossierProgressCache.set(dossierId, {
          uploadedCount: 0,
          requiredCount: 14,
          progressPercentage: 0,
          isComplete: false,
          uploadedTypes: [],
          missingTypes: []
        });
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * Renouvelle un dossier rejeté (le remet en statut DRAFT pour permettre une nouvelle soumission)
   */
  renewDossier(dossier: DossierResponse): void {
    this.dialogService.showDossierRenewalConfirm(dossier.dossierNumber).then(result => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;
        this.success = null;

        // Appel à l'API pour renouveler le dossier
        this.dossierService.renewDossier(dossier.id).subscribe({
          next: (response) => {
            this.isLoading = false;
            this.success = this.messageService.getDossierRenewalMessage(dossier.dossierNumber);
            this.loadDossiers(); // Recharger la liste
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            this.isLoading = false;
            this.error = '❌ Erreur lors du renouvellement: ' + (error.error?.message || error.message);
            setTimeout(() => this.error = null, 10000);
          }
        });
      }
    });
  }

  /**
   * Charge les statuts des demandes de contact de l'étudiant
   */
  loadContactStatuses() {
    this.http.get<any[]>(`${environment.apiUrl}/contact-requests/my-status`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (data) => {
        this.contactStatusMap.clear();
        (data || []).forEach(r => {
          // Garder la demande la plus récente par dossier
          const existing = this.contactStatusMap.get(r.dossierId);
          if (!existing) {
            this.contactStatusMap.set(r.dossierId, { status: r.status, agentName: r.agentName });
          }
        });
        this.cdr.detectChanges();
      },
      error: () => {}
    });
  }

  getContactStatus(dossierId: string): { status: string; agentName?: string } | undefined {
    return this.contactStatusMap.get(dossierId);
  }

  getContactStatusLabel(status: string): string {
    switch (status) {
      case 'PENDING':  return 'En attente';
      case 'ASSIGNED': return 'Agent assigné';
      case 'RESOLVED': return 'Traitée';
      default:         return status;
    }
  }

  getContactStatusIcon(status: string): string {
    switch (status) {
      case 'PENDING':  return 'fas fa-clock';
      case 'ASSIGNED': return 'fas fa-user-check';
      case 'RESOLVED': return 'fas fa-check-circle';
      default:         return 'fas fa-info-circle';
    }
  }

  getContactStatusClass(status: string): string {
    switch (status) {
      case 'PENDING':  return 'contact-pending';
      case 'ASSIGNED': return 'contact-assigned';
      case 'RESOLVED': return 'contact-resolved';
      default:         return '';
    }
  }

  /**
   * Redirige vers la page de contact agent avec les packs d'abonnement
   */
  contactAgent(dossier: DossierResponse): void {
    console.log('=== DEBUG: Contact agent pour le dossier', dossier.id, '===');
    this.router.navigate(['/student/contact-agent', dossier.id]);
  }
}