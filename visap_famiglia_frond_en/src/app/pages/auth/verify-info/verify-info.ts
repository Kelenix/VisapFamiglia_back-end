import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router, ActivatedRoute } from '@angular/router';
import { BackButton } from '../../../components/ui/back-button/back-button';
import { AuthService, StudentRegisterRequest, ParentRegisterRequest, GuarantorRegisterRequest } from '../../../services/auth.service';
import { RegistrationStateService } from '../../../services/registration-state.service';

interface AccountInfo {
  accountType: string;
  email: string;
  firstName: string;
  lastName: string;
  phone: string;
}

@Component({
  selector: 'app-verify-info',
  imports: [CommonModule, FormsModule, RouterModule, BackButton],
  templateUrl: './verify-info.html',
  styleUrl: './verify-info.css'
})
export class VerifyInfoComponent implements OnInit, OnDestroy {
  accountInfo: AccountInfo = {
    accountType: 'ÉTUDIANT(E)',
    email: '',
    firstName: '',
    lastName: '',
    phone: ''
  };

  // Champs complémentaires étudiant
  studentExtra = {
    birthDate: '',
    birthCountry: '',
    visaDepositCountry: 'Italy',
    currentStudyLevel: ''
  };

  // Champs complémentaires parent
  parentExtra = {
    studentEmail: ''
  };

  // Champs complémentaires garant
  guarantorExtra = {
    organization: '',
    position: '',
    experience: ''
  };

  isLoading = false;
  error: string | null = null;

  studyLevels = ['Terminale', 'Licence 1', 'Licence 2', 'Licence 3', 'Master 1', 'Master 2', 'Doctorat', 'BTS', 'DUT', 'Autre'];

  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private authService: AuthService,
    private registrationStateService: RegistrationStateService
  ) {}

  ngOnInit() {
    // Vérifier que les mots de passe sont bien présents dans le service
    const state = this.registrationStateService.get();
    if (!state) {
      // Si l'utilisateur arrive ici sans passer par le flow normal, le renvoyer au début
      this.router.navigate(['/register']);
      return;
    }

    // Auto-remplir l'email de l'étudiant à lier (saisi dans le formulaire précédent)
    if (state.studentEmail) {
      this.parentExtra.studentEmail = state.studentEmail;
    }

    this.route.queryParams.subscribe(params => {
      if (params['accountType']) this.accountInfo.accountType = params['accountType'];
      if (params['email'])       this.accountInfo.email     = params['email'];
      if (params['firstName'])   this.accountInfo.firstName = params['firstName'];
      if (params['lastName'])    this.accountInfo.lastName  = params['lastName'];
      if (params['phone'])       this.accountInfo.phone     = params['phone'];
    });
  }

  ngOnDestroy() {
    // Nettoyer le state des mots de passe quand on quitte la page
    this.registrationStateService.clear();
  }

  get fullName(): string {
    return `${this.accountInfo.firstName} ${this.accountInfo.lastName}`.trim();
  }

  isStudent(): boolean    { return this.accountInfo.accountType === 'ÉTUDIANT(E)'; }
  isParent(): boolean     { return this.accountInfo.accountType === 'PARENT/TUTEUR'; }
  isGuarantor(): boolean  { return this.accountInfo.accountType === 'CONSEILLER/GARANT(E)'; }

  goBack() {
    this.router.navigate(['/conditions'], {
      queryParams: {
        type: this.accountInfo.accountType,
        firstName: this.accountInfo.firstName,
        lastName: this.accountInfo.lastName,
        email: this.accountInfo.email,
        phone: this.accountInfo.phone
      }
    });
  }

  validateForm(): boolean {
    const passwords = this.registrationStateService.get();
    if (!passwords?.password || !passwords?.confirmPassword) {
      this.error = 'Session expirée. Veuillez recommencer l\'inscription.';
      return false;
    }

    if (this.isStudent()) {
      if (!this.studentExtra.birthDate) {
        this.error = 'La date de naissance est obligatoire.';
        return false;
      }
      if (!this.studentExtra.birthCountry.trim()) {
        this.error = 'Le pays de naissance est obligatoire.';
        return false;
      }
      if (!this.studentExtra.currentStudyLevel) {
        this.error = 'Le niveau d\'études actuel est obligatoire.';
        return false;
      }
    }

    if (this.isParent() && !this.parentExtra.studentEmail.trim()) {
      this.error = 'L\'email de l\'étudiant à lier est obligatoire.';
      return false;
    }

    return true;
  }

  createAccount() {
    if (!this.validateForm()) return;

    this.isLoading = true;
    this.error = null;

    const passwords = this.registrationStateService.get()!;
    const { firstName, lastName } = this.accountInfo;

    if (this.isStudent()) {
      this.registerStudent(firstName, lastName, passwords.password, passwords.confirmPassword);
    } else if (this.isParent()) {
      this.registerParent(firstName, lastName, passwords.password, passwords.confirmPassword);
    } else if (this.isGuarantor()) {
      this.registerGuarantor(firstName, lastName, passwords.password, passwords.confirmPassword);
    } else if (this.accountInfo.accountType === 'ÉTABLISSEMENT/STRUCTURE') {
      this.registerStructure(firstName, lastName, passwords.password, passwords.confirmPassword);
    } else if (this.accountInfo.accountType === 'ADMINISTRATEUR') {
      this.registerAdmin(firstName, lastName, passwords.password, passwords.confirmPassword);
    } else {
      this.error = 'Type de compte non supporté';
      this.isLoading = false;
    }
  }

  private registerStudent(firstName: string, lastName: string, password: string, confirmPassword: string) {
    const studentData: StudentRegisterRequest = {
      email: this.accountInfo.email,
      password,
      confirmPassword,
      firstName,
      lastName,
      phone: this.accountInfo.phone,
      birthDate: this.studentExtra.birthDate,
      birthCountry: this.studentExtra.birthCountry,
      visaDepositCountry: this.studentExtra.visaDepositCountry,
      currentStudyLevel: this.studentExtra.currentStudyLevel,
      preferredLanguage: 'French',
      languageCertificate: {
        filename: '',
        certificateType: 'DELF',
        level: 'B2',
        score: ''
      }
    };

    this.authService.registerStudent(studentData).subscribe({
      next: () => {
        this.isLoading = false;
        this.registrationStateService.clear();
        this.router.navigate(['/onboarding'], {
          queryParams: { message: 'Compte créé avec succès ! Veuillez soumettre votre diplôme B2.' }
        });
      },
      error: (error) => this.handleError(error)
    });
  }

  private registerParent(firstName: string, lastName: string, password: string, confirmPassword: string) {
    const parentData: ParentRegisterRequest = {
      email: this.accountInfo.email,
      password,
      confirmPassword,
      firstName,
      lastName,
      phone: this.accountInfo.phone,
      relationshipWithStudent: 'Parent',
      studentEmail: this.parentExtra.studentEmail
    };

    this.authService.registerParent(parentData).subscribe({
      next: () => {
        this.isLoading = false;
        this.registrationStateService.clear();
        this.router.navigate(['/login'], {
          queryParams: { message: 'Compte créé avec succès ! Veuillez vous connecter pour continuer.' }
        });
      },
      error: (error) => this.handleError(error)
    });
  }

  private registerGuarantor(firstName: string, lastName: string, password: string, confirmPassword: string) {
    const guarantorData: GuarantorRegisterRequest = {
      email: this.accountInfo.email,
      password,
      confirmPassword,
      firstName,
      lastName,
      phone: this.accountInfo.phone,
      organization: this.guarantorExtra.organization,
      position: this.guarantorExtra.position,
      experience: this.guarantorExtra.experience
    };

    this.authService.registerGuarantor(guarantorData).subscribe({
      next: (response: any) => {
        this.isLoading = false;
        this.registrationStateService.clear();
        const message = response?.message || 'Compte garant créé. Il sera activé par un administrateur.';
        this.router.navigate(['/login'], { queryParams: { message } });
      },
      error: (error) => this.handleError(error)
    });
  }

  private registerStructure(firstName: string, lastName: string, password: string, confirmPassword: string) {
    const structureData = {
      email: this.accountInfo.email,
      password,
      confirmPassword,
      firstName,
      lastName,
      phone: this.accountInfo.phone,
      roles: ['ROLE_STRUCTURE']
    };

    this.authService.register(structureData).subscribe({
      next: () => {
        this.isLoading = false;
        this.registrationStateService.clear();
        this.router.navigate(['/login'], {
          queryParams: { message: 'Compte structure créé avec succès ! Veuillez vous connecter.' }
        });
      },
      error: (error) => this.handleError(error)
    });
  }

  private registerAdmin(firstName: string, lastName: string, password: string, confirmPassword: string) {
    const adminData = {
      email: this.accountInfo.email,
      password,
      confirmPassword,
      firstName,
      lastName,
      phone: this.accountInfo.phone,
      roles: ['ROLE_ADMIN']
    };

    this.authService.register(adminData).subscribe({
      next: () => {
        this.isLoading = false;
        this.registrationStateService.clear();
        this.router.navigate(['/login'], {
          queryParams: { message: 'Compte administrateur créé ! Veuillez vous connecter.' }
        });
      },
      error: (error) => this.handleError(error)
    });
  }

  private handleError(error: any) {
    this.isLoading = false;
    if (error.status === 400) {
      this.error = `Erreur de validation: ${error.error?.message || error.error?.error || 'Données invalides'}`;
    } else if (error.status === 409) {
      this.error = 'Un compte avec cet email existe déjà.';
    } else if (error.status === 0) {
      this.error = 'Impossible de se connecter au serveur. Vérifiez que le backend est démarré sur le port 8087.';
    } else {
      this.error = `Erreur lors de la création du compte (${error.status}). Veuillez réessayer.`;
    }
  }
}
