import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { HeaderComponent } from '../../../components/header/header';
import { FooterComponent } from '../../../components/footer/footer';
import { AccountTypeCard } from '../../../components/ui/account-type-card/account-type-card';
import { ChildInfoCard } from '../../../components/ui/child-info-card/child-info-card';
import { AuthService, StudentRegisterRequest, ParentRegisterRequest, GuarantorRegisterRequest } from '../../../services/auth.service';
import { RegistrationStateService } from '../../../services/registration-state.service';
import { Subject, Subscription } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, filter } from 'rxjs/operators';

interface AccountType {
  title: string;
  purpose: string;
  features: string[];
  iconClass: string;
}

interface RegisterData {
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  password: string;
  confirmPassword: string;
}

interface FieldErrors {
  firstName?: string;
  lastName?: string;
  email?: string;
  phone?: string;
  password?: string;
  confirmPassword?: string;
}

interface ChildData {
  email: string;
  phone: string;
}

interface AdminData {
  accessCode: string;
}

@Component({
  selector: 'app-register',
  imports: [CommonModule, FormsModule, RouterModule, HeaderComponent, FooterComponent, AccountTypeCard, ChildInfoCard],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class RegisterComponent implements OnInit, OnDestroy {
  private emailCheckSub?: Subscription;

  constructor(
    private router: Router,
    private authService: AuthService,
    private registrationStateService: RegistrationStateService
  ) {}

  ngOnInit(): void {
    this.emailCheckSub = this.emailCheck$.pipe(
      debounceTime(500),
      distinctUntilChanged(),
      filter(email => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)),
      switchMap(email => {
        this.emailCheckLoading = true;
        return this.authService.checkEmailExists(email);
      })
    ).subscribe({
      next: (res) => {
        this.emailCheckLoading = false;
        if (res.exists) {
          this.fieldErrors.email = 'Cet email est déjà utilisé. Veuillez en choisir un autre.';
        } else if (this.fieldErrors.email === 'Cet email est déjà utilisé. Veuillez en choisir un autre.') {
          // Effacer uniquement l'erreur de doublon, pas d'autres erreurs de format
          this.fieldErrors.email = undefined;
        }
      },
      error: () => {
        this.emailCheckLoading = false;
      }
    });
  }

  ngOnDestroy(): void {
    this.emailCheckSub?.unsubscribe();
  }

  onEmailBlur(): void {
    const email = this.registerData.email?.trim();
    if (email) {
      this.emailCheck$.next(email);
    }
  }
  
  showPassword = false;
  showConfirmPassword = false;
  passwordStrength: 0 | 1 | 2 | 3 = 0;  // 0=vide 1=faible 2=moyen 3=fort

  onPasswordInput() {
    this.passwordStrength = this.calcStrength(this.registerData.password);
  }

  private calcStrength(pw: string): 0 | 1 | 2 | 3 {
    if (!pw) return 0;
    let score = 0;
    if (pw.length >= 8) score++;
    if (/[A-Z]/.test(pw)) score++;
    if (/[0-9]/.test(pw)) score++;
    if (/[^A-Za-z0-9]/.test(pw)) score++;
    if (score <= 1) return 1;
    if (score === 2 || score === 3) return 2;
    return 3;
  }

  get strengthLabel(): string {
    return ['', 'Faible', 'Moyen', 'Fort'][this.passwordStrength];
  }

  get strengthClass(): string {
    return ['', 'weak', 'medium', 'strong'][this.passwordStrength];
  }
  selectedAccountType: number = 0;
  children: ChildData[] = [];
  isLoading = false;
  error: string | null = null;
  fieldErrors: FieldErrors = {};
  emailCheckLoading = false;
  private emailCheck$ = new Subject<string>();
  
  adminData: AdminData = {
    accessCode: ''
  };
  
  registerData: RegisterData = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    password: '',
    confirmPassword: ''
  };

  accountTypes: AccountType[] = [
    {
      title: 'ÉTUDIANT(E)',
      purpose: 'Pour les étudiants qui veulent étudier en Italie',
      features: [
        'Gestion des documents et du processus de visa',
        'Communication avec les agents VisApp et garants financiers',
        'Suivi de votre dossier en temps réel'
      ],
      iconClass: 'fas fa-graduation-cap'
    },
    {
      title: 'PARENT/TUTEUR',
      purpose: 'Pour suivre la procédure de votre enfant',
      features: [
        'Accès aux documents et notifications',
        'Communication avec les agents et garants',
        'Suivi du dossier de votre enfant'
      ],
      iconClass: 'fas fa-user'
    },
    {
      title: 'CONSEILLER/GARANT(E)',
      purpose: 'Pour fournir des garanties financières',
      features: [
        'Gestion des garanties financières',
        'Communication avec les étudiants',
        'Validation financière'
      ],
      iconClass: 'fas fa-users'
    },
    {
      title: 'ÉTABLISSEMENT/STRUCTURE',
      purpose: 'Pour les universités, centres linguistiques, etc.',
      features: [
        'Proposition de garantie financière et caution d\'études',
        'Communication avec les étudiants via un canal sécurisé',
        'Accès à la communauté de la plateforme'
      ],
      iconClass: 'fas fa-university'
    },
    {
      title: 'ADMINISTRATEUR',
      purpose: 'Gestion complète du système (accès restreint)',
      features: [
        'Gestion complète du système',
        'Validation des documents',
        'Validation et activation des comptes'
      ],
      iconClass: 'fas fa-shield-alt'
    }
  ];

  selectAccountType(index: number) {
    this.selectedAccountType = index;
    // Réinitialiser les données spécifiques quand on change de type de compte
    this.children = [];
    this.resetAdminData();
  }

  isParentTutorSelected(): boolean {
    return this.accountTypes[this.selectedAccountType]?.title === 'PARENT/TUTEUR';
  }

  isAdministratorSelected(): boolean {
    return this.accountTypes[this.selectedAccountType]?.title === 'ADMINISTRATEUR';
  }

  resetAdminData() {
    this.adminData = {
      accessCode: ''
    };
  }

  addChild() {
    if (this.children.length < 5) {
      this.children.push({
        email: '',
        phone: ''
      });
    }
  }

  updateChild(index: number, childData: ChildData) {
    this.children[index] = childData;
  }

  removeChild(index: number) {
    this.children.splice(index, 1);
  }

  togglePassword() {
    this.showPassword = !this.showPassword;
  }

  toggleConfirmPassword() {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  onSubmit() {
    if (!this.validateForm()) {
      return;
    }

    this.isLoading = true;
    this.error = null;

    const accountType = this.accountTypes[this.selectedAccountType].title;

    // Stocker les mots de passe + email étudiant dans le service (jamais dans l'URL)
    const firstChildEmail = this.isParentTutorSelected() && this.children.length > 0
      ? this.children[0].email
      : undefined;
    this.registrationStateService.set(
      this.registerData.password,
      this.registerData.confirmPassword,
      firstChildEmail
    );

    // Ne passer que les données non-sensibles en queryParams
    this.router.navigate(['/conditions'], {
      queryParams: {
        type: accountType,
        firstName: this.registerData.firstName,
        lastName: this.registerData.lastName,
        email: this.registerData.email,
        phone: this.registerData.phone
      }
    });
  }

  validateForm(): boolean {
    // Conserver l'erreur async d'email doublon avant de réinitialiser
    const emailTakenError = this.fieldErrors.email === 'Cet email est déjà utilisé. Veuillez en choisir un autre.'
      ? this.fieldErrors.email : undefined;
    // Réinitialiser les erreurs
    this.fieldErrors = {};
    this.error = null;

    let isValid = true;

    // Validation du prénom
    if (!this.registerData.firstName?.trim()) {
      this.fieldErrors.firstName = 'Le prénom est obligatoire';
      isValid = false;
    }

    // Validation du nom
    if (!this.registerData.lastName?.trim()) {
      this.fieldErrors.lastName = 'Le nom est obligatoire';
      isValid = false;
    }

    // Validation de l'email
    if (!this.registerData.email?.trim()) {
      this.fieldErrors.email = 'L\'email est obligatoire';
      isValid = false;
    } else {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRegex.test(this.registerData.email)) {
        this.fieldErrors.email = 'Veuillez entrer une adresse email valide';
        isValid = false;
      } else if (emailTakenError) {
        // L'email est déjà signalé comme pris par la vérification async — bloquer la soumission
        this.fieldErrors.email = emailTakenError;
        isValid = false;
      }
    }

    // Validation du téléphone
    if (!this.registerData.phone?.trim()) {
      this.fieldErrors.phone = 'Le téléphone est obligatoire';
      isValid = false;
    }

    // Validation du mot de passe
    if (!this.registerData.password?.trim()) {
      this.fieldErrors.password = 'Le mot de passe est obligatoire';
      isValid = false;
    } else {
      const pw = this.registerData.password;
      if (pw.length < 8) {
        this.fieldErrors.password = 'Minimum 8 caractères requis';
        isValid = false;
      } else if (!/[A-Z]/.test(pw)) {
        this.fieldErrors.password = 'Au moins une lettre majuscule requise';
        isValid = false;
      } else if (!/[a-z]/.test(pw)) {
        this.fieldErrors.password = 'Au moins une lettre minuscule requise';
        isValid = false;
      } else if (!/[0-9]/.test(pw)) {
        this.fieldErrors.password = 'Au moins un chiffre requis';
        isValid = false;
      } else if (!/[^A-Za-z0-9]/.test(pw)) {
        this.fieldErrors.password = 'Au moins un caractère spécial requis (!@#$%...)';
        isValid = false;
      }
    }

    // Validation de la confirmation du mot de passe
    if (!this.registerData.confirmPassword?.trim()) {
      this.fieldErrors.confirmPassword = 'La confirmation du mot de passe est obligatoire';
      isValid = false;
    } else if (this.registerData.password !== this.registerData.confirmPassword) {
      this.fieldErrors.confirmPassword = 'Les mots de passe ne correspondent pas';
      isValid = false;
    }

    // Validation spécifique aux parents/tuteurs
    if (this.isParentTutorSelected() && this.children.length === 0) {
      this.error = 'Veuillez ajouter au moins un enfant pour un compte parent/tuteur';
      isValid = false;
    }

    // Validation spécifique aux administrateurs
    if (this.isAdministratorSelected() && !this.adminData.accessCode) {
      this.error = 'Le code d\'accès administrateur est requis';
      isValid = false;
    }

    return isValid;
  }
}
