import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { OnboardingService, OnboardingStatus, B2CertificateRequest } from '../../services/onboarding.service';
import { DialogService } from '../../services/dialog.service';

@Component({
  selector: 'app-onboarding',
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './onboarding.html',
  styleUrls: ['./onboarding.css', './b2-form.css', './confirmation.css']
})
export class OnboardingComponent implements OnInit {
  onboardingStatus: OnboardingStatus | null = null;
  isLoading = true;
  error: string | null = null;
  successMessage: string | null = null;
  isSubmitting = false;
  blockedMessage = '';
  currentUser: any = null;
  showConfirmationPage = false;

  // B2 Certificate Form
  b2Form: B2CertificateRequest = {
    filename: '',
    certificateType: ''
  };

  // Form properties for template binding
  certificateType = '';

  // Saved values for confirmation page
  savedCertificateType = '';
  savedFileName = '';

  // B2 Certificate details from backend
  b2CertificateType = '';
  b2CertificateFilename = '';

  // File upload
  selectedFile: File | null = null;
  uploadProgress = 0;

  constructor(
    private authService: AuthService,
    private onboardingService: OnboardingService,
    private router: Router,
    private route: ActivatedRoute,
    private dialogService: DialogService
  ) {}

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      if (params['blocked'] === 'true' && params['message']) {
        this.blockedMessage = params['message'];
      }
      if (params['message']) {
        this.successMessage = params['message'];
        this.hideSuccessAfterDelay();
      }
    });

    // Charger l'utilisateur actuel
    this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
    });

    // Vérifier si l'utilisateur est authentifié
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return;
    }

    // Charger le statut d'onboarding maintenant que l'utilisateur est connecté
    this.loadOnboardingStatus();
  }

  loadOnboardingStatus() {
    this.isLoading = true;
    this.error = null;

    // Charger l'utilisateur actuel
    const currentUser = this.authService.getCurrentUserValue();

    this.onboardingService.getOnboardingStatus().subscribe({
      next: (status) => {
        this.onboardingStatus = status;
        this.isLoading = false;
        
        // Récupérer les détails du diplôme B2 depuis le backend
        if (status.b2CertificateProvided) {
          this.b2CertificateType = status.b2CertificateType || '';
          this.b2CertificateFilename = status.b2CertificateFilename || '';
        }
        
        // LOGIQUE CORRECTE : Afficher toujours la page d'onboarding avec le statut approprié
        if (status.canAccessDashboard) {
          // Si l'utilisateur peut accéder au dashboard, afficher la section complétée
          this.showConfirmationPage = false;
          // L'étudiant verra la section "onboarding terminé" avec le bouton pour accéder au dashboard
        } else if (status.b2CertificateProvided && !status.b2CertificateValidated) {
          // Si le B2 a été soumis mais pas encore validé - AFFICHER LA PAGE DE CONFIRMATION
          this.showConfirmationPage = true;
          this.error = null;
        } else {
          // Par défaut, afficher le contenu onboarding (qui contient le formulaire si nécessaire)
          this.showConfirmationPage = false;
        }
      },
      error: (error) => {
        this.isLoading = false;
        
        if (error.status === 401) {
          this.router.navigate(['/login']);
        } else if (error.status === 403) {
          this.initializeOnboardingIfMissing();
        } else {
          // En cas d'erreur, vérifier si l'utilisateur a déjà soumis le B2
          // Si l'utilisateur a déjà soumis le B2 (données locales), afficher la page de confirmation
          if (this.certificateType) {
            // Sauvegarder les valeurs pour la page de confirmation
            this.savedCertificateType = this.certificateType;
            this.savedFileName = this.selectedFile ? this.selectedFile.name : 'Aucun fichier';
            this.showConfirmationPage = true;
            this.error = null;
          } else {
            // Sinon, afficher le contenu onboarding par défaut
            this.showConfirmationPage = false;
            this.error = null;
          }
          
          // Créer un statut d'onboarding par défaut
          this.onboardingStatus = {
            currentStep: 'LANGUAGE_CERTIFICATE_PENDING',
            stepDescription: 'Diplôme de langue B2 requis',
            b2CertificateProvided: this.certificateType ? true : false,
            b2CertificateValidated: false,
            canAccessDashboard: false,
            isBlocked: true,
            message: 'Soumettez votre diplôme B2 pour continuer',
            submittedAt: null,
            validatedAt: null
          };
        }
      }
    });
  }

  onFileSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      this.selectedFile = file;
      this.b2Form.filename = file.name;
      
      // Simuler l'upload progress
      this.uploadProgress = 0;
      const interval = setInterval(() => {
        this.uploadProgress += 10;
        if (this.uploadProgress >= 100) {
          clearInterval(interval);
        }
      }, 100);
    }
  }

  submitB2Certificate() {
    // Utiliser directement les propriétés du composant liées avec ngModel
    const certificateType = this.certificateType;
    const filename = this.selectedFile ? this.selectedFile.name : '';

    if (!certificateType) {
      this.error = 'Veuillez remplir tous les champs requis';
      this.hideErrorAfterDelay();
      return;
    }

    this.isSubmitting = true;
    this.error = null;

    const certificateData = {
      filename: filename,
      certificateType: certificateType
    };

    // Sauvegarder les valeurs pour la page de confirmation
    this.savedCertificateType = certificateType;
    this.savedFileName = filename || 'Aucun fichier';


    // Afficher la page de confirmation IMMÉDIATEMENT après sauvegarde des valeurs
    this.showConfirmationPage = true;
    this.successMessage = 'Diplôme B2 soumis avec succès !';
    this.isSubmitting = false;

    // Vérifier qu'un fichier a été sélectionné
    if (!this.selectedFile) {
      this.error = 'Veuillez sélectionner un fichier de certificat';
      this.showConfirmationPage = false;
      this.isSubmitting = false;
      this.hideErrorAfterDelay();
      return;
    }

    // Soumettre le diplôme B2 avec le fichier
    this.onboardingService.submitB2Certificate(certificateData, this.selectedFile).subscribe({
      next: (status) => {
        this.onboardingStatus = status;
        this.isSubmitting = false;
        
        // NE PAS rediriger automatiquement - l'utilisateur reste sur la page de confirmation
        // jusqu'à ce que l'admin valide le diplôme
      },
      error: (error) => {
        this.isSubmitting = false;
        
        // En cas d'erreur, afficher un message mais garder la page de confirmation
        this.error = error.error?.error || 'Erreur lors de la soumission au serveur';
        this.hideErrorAfterDelay();
        
        // Ne pas cacher la page de confirmation, les valeurs sont déjà sauvegardées
      }
    });
  }


  private hideErrorAfterDelay() {
    // Faire disparaître l'erreur après 5 secondes
    setTimeout(() => {
      this.error = null;
    }, 5000);
  }

  private hideSuccessAfterDelay() {
    // Faire disparaître le message de succès après 3 secondes
    setTimeout(() => {
      this.successMessage = null;
    }, 3000);
  }


  private initializeOnboardingIfMissing() {
    this.onboardingService.initializeOnboarding().subscribe({
      next: (status) => {
        this.onboardingStatus = status;
        this.error = null;
        this.successMessage = 'Profil d\'onboarding initialisé avec succès !';
        this.hideSuccessAfterDelay();
      },
      error: (error) => {
        this.error = 'Impossible d\'initialiser l\'onboarding. Veuillez contacter le support.';
      }
    });
  }

  goToDashboard() {
    // Rediriger vers le dashboard étudiant
    this.router.navigate(['/student/dashboard']);
  }

  getStepIcon(step: string): string {
    switch (step) {
      case 'ACCOUNT_CREATED':
        return 'fas fa-user-plus';
      case 'LANGUAGE_CERTIFICATE_PENDING':
        return 'fas fa-clock';
      case 'LANGUAGE_CERTIFICATE_VALIDATED':
        return 'fas fa-check-circle';
      case 'ONBOARDING_COMPLETED':
        return 'fas fa-trophy';
      default:
        return 'fas fa-circle';
    }
  }

  getStepStatus(step: string): string {
    if (!this.onboardingStatus) return 'pending';
    
    const currentStep = this.onboardingStatus.currentStep;
    const stepOrder = ['ACCOUNT_CREATED', 'LANGUAGE_CERTIFICATE_PENDING', 'LANGUAGE_CERTIFICATE_VALIDATED', 'ONBOARDING_COMPLETED'];
    
    const currentIndex = stepOrder.indexOf(currentStep);
    const stepIndex = stepOrder.indexOf(step);
    
    if (stepIndex < currentIndex) return 'completed';
    if (stepIndex === currentIndex) return 'current';
    return 'pending';
  }

  canSubmitB2(): boolean {
    // Permettre la soumission si tous les champs requis sont remplis
    return !!(this.certificateType && this.selectedFile);
  }

  isWaitingForValidation(): boolean {
    return (this.onboardingStatus?.b2CertificateProvided ?? false) && !(this.onboardingStatus?.b2CertificateValidated ?? false);
  }

  goToHome() {
    this.router.navigate(['/']);
  }

  goBack() {
    window.history.back();
  }

  logout() {
    this.authService.logout();
    this.currentUser = null;
    this.router.navigate(['/login']);
  }

  cancelSubmission() {
    this.dialogService.showCancelSubmissionConfirm().then(result => {
      if (result.confirmed) {
        this.router.navigate(['/student/dashboard']);
      }
    });
  }

  getCurrentDateTime(): string {
    const now = new Date();
    return now.toLocaleDateString('fr-FR') + ' à ' + now.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
  }

  getDisplayFilename(filename: string | undefined | null): string {
    if (!filename) {
      return 'Aucun fichier';
    }
    // Extraire uniquement le nom du fichier avant le pipe (|)
    if (filename.includes('|')) {
      return filename.split('|')[0];
    }
    return filename;
  }

  // Vérifier périodiquement le statut de validation
  checkValidationStatus() {
    if (this.showConfirmationPage) {
      this.onboardingService.getOnboardingStatus().subscribe({
        next: (status) => {
          if (status.b2CertificateValidated) {
            this.router.navigate(['/student/dashboard']);
          }
        },
        error: (error) => {
          // Gestion silencieuse des erreurs
        }
      });
    }
  }
}
