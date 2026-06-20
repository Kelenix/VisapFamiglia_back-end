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
  templateUrl: './profile.html',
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
  confirmPassword = '';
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
    this.confirmPassword = '';
  }

  cancelDelete() {
    this.isDeleting = false;
    this.confirmPassword = '';
  }

  deleteProfile() {
    if (this.deleting) return;
    if (!this.confirmPassword) {
      this.error = 'Veuillez confirmer votre mot de passe.';
      return;
    }
    this.deleting = true;
    this.error = null;

    // Soft delete — confirmation par mot de passe, puis préserve les données pour les statistiques
    this.authService.softDeleteAccount(this.confirmPassword, 'Suppression demandée depuis le profil garant').subscribe({
      next: () => {
        this.authService.logout();
        this.router.navigate(['/']);
      },
      error: (err) => {
        this.error = err.error?.error || err.error?.message || 'Erreur lors de la suppression. Veuillez réessayer.';
        this.deleting = false;
        this.confirmPassword = '';
      }
    });
  }

  cancel() {
    this.loadProfile();
  }
}

