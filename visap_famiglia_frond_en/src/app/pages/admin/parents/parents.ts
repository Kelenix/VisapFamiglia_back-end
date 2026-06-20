import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AdminService } from '../../../services/admin.service';
import { DialogService } from '../../../services/dialog.service';
import { MessageService } from '../../../services/message.service';

export interface ParentInfo {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  createdAt: string;
  updatedAt: string;
  roles: string[];
}

@Component({
  selector: 'app-admin-parents',
  templateUrl: './parents.html',
  styleUrls: ['./parents.css'],
  imports: [CommonModule, FormsModule],
  standalone: true
})
export class AdminParentsComponent implements OnInit {
  parents: ParentInfo[] = [];
  filteredParents: ParentInfo[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  selectedParent: ParentInfo | null = null;
  showCreateModal = false;
  showEditModal = false;
  showDetailsModal = false;

  // Formulaire de création/modification
  parentForm = {
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    phone: ''
  };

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
    private dialogService: DialogService,
    private messageService: MessageService
  ) {}

  ngOnInit() {
    this.loadParents();
  }

  /**
   * Charge tous les parents
   */
  loadParents() {
    this.isLoading = true;
    this.error = null;
    this.success = null;

    this.adminService.getAllParents().subscribe({
      next: (parents) => {
        this.parents = parents;
        this.filteredParents = parents;
        this.updateStats();
        this.isLoading = false;
        console.log('=== DEBUG: Parents chargés:', parents);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du chargement des parents: ' + (error.error?.message || error.message);
        console.error('=== DEBUG: Erreur chargement parents:', error);
      }
    });
  }

  /**
   * Met à jour les statistiques
   */
  updateStats() {
    this.stats.total = this.parents.length;
    this.stats.active = this.parents.length; // Tous les parents sont actifs pour l'instant
    this.stats.inactive = 0;
  }

  /**
   * Ouvre le modal de création de parent
   */
  openCreateModal() {
    this.parentForm = {
      email: '',
      password: '',
      firstName: '',
      lastName: '',
      phone: ''
    };
    this.showCreateModal = true;
    this.error = null;
  }

  /**
   * Ouvre le modal de modification de parent
   */
  openEditModal(parent: ParentInfo) {
    this.selectedParent = parent;
    this.parentForm = {
      email: parent.email,
      password: '', // Ne pas pré-remplir le mot de passe
      firstName: parent.firstName,
      lastName: parent.lastName,
      phone: '' // Le téléphone n'est pas dans l'interface ParentInfo pour l'instant
    };
    this.showEditModal = true;
    this.error = null;
  }

  /**
   * Ouvre le modal de détails de parent
   */
  openDetailsModal(parent: ParentInfo) {
    this.selectedParent = parent;
    this.showDetailsModal = true;
  }

  /**
   * Ferme tous les modals
   */
  closeModals() {
    this.showCreateModal = false;
    this.showEditModal = false;
    this.showDetailsModal = false;
    this.selectedParent = null;
    this.error = null;
  }

  /**
   * Crée un nouveau parent
   */
  createParent() {
    if (!this.validateForm()) {
      return;
    }

    this.isLoading = true;
    this.error = null;

    this.adminService.createParent(this.parentForm).subscribe({
      next: (response) => {
        this.isLoading = false;
        this.success = 'Parent créé avec succès';
        this.closeModals();
        this.loadParents();
        setTimeout(() => this.success = null, 5000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors de la création du parent: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Met à jour un parent
   */
  updateParent() {
    if (!this.selectedParent || !this.validateForm()) {
      return;
    }

    this.isLoading = true;
    this.error = null;

    // Préparer les données de mise à jour (exclure le mot de passe vide)
    const updateData: any = {
      firstName: this.parentForm.firstName,
      lastName: this.parentForm.lastName,
      email: this.parentForm.email
    };

    // Ajouter le mot de passe seulement s'il est fourni
    if (this.parentForm.password) {
      updateData.password = this.parentForm.password;
    }

    this.adminService.updateParent(this.selectedParent.id, updateData).subscribe({
      next: (response) => {
        this.isLoading = false;
        this.success = 'Parent modifié avec succès';
        this.closeModals();
        this.loadParents();
        setTimeout(() => this.success = null, 5000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors de la modification du parent: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Supprime un parent
   */
  deleteParent(parent: ParentInfo) {
    this.dialogService.showParentDeletionConfirm(parent.email, parent.firstName, parent.lastName).then(result => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;

        this.adminService.deleteParent(parent.id).subscribe({
          next: (response) => {
            this.isLoading = false;
            this.success = 'Parent supprimé avec succès';
            this.loadParents();
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            this.isLoading = false;
            this.error = 'Erreur lors de la suppression du parent: ' + (error.error?.message || error.message);
          }
        });
      }
    });
  }

  /**
   * Valide le formulaire
   */
  validateForm(): boolean {
    if (!this.parentForm.email || !this.parentForm.firstName || !this.parentForm.lastName) {
      this.error = 'Veuillez remplir tous les champs obligatoires';
      return false;
    }

    if (!this.parentForm.email.includes('@')) {
      this.error = 'Veuillez saisir une adresse email valide';
      return false;
    }

    // Pour la création, le mot de passe est obligatoire
    if (this.showCreateModal && !this.parentForm.password) {
      this.error = 'Le mot de passe est obligatoire pour créer un parent';
      return false;
    }

    return true;
  }

  /**
   * Retourne la classe CSS du statut
   */
  getStatusClass(parent: ParentInfo): string {
    // Pour l'instant, tous les parents sont considérés comme actifs
    return 'status-active';
  }

  /**
   * Retourne le texte du statut
   */
  getStatusText(parent: ParentInfo): string {
    return 'Actif';
  }

  /**
   * Retourne à la page précédente
   */
  goBack() {
    this.location.back();
  }
}

