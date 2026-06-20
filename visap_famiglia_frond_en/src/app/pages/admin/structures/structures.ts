import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { Location } from '@angular/common';
import { AdminService } from '../../../services/admin.service';
import { DialogService } from '../../../services/dialog.service';
import { environment } from '../../../../environments/environment';

export interface InstitutionTypeInfo {
  id: number;
  code: string;
  name: string;
  description: string;
  imageUrl: string;
  websiteUrl: string;
  active: boolean;
  displayOrder: number;
  createdAt: string;
  updatedAt: string;
}

@Component({
  selector: 'app-admin-structures',
  templateUrl: './structures.html',
  styleUrls: ['./structures.css'],
  imports: [CommonModule, FormsModule, RouterModule],
  standalone: true
})
export class AdminStructuresComponent implements OnInit {
  institutionTypes: InstitutionTypeInfo[] = [];
  filteredInstitutionTypes: InstitutionTypeInfo[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  searchTerm: string = '';
  deletingInstitutionTypeId: number | null = null;

  // Statistiques
  stats = {
    total: 0,
    active: 0,
    inactive: 0
  };

  constructor(
    private adminService: AdminService,
    private router: Router,
    private location: Location,
    private dialogService: DialogService
  ) {}

  ngOnInit() {
    this.loadStructures();
  }

  /**
   * Charge tous les types d'institutions
   */
  loadStructures() {
    this.isLoading = true;
    this.error = null;
    this.success = null;

    this.adminService.getAllInstitutionTypes().subscribe({
      next: (institutionTypes) => {
        this.institutionTypes = institutionTypes.map(inst => ({
          id: inst.id,
          code: inst.code,
          name: inst.name,
          description: inst.description,
          imageUrl: inst.imageUrl,
          websiteUrl: inst.websiteUrl,
          active: inst.active,
          displayOrder: inst.displayOrder,
          createdAt: inst.createdAt,
          updatedAt: inst.updatedAt
        }));
        this.filteredInstitutionTypes = this.institutionTypes;
        this.updateStats();
        this.isLoading = false;
        console.log('=== DEBUG: Types d\'institutions chargés:', this.institutionTypes);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du chargement des types d\'institutions: ' + (error.error?.message || error.message);
        console.error('=== DEBUG: Erreur chargement types d\'institutions:', error);
      }
    });
  }

  /**
   * Met à jour les statistiques
   */
  updateStats() {
    this.stats.total = this.institutionTypes.length;
    this.stats.active = this.institutionTypes.filter(i => i.active).length;
    this.stats.inactive = this.institutionTypes.filter(i => !i.active).length;
  }

  /**
   * Filtre les types d'institutions selon le terme de recherche
   */
  filterStructures() {
    if (!this.searchTerm.trim()) {
      this.filteredInstitutionTypes = this.institutionTypes;
      return;
    }

    const term = this.searchTerm.toLowerCase();
    this.filteredInstitutionTypes = this.institutionTypes.filter(inst =>
      inst.name.toLowerCase().includes(term) ||
      inst.code.toLowerCase().includes(term) ||
      (inst.description && inst.description.toLowerCase().includes(term))
    );
  }

  /**
   * Retourne la classe CSS du statut
   */
  getStatusClass(institutionType: InstitutionTypeInfo): string {
    return institutionType.active ? 'status-active' : 'status-inactive';
  }

  /**
   * Retourne le texte du statut
   */
  getStatusText(institutionType: InstitutionTypeInfo): string {
    return institutionType.active ? 'Active' : 'Inactive';
  }

  /**
   * Retourne l'URL complète de l'image
   */
  getImageUrl(imageUrl: string | null): string {
    if (!imageUrl) {
      return '/assets/default-structure.png'; // Image par défaut
    }
    // Si l'URL est relative, extraire le nom du fichier et construire l'URL de l'API
    if (imageUrl.startsWith('http')) {
      return imageUrl;
    }
    // Extraire le nom du fichier depuis le chemin (ex: "uploads/institution-types/uuid.jpg" -> "uuid.jpg")
    const filename = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
    // Endpoint backend : GET /api/v1/admin/institution-types/images/{filename}
    return `${environment.apiUrl}/admin/institution-types/images/${filename}`;
  }

  /**
   * Modifie un type d'institution
   */
  editInstitutionType(institutionType: InstitutionTypeInfo) {
    this.router.navigate(['/admin/edit-institution-type', institutionType.id]);
  }

  /**
   * Supprime un type d'institution
   */
  deleteInstitutionType(institutionType: InstitutionTypeInfo) {
    this.dialogService.showConfirm({
      title: 'Supprimer le type d\'institution',
      message: `Êtes-vous sûr de vouloir supprimer le type d'institution "${institutionType.name}" (${institutionType.code}) ?\n\nCette action est irréversible et supprimera toutes les données associées, y compris l'image.`,
      confirmText: 'Supprimer',
      cancelText: 'Annuler',
      type: 'danger'
    }).then(result => {
      if (result.confirmed) {
        this.deletingInstitutionTypeId = institutionType.id;
        this.error = null;

        this.adminService.deleteInstitutionType(institutionType.id).subscribe({
          next: (response) => {
            this.deletingInstitutionTypeId = null;
            this.success = `Le type d'institution "${institutionType.name}" a été supprimé avec succès.`;
            this.loadStructures();
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            this.deletingInstitutionTypeId = null;
            this.error = 'Erreur lors de la suppression: ' + (error.error?.message || error.message);
            setTimeout(() => this.error = null, 5000);
          }
        });
      }
    });
  }

  /**
   * Retourne à la page précédente
   */
  goBack() {
    this.location.back();
  }
}

