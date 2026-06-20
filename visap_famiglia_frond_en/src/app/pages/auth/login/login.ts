import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router, ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { Subject, Subscription } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, catchError } from 'rxjs/operators';
import { of } from 'rxjs';
import { HeaderComponent } from '../../../components/header/header';
import { FooterComponent } from '../../../components/footer/footer';
import { AuthService, LoginRequest } from '../../../services/auth.service';
import { environment } from '../../../../environments/environment';

interface LoginData {
  email: string;
  password: string;
  secretCode?: string;
  remember: boolean;
}

@Component({
  selector: 'app-login',
  imports: [CommonModule, FormsModule, RouterModule, HeaderComponent, FooterComponent],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class LoginComponent implements OnInit, OnDestroy {
  showPassword = false;
  isLoading = false;
  error: string | null = null;
  successMessage: string | null = null;
  isLoggedIn = false;
  currentUser: any = null;
  isAgentDetected = false;
  isCheckingRole = false;

  loginData: LoginData = {
    email: '',
    password: '',
    secretCode: '',
    remember: false
  };

  private emailCheck$ = new Subject<string>();
  private emailCheckSub: Subscription | null = null;

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    private http: HttpClient
  ) {}

  ngOnDestroy() {
    if (this.emailCheckSub) {
      this.emailCheckSub.unsubscribe();
    }
  }

  ngOnInit() {
    // Auto-détection du rôle agent via debounce sur le champ email
    this.emailCheckSub = this.emailCheck$.pipe(
      debounceTime(400),
      distinctUntilChanged(),
      switchMap(email => {
        // Vérifier que l'email est valide avant d'appeler l'API
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!email || !emailRegex.test(email)) {
          this.isAgentDetected = false;
          this.isCheckingRole = false;
          return of(null);
        }
        this.isCheckingRole = true;
        return this.authService.checkRole(email).pipe(
          catchError(() => {
            this.isCheckingRole = false;
            return of(null);
          })
        );
      })
    ).subscribe(result => {
      this.isCheckingRole = false;
      if (result) {
        this.isAgentDetected = result.isAgent;
        if (!result.isAgent) {
          // Réinitialiser le code secret si ce n'est pas un agent
          this.loginData.secretCode = '';
        }
      }
    });

    // Vérifier si l'utilisateur est déjà connecté
    if (this.authService.isAuthenticated()) {
      const user = this.authService.getCurrentUserValue();
      if (user) {
        if (this.authService.isStudent()) {
          this.checkStudentOnboardingStatus();
        } else if (this.authService.isAdmin()) {
          this.router.navigate(['/admin']);
        } else if (this.authService.isAgent()) {
          this.router.navigate(['/agent']);
        } else if (this.authService.isParent()) {
          this.router.navigate(['/parent/dashboard']);
        } else if (this.authService.isGuarantor()) {
          this.router.navigate(['/guarantor/dashboard']);
        } else {
          this.router.navigate(['/']);
        }
        return;
      }
    }
    
    // Si pas connecté, écouter les changements d'utilisateur
    this.authService.currentUser$.subscribe(user => {
      if (user && this.authService.isAuthenticated()) {
        this.isLoggedIn = true;
        this.currentUser = user;
      } else {
        this.isLoggedIn = false;
        this.currentUser = null;
      }
    });

    this.route.queryParams.subscribe(params => {
      if (params['message']) {
        this.successMessage = params['message'];
        // Faire disparaître le message après 5 secondes
        setTimeout(() => {
          this.successMessage = null;
        }, 5000);
      }
      
      if (params['error']) {
        this.error = params['error'];
        // Faire disparaître l'erreur après 5 secondes
        setTimeout(() => {
          this.error = null;
        }, 5000);
      }
    });

  }

  togglePassword() {
    this.showPassword = !this.showPassword;
  }

  onEmailChange() {
    this.error = null;
    // Émettre l'email pour la vérification auto du rôle agent
    this.emailCheck$.next(this.loginData.email);
  }

  logout() {
    this.authService.logout();
    this.isLoggedIn = false;
    this.currentUser = null;
    this.router.navigate(['/login']);
  }


  onSubmit() {
    if (!this.loginData.email || !this.loginData.password) {
      this.error = 'Veuillez remplir tous les champs';
      return;
    }

    // Si un agent est détecté, vérifier que le code secret est fourni
    if (this.isAgentDetected && !this.loginData.secretCode) {
      this.error = 'Veuillez entrer votre code d\'accès Agent VISA';
      return;
    }

    this.isLoading = true;
    this.error = null;

    const loginRequest: LoginRequest = {
      email: this.loginData.email,
      password: this.loginData.password
    };

    // Si un agent est détecté, FORCER l'utilisation de l'endpoint agent
    if (this.isAgentDetected) {
      if (!this.loginData.secretCode) {
        this.isLoading = false;
        this.error = 'Veuillez entrer votre code d\'accès Agent VISA';
        return;
      }
      
      // Utiliser uniquement l'endpoint agent pour les agents
      this.authService.loginAgent(loginRequest, this.loginData.secretCode).subscribe({
        next: (response) => {
          this.isLoading = false;
          
          // Rediriger selon le rôle de l'utilisateur
          if (this.authService.isStudent()) {
            this.checkStudentOnboardingStatus();
          } else if (this.authService.isAdmin()) {
            this.router.navigate(['/admin']);
          } else if (this.authService.isAgent()) {
            this.router.navigate(['/agent']);
          } else if (this.authService.isParent()) {
            this.router.navigate(['/parent/dashboard']);
          } else if (this.authService.isGuarantor()) {
            this.router.navigate(['/guarantor/dashboard']);
          } else {
            this.router.navigate(['/']);
          }
        },
        error: (error) => {
          this.isLoading = false;
          const agentMsg = (error.error?.message || '').toString();

          if (error.status === 401) {
            if (agentMsg.toLowerCase().includes('code secret') || agentMsg.toLowerCase().includes('secret')) {
              this.error = 'Code d\'accès Agent VISA incorrect.';
            } else {
              this.error = 'Email, mot de passe ou code d\'accès incorrect.';
            }
          } else if (error.status === 0) {
            this.error = 'Impossible de se connecter au serveur. Vérifiez votre connexion internet.';
          } else {
            this.error = 'Une erreur est survenue. Veuillez réessayer.';
          }
        }
      });
      return;
    }

    // Pour les non-agents, utiliser l'endpoint standard
    this.authService.login(loginRequest).subscribe({
      next: (response) => {
        this.isLoading = false;
        
        // Rediriger selon le rôle de l'utilisateur
        if (this.authService.isStudent()) {
          this.checkStudentOnboardingStatus();
        } else if (this.authService.isAdmin()) {
          this.router.navigate(['/admin']);
        } else if (this.authService.isParent()) {
          this.router.navigate(['/parent/dashboard']);
        } else if (this.authService.isGuarantor()) {
          this.router.navigate(['/guarantor/dashboard']);
        } else {
          this.router.navigate(['/']);
        }
      },
      error: (error) => {
        this.isLoading = false;
        const msg = (error.error?.message || '').toString();

        if (error.status === 401 && msg === 'ACCOUNT_PENDING_VALIDATION') {
          this.error = 'Votre compte est en cours de vérification par l\'administration. Vous serez notifié par email dès qu\'il sera activé.';
        } else if (error.status === 401 && msg.toLowerCase().includes('agent')) {
          // L'étudiant/parent essaie de se connecter avec un compte agent → afficher le champ code
          this.isAgentDetected = true;
          this.error = 'Ce compte nécessite un code d\'accès Agent VISA. Veuillez entrer votre code d\'accès.';
        } else if (error.status === 401) {
          this.error = 'Email ou mot de passe incorrect.';
        } else if (error.status === 0) {
          this.error = 'Impossible de se connecter au serveur. Vérifiez votre connexion internet.';
        } else {
          this.error = 'Une erreur est survenue. Veuillez réessayer.';
        }
      }
    });
  }

  /**
   * Vérifie le statut d'onboarding de l'étudiant pour décider de la redirection
   */
  private checkStudentOnboardingStatus() {
    this.http.get<any>(`${environment.apiUrl}/student/dashboard/access-check`).subscribe({
      next: (response) => {
        if (response.canAccess) {
          this.router.navigate(['/student/dashboard']);
        } else {
          this.router.navigate(['/onboarding']);
        }
      },
      error: () => {
        // En cas d'erreur réseau, utiliser window.location pour éviter les guards
        // et briser toute boucle de navigation potentielle
        this.router.navigate(['/onboarding']);
      }
    });
  }
}
