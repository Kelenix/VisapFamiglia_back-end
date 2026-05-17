import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { ParentService, UpdateParentProfileRequest } from '../../../services/parent.service';
import { AuthService } from '../../../services/auth.service';
import { DialogService } from '../../../services/dialog.service';
import { ParentNavComponent } from '../../../components/parent-nav/parent-nav';

@Component({
  selector: 'app-parent-profile',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, ParentNavComponent],
  template: `
    <div class="parent-profile">
      <app-parent-nav></app-parent-nav>
      
      <div class="profile-container">
        <div class="profile-header">
          <h1>Mon Profil Parent</h1>
          <p>Gérez vos informations personnelles et vos préférences</p>
        </div>

        <div class="profile-content" *ngIf="!isLoading">

          <!-- Alertes -->
          <div class="alert-success" *ngIf="success">
            <i class="fas fa-check-circle"></i> {{ success }}
          </div>
          <div class="alert-error" *ngIf="error">
            <i class="fas fa-exclamation-triangle"></i> {{ error }}
          </div>

          <form class="profile-form" (ngSubmit)="updateProfile()" #profileForm="ngForm">
            <div class="form-section">
              <h3>Informations personnelles</h3>
              
              <div class="form-row">
                <div class="form-group">
                  <label for="firstName">Prénom *</label>
                  <input
                    type="text"
                    id="firstName"
                    name="firstName"
                    [(ngModel)]="profileData.firstName"
                    #firstName="ngModel"
                    required
                    class="form-control"
                    [class.error]="firstName.invalid && firstName.touched"
                    placeholder="Votre prénom"
                  >
                  <div class="error-message" *ngIf="firstName.invalid && firstName.touched">
                    <span *ngIf="firstName.errors?.['required']">Le prénom est obligatoire</span>
                  </div>
                </div>

                <div class="form-group">
                  <label for="lastName">Nom de famille *</label>
                  <input
                    type="text"
                    id="lastName"
                    name="lastName"
                    [(ngModel)]="profileData.lastName"
                    #lastName="ngModel"
                    required
                    class="form-control"
                    [class.error]="lastName.invalid && lastName.touched"
                    placeholder="Votre nom de famille"
                  >
                  <div class="error-message" *ngIf="lastName.invalid && lastName.touched">
                    <span *ngIf="lastName.errors?.['required']">Le nom est obligatoire</span>
                  </div>
                </div>
              </div>

              <div class="form-group">
                <label for="email">Email</label>
                <input
                  type="email"
                  id="email"
                  name="email"
                  [(ngModel)]="profileData.email"
                  class="form-control"
                  disabled
                  placeholder="Votre email"
                >
                <small class="form-help">L'email ne peut pas être modifié</small>
              </div>

              <div class="form-group">
                <label for="phone">Téléphone</label>
                <input
                  type="tel"
                  id="phone"
                  name="phone"
                  [(ngModel)]="profileData.phone"
                  class="form-control"
                  placeholder="Votre numéro de téléphone"
                >
              </div>
            </div>

            <div class="form-section">
              <h3>Préférences</h3>
              
              <div class="form-group">
                <label for="preferredLocale">Langue préférée</label>
                <select
                  id="preferredLocale"
                  name="preferredLocale"
                  [(ngModel)]="profileData.preferredLocale"
                  class="form-control"
                >
                  <option value="fr">Français</option>
                  <option value="en">English</option>
                  <option value="it">Italiano</option>
                  <option value="es">Español</option>
                </select>
              </div>
            </div>

            <div class="form-actions">
              <button
                type="button"
                class="btn-secondary"
                (click)="cancel()"
                [disabled]="isSubmitting"
              >
                Annuler
              </button>
              <button
                type="submit"
                class="btn-primary"
                [disabled]="profileForm.invalid || isSubmitting"
              >
                <i class="fas fa-spinner fa-spin" *ngIf="isSubmitting"></i>
                <span *ngIf="!isSubmitting">Mettre à jour</span>
                <span *ngIf="isSubmitting">Mise à jour...</span>
              </button>
            </div>
          </form>

          <!-- Section de suppression du profil -->
          <div class="danger-section">
            <h3>Zone de danger</h3>
            <div class="danger-content">
              <div class="danger-info">
                <i class="fas fa-exclamation-triangle"></i>
                <div>
                  <h4>Supprimer mon profil parent</h4>
                  <p>Cette action supprimera votre rôle de parent et tous les liens associés. Cette action est irréversible.</p>
                </div>
              </div>
              <button class="btn-danger" (click)="confirmDeleteProfile()" [disabled]="isDeleting">
                <i class="fas fa-spinner fa-spin" *ngIf="isDeleting"></i>
                <i class="fas fa-trash" *ngIf="!isDeleting"></i>
                {{ isDeleting ? 'Suppression...' : 'Supprimer mon compte' }}
              </button>
            </div>
          </div>
        </div>

        <!-- Loading state -->
        <div class="loading-state" *ngIf="isLoading">
          <div class="spinner"></div>
          <p>Chargement de votre profil...</p>
        </div>

        <!-- Error state -->
        <div class="error-state" *ngIf="error">
          <i class="fas fa-exclamation-triangle"></i>
          <h3>Erreur de chargement</h3>
          <p>{{ error }}</p>
          <button class="btn-primary" (click)="loadProfile()">
            Réessayer
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['./profile.css']
})
export class ParentProfileComponent implements OnInit {
  profileData = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    preferredLocale: 'fr'
  };

  originalData = { ...this.profileData };
  isLoading    = true;
  isSubmitting = false;
  isDeleting   = false;
  error:   string | null = null;
  success: string | null = null;

  constructor(
    private parentService: ParentService,
    private authService: AuthService,
    private dialogService: DialogService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadProfile();
  }

  loadProfile() {
    this.isLoading = true;
    this.error = null;

    // Charger les données du profil depuis l'API
    this.parentService.getParentProfile().subscribe({
      next: (response) => {
        if (response.profile) {
          this.profileData = {
            firstName: response.profile.firstName || '',
            lastName: response.profile.lastName || '',
            email: response.user.email || '',
            phone: response.profile.phone || '',
            preferredLocale: response.profile.preferredLanguage || 'fr'
          };
        } else {
          // Fallback sur les données utilisateur si pas de profil
          this.authService.currentUser$.subscribe(user => {
            if (user) {
              this.profileData = {
                firstName: user.firstName || '',
                lastName: user.lastName || '',
                email: user.email || '',
                phone: '',
                preferredLocale: 'fr'
              };
            }
          });
        }
        this.originalData = { ...this.profileData };
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement du profil:', error);
        // Fallback sur les données utilisateur
        this.authService.currentUser$.subscribe(user => {
          if (user) {
            this.profileData = {
              firstName: user.firstName || '',
              lastName: user.lastName || '',
              email: user.email || '',
              phone: '',
              preferredLocale: 'fr'
            };
            this.originalData = { ...this.profileData };
          }
          this.isLoading = false;
        });
      }
    });
  }

  updateProfile() {
    if (this.isSubmitting) return;

    this.isSubmitting = true;
    this.error = null;

    const updateRequest: UpdateParentProfileRequest = {
      firstName: this.profileData.firstName,
      lastName: this.profileData.lastName,
      phone: this.profileData.phone,
      preferredLanguage: this.profileData.preferredLocale
    };

    this.parentService.updateParentProfile(updateRequest).subscribe({
      next: () => {
        this.originalData = { ...this.profileData };
        this.isSubmitting = false;
        this.success = 'Profil mis à jour avec succès !';
        setTimeout(() => this.success = null, 4000);
      },
      error: () => {
        this.error = 'Impossible de mettre à jour votre profil. Veuillez réessayer.';
        this.isSubmitting = false;
      }
    });
  }

  cancel() {
    this.profileData = { ...this.originalData };
  }

  async confirmDeleteProfile() {
    const result = await this.dialogService.showConfirm({
      title: 'Supprimer mon compte',
      message: 'Cette action est irréversible.\n\nVotre compte sera désactivé, tous vos liens parent-enfant seront supprimés et vous serez déconnecté immédiatement.',
      confirmText: 'Supprimer définitivement',
      cancelText: 'Annuler',
      type: 'danger'
    });
    if (result.confirmed) {
      this.deleteProfile();
    }
  }

  deleteProfile() {
    this.isDeleting = true;
    this.error = null;
    this.parentService.deleteParentProfile().subscribe({
      next: () => {
        this.isDeleting = false;
        // logout() appelle déjà POST /api/v1/auth/logout puis navigue vers /login
        this.authService.logout();
      },
      error: () => {
        this.isDeleting = false;
        this.error = 'Impossible de supprimer votre compte. Veuillez réessayer ou contacter l\'administration.';
      }
    });
  }
}
