import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { StudentService, StudentProfile } from '../../../services/student.service';
import { AuthService } from '../../../services/auth.service';
import { StudentNavComponent } from '../../../components/student-nav/student-nav';
import { ReferenceDataService, Country, EducationLevel } from '../../../services/reference-data.service';
import { ChangePasswordComponent } from '../../../components/change-password/change-password';
import { UserPreferencesComponent } from '../../../components/user-preferences/user-preferences';

@Component({
  selector: 'app-student-profile',
  imports: [CommonModule, FormsModule, RouterModule, StudentNavComponent, ChangePasswordComponent, UserPreferencesComponent],
  templateUrl: './profile.html',
  styleUrl: './profile.css'
})
export class StudentProfileComponent implements OnInit {
  isLoading = false;
  isSaving = false;
  isDeleting = false;
  showDeleteModal = false;
  confirmPassword = '';
  error: string | null = null;
  success: string | null = null;
  
  profile: StudentProfile | null = null;
  private originalProfile: StudentProfile | null = null;
  currentUser: any = null;
  
  // Données de référence
  countries: Country[] = [];
  educationLevels: EducationLevel[] = [];
  languageCertificateTypes: any[] = [];
  languageLevels: any[] = [
    { code: 'A1', name: 'Débutant' },
    { code: 'A2', name: 'Élémentaire' },
    { code: 'B1', name: 'Intermédiaire' },
    { code: 'B2', name: 'Intermédiaire avancé' },
    { code: 'C1', name: 'Avancé' },
    { code: 'C2', name: 'Maîtrise' }
  ];
  referenceDataLoaded = false;

  constructor(
    private studentService: StudentService,
    private authService: AuthService,
    private referenceDataService: ReferenceDataService
  ) {}

  ngOnInit() {
    this.loadUserData();
    this.loadProfile();
    this.loadReferenceData();
  }

  private loadUserData() {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
      console.log('Profile - Current user:', user);
      console.log('Profile - Is student:', this.authService.isStudent());
      console.log('Profile - User roles:', user?.roles);
    });
  }

  loadProfile() {
    this.isLoading = true;
    this.error = null;

    console.log('Chargement du profil étudiant...');
    this.studentService.getProfile().subscribe({
      next: (profile) => {
        console.log('Profil chargé avec succès:', profile);
        this.profile = profile;
        this.originalProfile = { ...profile };
        this.isLoading = false;
      },
      error: (error) => {
        this.isLoading = false;
        console.error('Erreur profil:', error);
        console.error('Détails de l\'erreur:', error.status, error.message);
        
        if (error.status === 404) {
          this.error = 'Aucun profil étudiant trouvé. Veuillez contacter l\'administrateur pour créer votre profil.';
        } else if (error.status === 401) {
          this.error = 'Session expirée. Veuillez vous reconnecter.';
        } else if (error.status === 403) {
          this.error = 'Accès refusé. Vous devez être un étudiant pour accéder à cette page.';
        } else {
          this.error = 'Erreur lors du chargement du profil. Veuillez réessayer.';
        }
      }
    });
  }

  /**
   * Sauvegarde les modifications du profil
   */
  saveProfile() {
    if (!this.profile) return;

    this.isSaving = true;
    this.error = null;
    this.success = null;

    this.studentService.updateProfile(this.profile).subscribe({
      next: (updatedProfile) => {
        this.profile = updatedProfile;
        this.originalProfile = { ...updatedProfile };
        this.isSaving = false;
        this.success = 'Profil mis à jour avec succès';
        
        // Masquer le message de succès après 3 secondes
        setTimeout(() => {
          this.success = null;
        }, 3000);
      },
      error: (error) => {
        this.isSaving = false;
        this.error = 'Erreur lors de la mise à jour du profil';
        console.error('Erreur mise à jour profil:', error);
      }
    });
  }

  /**
   * Annule les modifications
   */
  cancelChanges() {
    this.loadProfile();
  }

  /**
   * Vérifie si le profil a été modifié
   */
  hasChanges(): boolean {
    if (!this.profile || !this.originalProfile) return false;
    return JSON.stringify(this.profile) !== JSON.stringify(this.originalProfile);
  }

  /**
   * Retourne le nom complet de l'étudiant
   */
  getFullName(): string {
    if (this.profile) {
      return `${this.profile.firstName} ${this.profile.lastName}`;
    }
    if (this.currentUser) {
      return `${this.currentUser.firstName} ${this.currentUser.lastName}`;
    }
    return 'Étudiant';
  }

  /**
   * Retourne l'email de l'étudiant
   */
  getEmail(): string {
    return this.profile?.email || this.currentUser?.email || '';
  }

  /**
   * Crée un profil étudiant pour l'utilisateur connecté
   */
  createProfile() {
    this.isLoading = true;
    this.error = null;

    // Pour l'instant, on redirige vers l'onboarding qui créera le profil
    // Dans une implémentation complète, on pourrait appeler un endpoint spécifique
    console.log('Redirection vers l\'onboarding pour créer le profil...');
    window.location.href = '/onboarding';
  }


  /**
   * Charge les données de référence (pays, niveaux d'études, certificats de langue, etc.) depuis la base de données
   */
  private loadReferenceData() {
    this.referenceDataLoaded = false;

    // Seules les pays sont chargés depuis la DB — les autres listes sont statiques
    this.referenceDataService.getCountries().subscribe({
      next: (countries) => {
        this.countries = countries;
        this.referenceDataLoaded = true;
      },
      error: () => {
        // En cas d'erreur réseau, on continue avec les selects activés
        this.referenceDataLoaded = true;
      }
    });
  }

  /**
   * Affiche la modal de confirmation de suppression
   */
  confirmDeleteProfile() {
    this.showDeleteModal = true;
    this.confirmPassword = '';
  }

  /**
   * Annule la suppression
   */
  cancelDelete() {
    this.showDeleteModal = false;
    this.confirmPassword = '';
  }

  /**
   * Suppression logique (soft delete) du compte étudiant — confirmation par mot de passe requise.
   * Les données sont conservées pour les statistiques et l'audit.
   */
  deleteProfile() {
    if (!this.confirmPassword) {
      this.error = 'Veuillez confirmer votre mot de passe.';
      return;
    }
    this.isDeleting = true;
    this.error = null;
    this.success = null;

    this.authService.softDeleteAccount(this.confirmPassword, 'Suppression demandée depuis le profil étudiant').subscribe({
      next: () => {
        this.isDeleting = false;
        this.showDeleteModal = false;
        this.confirmPassword = '';
        this.success = 'Votre compte a été supprimé. Vous allez être déconnecté.';
        setTimeout(() => {
          this.authService.logout();
          window.location.href = '/';
        }, 2500);
      },
      error: (error) => {
        this.isDeleting = false;
        this.confirmPassword = '';
        const msg = error?.error?.error || error?.error?.message || 'Erreur lors de la suppression du compte.';
        this.error = msg;
        console.error('Erreur suppression compte:', error);
      }
    });
  }
}
