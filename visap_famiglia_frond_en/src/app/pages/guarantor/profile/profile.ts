import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { GuarantorService, UpdateGuarantorProfileRequest } from '../../../services/guarantor.service';
import { AuthService } from '../../../services/auth.service';
import { GuarantorNavComponent } from '../../../components/guarantor-nav/guarantor-nav';

@Component({
  selector: 'app-guarantor-profile',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, GuarantorNavComponent],
  template: `
    <div class="guarantor-profile">
      <app-guarantor-nav></app-guarantor-nav>

      <!-- Header — même structure que student-profile -->
      <div class="profile-header">
        <div class="profile-title">
          <h1>Mon Profil Garant</h1>
          <p>Gérez vos informations personnelles et vos préférences</p>
        </div>
        <div class="profile-actions">
          <button class="btn btn-secondary" (click)="loadProfile()" [disabled]="isLoading">
            <i class="fas fa-sync-alt" [class.fa-spin]="isLoading"></i>
            Actualiser
          </button>
        </div>
      </div>

      <!-- Messages d'état -->
      <div *ngIf="success" class="success-message">
        <div class="success-card">
          <i class="fas fa-check-circle"></i>
          <p>{{ success }}</p>
        </div>
      </div>
      <div *ngIf="error && !isLoading" class="error-message">
        <div class="error-card">
          <i class="fas fa-exclamation-triangle"></i>
          <p>{{ error }}</p>
          <button class="btn btn-secondary" (click)="loadProfile()" style="margin-left:auto">Réessayer</button>
        </div>
      </div>

      <!-- Loading -->
      <div class="loading-container" *ngIf="isLoading && !profileData.email">
        <div class="spinner"></div>
      </div>

      <!-- Contenu principal — identique à student-profile -->
      <div class="profile-content" *ngIf="!isLoading || profileData.email">

        <!-- Section : Informations personnelles -->
        <div class="profile-section">
          <h2>Informations personnelles</h2>
          <form (ngSubmit)="updateProfile()" #profileForm="ngForm">
            <div class="form-grid">
              <div class="form-group">
                <label for="firstName">Prénom <span class="required">*</span></label>
                <input type="text" id="firstName" name="firstName"
                  [(ngModel)]="profileData.firstName" #firstName="ngModel"
                  required class="form-control"
                  [class.error]="firstName.invalid && firstName.touched"
                  placeholder="Votre prénom">
                <span class="field-error" *ngIf="firstName.invalid && firstName.touched">Le prénom est obligatoire</span>
              </div>

              <div class="form-group">
                <label for="lastName">Nom de famille <span class="required">*</span></label>
                <input type="text" id="lastName" name="lastName"
                  [(ngModel)]="profileData.lastName" #lastName="ngModel"
                  required class="form-control"
                  [class.error]="lastName.invalid && lastName.touched"
                  placeholder="Votre nom de famille">
                <span class="field-error" *ngIf="lastName.invalid && lastName.touched">Le nom est obligatoire</span>
              </div>
            </div>

            <div class="form-group">
              <label>Email</label>
              <div class="email-display">
                <i class="fas fa-envelope"></i>
                <span>{{ profileData.email }}</span>
                <small>Non modifiable</small>
              </div>
            </div>

            <!-- Section : Préférences -->
            <h2 style="margin-top:2rem">Préférences</h2>
            <div class="form-group" style="max-width:300px">
              <label for="preferredLocale">Langue préférée</label>
              <select id="preferredLocale" name="preferredLocale"
                [(ngModel)]="profileData.preferredLocale" class="form-control">
                <option value="fr">Français</option>
                <option value="en">English</option>
                <option value="it">Italiano</option>
              </select>
            </div>

            <!-- Actions -->
            <div class="actions-buttons">
              <button type="submit" class="btn btn-primary" [disabled]="!profileForm.valid || saving">
                <i class="fas fa-spinner fa-spin" *ngIf="saving"></i>
                <i class="fas fa-save" *ngIf="!saving"></i>
                {{ saving ? 'Enregistrement…' : 'Enregistrer les modifications' }}
              </button>
              <button type="button" class="btn btn-secondary" (click)="cancel()" [disabled]="saving">
                Annuler
              </button>
            </div>
          </form>
        </div>

        <!-- Zone de danger -->
        <div class="danger-zone">
          <h2><i class="fas fa-exclamation-triangle"></i> Zone de danger</h2>
          <p>La suppression de votre profil garant est <strong>irréversible</strong>. Vous perdrez l'accès à toutes vos assignations et fonctionnalités garant.</p>

          <button class="btn btn-danger" (click)="confirmDelete()" *ngIf="!isDeleting" [disabled]="saving">
            <i class="fas fa-trash"></i> Supprimer mon profil garant
          </button>

          <div class="delete-confirm-card" *ngIf="isDeleting">
            <h4>Confirmer la suppression</h4>
            <p>Êtes-vous <strong>sûr</strong> de vouloir supprimer votre profil garant ? Cette action est irréversible.</p>
            <div class="confirm-actions">
              <button class="btn btn-danger" (click)="deleteProfile()" [disabled]="deleting">
                <i class="fas fa-spinner fa-spin" *ngIf="deleting"></i>
                <i class="fas fa-trash" *ngIf="!deleting"></i>
                {{ deleting ? 'Suppression…' : 'Oui, supprimer' }}
              </button>
              <button class="btn btn-secondary" (click)="cancelDelete()" [disabled]="deleting">
                Annuler
              </button>
            </div>
          </div>
        </div>

      </div>
    </div>
  `,
  styleUrls: ['./profile.css']
})
export class GuarantorProfileComponent implements OnInit {
  profileData: UpdateGuarantorProfileRequest & { email?: string } = {
    firstName: '',
    lastName: '',
    preferredLocale: 'fr',
    email: ''
  };
  isLoading = true;
  saving = false;
  deleting = false;
  isDeleting = false;
  error: string | null = null;
  success: string | null = null;

  constructor(
    private guarantorService: GuarantorService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadProfile();
  }

  loadProfile() {
    this.isLoading = true;
    this.error = null;
    this.success = null;

    // 1. Charger immédiatement depuis le cache local (synchrone)
    const cached = this.authService.getCurrentUserValue();
    if (cached) {
      this.profileData = {
        firstName:       cached.firstName       || '',
        lastName:        cached.lastName        || '',
        preferredLocale: cached.preferredLocale || 'fr',
        email:           cached.email           || ''
      };
      this.isLoading = false;
    }

    // 2. Rafraîchir depuis l'API pour avoir les données à jour
    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        if (user) {
          this.profileData = {
            firstName:       user.firstName       || '',
            lastName:        user.lastName        || '',
            preferredLocale: user.preferredLocale || 'fr',
            email:           user.email           || ''
          };
        }
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Erreur lors du chargement du profil:', err);
        if (!cached) {
          this.error = 'Impossible de charger votre profil. Veuillez réessayer.';
        }
        this.isLoading = false;
      }
    });
  }

  updateProfile() {
    if (this.saving) return;

    this.saving = true;
    this.error = null;
    this.success = null;

    const updateData: UpdateGuarantorProfileRequest = {
      firstName: this.profileData.firstName,
      lastName: this.profileData.lastName,
      preferredLocale: this.profileData.preferredLocale
    };

    this.guarantorService.updateProfile(updateData).subscribe({
      next: (response) => {
        this.success = 'Profil mis à jour avec succès';
        this.saving = false;
        setTimeout(() => {
          this.success = null;
        }, 5000);
      },
      error: (err) => {
        console.error('Erreur lors de la mise à jour du profil:', err);
        this.error = err.error?.message || 'Erreur lors de la mise à jour du profil. Veuillez réessayer.';
        this.saving = false;
      }
    });
  }

  confirmDelete() {
    this.isDeleting = true;
  }

  cancelDelete() {
    this.isDeleting = false;
  }

  deleteProfile() {
    if (this.deleting) return;
    this.deleting = true;
    this.error = null;

    // Soft delete — préserve les données pour les statistiques
    this.authService.softDeleteAccount('Suppression demandée depuis le profil garant').subscribe({
      next: () => {
        this.authService.logout();
        this.router.navigate(['/']);
      },
      error: (err) => {
        this.error = err.error?.message || 'Erreur lors de la suppression. Veuillez réessayer.';
        this.deleting = false;
        this.isDeleting = false;
      }
    });
  }

  cancel() {
    this.loadProfile();
  }
}

