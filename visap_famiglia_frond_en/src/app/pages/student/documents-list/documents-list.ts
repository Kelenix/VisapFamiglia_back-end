import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { DossierService, DossierResponse } from '../../../services/dossier.service';
import { DocumentService, DocumentResponse } from '../../../services/document.service';
import { AuthService } from '../../../services/auth.service';
import { StudentNavComponent } from '../../../components/student-nav/student-nav';

@Component({
  selector: 'app-student-documents-list',
  imports: [CommonModule, FormsModule, RouterModule, StudentNavComponent],
  templateUrl: './documents-list.html',
  styleUrl: './documents-list.css'
})
export class StudentDocumentsListComponent implements OnInit {
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  
  dossiers: DossierResponse[] = [];
  documentsCount: { [dossierId: string]: number } = {};

  constructor(
    private dossierService: DossierService,
    private documentService: DocumentService,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.loadUserData();
    this.loadDossiers();
  }

  /**
   * Charge les données de l'utilisateur connecté
   */
  private loadUserData() {
    this.authService.getCurrentUser().subscribe(user => {
      console.log('Documents List - Utilisateur connecté:', user);
      console.log('Documents List - Is student:', this.authService.isStudent());
      console.log('Documents List - User roles:', user?.roles);
    });
  }

  /**
   * Charge tous les dossiers de visa
   */
  loadDossiers() {
    this.isLoading = true;
    this.error = null;

    this.dossierService.getAllDossiers().subscribe({
      next: (dossiers) => {
        console.log('Dossiers chargés avec succès:', dossiers);
        this.dossiers = dossiers || [];
        this.isLoading = false;
        
        // Charger le nombre de documents pour chaque dossier
        this.loadDocumentsCount();
      },
      error: (error) => {
        this.isLoading = false;
        console.error('Erreur lors du chargement des dossiers:', error);
        
        // Si c'est une erreur 404 ou si aucun dossier n'existe, ne pas afficher d'erreur
        if (error.status === 404 || error.status === 0) {
          console.log('Aucun dossier trouvé - état normal pour un nouvel utilisateur');
          this.dossiers = [];
          this.error = null; // Pas d'erreur, juste aucun dossier
        } else {
          this.error = 'Erreur lors du chargement des dossiers';
        }
      }
    });
  }

  /**
   * Charge le nombre de documents pour chaque dossier
   */
  private loadDocumentsCount() {
    this.documentService.getAllDocuments().subscribe({
      next: (documents) => {
        console.log('Documents chargés pour le comptage:', documents);
        // Compter les documents par dossier
        this.documentsCount = {};
        documents.forEach(doc => {
          if (doc.dossier && doc.dossier.id) {
            this.documentsCount[doc.dossier.id] = (this.documentsCount[doc.dossier.id] || 0) + 1;
          }
        });
        console.log('Comptage des documents par dossier:', this.documentsCount);
      },
      error: (error) => {
        console.error('Erreur lors du chargement des documents:', error);
        // Ne pas afficher d'erreur pour le comptage, ce n'est pas critique
      }
    });
  }

  /**
   * Retourne le statut formaté du dossier
   */
  getStatusLabel(status: string): string {
    const statusLabels: { [key: string]: string } = {
      'DRAFT': 'Brouillon',
      'SUBMITTED': 'Soumis',
      'IN_REVIEW': 'En cours d\'examen',
      'APPROVED': 'Approuvé',
      'REJECTED': 'Rejeté'
    };
    return statusLabels[status] || status;
  }

  /**
   * Retourne la classe CSS pour le statut
   */
  getStatusClass(status: string): string {
    const statusClasses: { [key: string]: string } = {
      'DRAFT': 'status-draft',
      'SUBMITTED': 'status-submitted',
      'IN_REVIEW': 'status-review',
      'APPROVED': 'status-approved',
      'REJECTED': 'status-rejected'
    };
    return statusClasses[status] || 'status-default';
  }

  /**
   * Retourne le nombre de documents pour un dossier
   */
  getDocumentsCount(dossierId: string): number {
    return this.documentsCount[dossierId] || 0;
  }

  /**
   * Retourne le nom complet de l'utilisateur
   */
  getFullName(): string {
    // Pour l'instant, retourner un nom par défaut
    // Le composant parent (StudentNavComponent) gère déjà l'affichage du nom
    return 'Utilisateur';
  }
}
