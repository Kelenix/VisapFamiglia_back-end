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
  templateUrl: './profile.html',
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

  // État pour la suppression de compte avec confirmation par mot de passe
  isPasswordConfirmVisible = false;
  confirmPassword = '';

  /** Ouvre la zone de confirmation par mot de passe (n'envoie pas encore la requête). */
  async confirmDeleteProfile() {
    const result = await this.dialogService.showConfirm({
      title: 'Supprimer mon compte',
      message: 'Cette action est irréversible.\n\nVotre compte sera désactivé, tous vos liens parent-enfant seront supprimés et vous serez déconnecté immédiatement.',
      confirmText: 'Continuer',
      cancelText: 'Annuler',
      type: 'danger'
    });
    if (result.confirmed) {
      this.openPasswordConfirm();
    }
  }

  openPasswordConfirm() {
    this.isPasswordConfirmVisible = true;
    this.confirmPassword = '';
    this.error = null;
  }

  cancelPasswordConfirm() {
    this.isPasswordConfirmVisible = false;
    this.confirmPassword = '';
  }

  deleteProfile() {
    if (!this.confirmPassword) {
      this.error = 'Veuillez confirmer votre mot de passe.';
      return;
    }
    this.isDeleting = true;
    this.error = null;
    this.parentService.deleteParentProfile(this.confirmPassword).subscribe({
      next: () => {
        this.isDeleting = false;
        // logout() appelle déjà POST /api/v1/auth/logout puis navigue vers /login
        this.authService.logout();
      },
      error: (err) => {
        this.isDeleting = false;
        this.confirmPassword = '';
        const msg = err?.error?.error || err?.error?.message;
        this.error = msg || 'Impossible de supprimer votre compte. Veuillez réessayer ou contacter l\'administration.';
      }
    });
  }
}
