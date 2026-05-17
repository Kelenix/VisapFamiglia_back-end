import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { StudentService, StudentProfile, MinorStatusResponse, WelcomeMessage, DashboardData, DashboardAccess } from '../../../services/student.service';
import { AuthService } from '../../../services/auth.service';
import { StudentNavComponent } from '../../../components/student-nav/student-nav';
import { MessagingService } from '../../../services/messaging.service';
import { NotificationService } from '../../../services/notification.service';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-student-dashboard',
  imports: [CommonModule, RouterModule, FormsModule, StudentNavComponent],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class StudentDashboardComponent implements OnInit, OnDestroy {
  isLoading = true;
  error: string | null = null;
  
  // Données du dashboard
  profile: StudentProfile | null = null;
  minorStatus: MinorStatusResponse | null = null;
  welcomeMessage: WelcomeMessage | null = null;
  dashboardData: DashboardData | null = null;
  dashboardAccess: DashboardAccess | null = null;
  
  // État de l'utilisateur
  currentUser: any = null;
  isStudent = false;

  // Compteurs pour les badges
  unreadMessageCount = 0;
  unreadNotificationCount = 0;
  unreadDossierNotificationCount = 0;
  private updateInterval: any = null;

  // Statut de la messagerie
  messagingActivated = false;
  showActivationModal = false;
  activationCode = '';
  activationError: string | null = null;
  isActivating = false;

  // Structures (types d'institutions)
  institutionTypes: any[] = [];
  isLoadingStructures = false;

  // Contrôle de l'affichage du message d'onboarding
  showOnboardingStatus = false;
  private onboardingStatusTimeout: any = null;
  private readonly ONBOARDING_STATUS_KEY = 'onboarding_status_dismissed';

  constructor(
    private studentService: StudentService,
    private authService: AuthService,
    private router: Router,
    private messagingService: MessagingService,
    private notificationService: NotificationService
  ) {}

  ngOnInit() {
    this.loadUserData();
    this.checkAccessAndLoadDashboard();
    // Charger les compteurs immédiatement
    this.loadUnreadCounts();
    // Charger le statut de la messagerie
    this.loadMessagingStatus();
    // Charger les structures
    this.loadInstitutionTypes();
    // Vérifier si le message d'onboarding a déjà été masqué
    this.checkOnboardingStatusDismissed();
    // Mettre à jour les compteurs toutes les 30 secondes
    this.updateInterval = setInterval(() => {
      this.loadUnreadCounts();
    }, 30000);
  }

  ngOnDestroy() {
    if (this.updateInterval) {
      clearInterval(this.updateInterval);
    }
    if (this.onboardingStatusTimeout) {
      clearTimeout(this.onboardingStatusTimeout);
    }
  }

  /**
   * Charge les compteurs de messages et notifications non lus
   */
  loadUnreadCounts(): void {
    // Charger le compteur de messages non lus
    this.messagingService.getUnreadCount().subscribe({
      next: (response) => {
        this.unreadMessageCount = response?.unreadCount || 0;
      },
      error: (error) => {
        console.error('Erreur lors du chargement du compteur de messages:', error);
        this.unreadMessageCount = 0;
      }
    });

    // Charger le compteur de notifications non lues
    this.notificationService.getUnreadCount().subscribe({
      next: (response) => {
        this.unreadNotificationCount = response?.unreadCount || 0;
      },
      error: (error) => {
        console.error('Erreur lors du chargement du compteur de notifications:', error);
        this.unreadNotificationCount = 0;
      }
    });

    // Charger les notifications non lues pour filtrer celles liées aux dossiers
    this.notificationService.getUnreadNotifications().subscribe({
      next: (notifications) => {
        console.log('=== DEBUG: Notifications non lues reçues:', notifications);
        console.log('=== DEBUG: Nombre total de notifications non lues:', notifications.length);
        
        // Afficher tous les types de notifications reçues
        const allTypes = notifications.map(n => n.type);
        console.log('=== DEBUG: Types de notifications reçues:', allTypes);
        
        // Types de notifications liées aux dossiers
        const dossierTypes = [
          'DOSSIER_SUBMITTED',
          'DOSSIER_ASSIGNED',
          'DOSSIER_IN_REVIEW',
          'DOSSIER_APPROVED',
          'DOSSIER_REJECTED',
          'DOSSIER_UPDATE'
        ];
        
        // Compter les notifications non lues liées aux dossiers
        const dossierNotifications = notifications.filter(
          notification => {
            const isDossierType = dossierTypes.includes(notification.type);
            console.log(`=== DEBUG: Notification ${notification.id} - Type: ${notification.type}, IsDossier: ${isDossierType}`);
            return isDossierType;
          }
        );
        
        console.log('=== DEBUG: Notifications de dossiers filtrées:', dossierNotifications);
        console.log('=== DEBUG: Nombre de notifications de dossiers:', dossierNotifications.length);
        
        this.unreadDossierNotificationCount = dossierNotifications.length;
        
        console.log('=== DEBUG: unreadDossierNotificationCount mis à jour:', this.unreadDossierNotificationCount);
      },
      error: (error) => {
        console.error('Erreur lors du chargement des notifications de dossiers:', error);
        this.unreadDossierNotificationCount = 0;
      }
    });
  }

  private loadUserData() {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
      this.isStudent = this.authService.isStudent();
    });
  }

  private checkAccessAndLoadDashboard() {
    this.isLoading = true;
    this.error = null;

    // Le guard garantit déjà que l'étudiant a accès (B2 validé).
    // On charge directement les données du dashboard.
    this.studentService.checkDashboardAccess().subscribe({
      next: (access) => {
        this.dashboardAccess = access;
        if (access.canAccess) {
          this.loadFullDashboard();
        } else {
          // Cas de sécurité supplémentaire : rediriger si le guard a laissé passer par erreur
          this.router.navigate(['/onboarding'], {
            queryParams: { blocked: 'true', message: access.message }
          });
        }
      },
      error: () => {
        this.isLoading = false;
        this.loadFullDashboard(); // Charger quand même en cas d'erreur réseau temporaire
      }
    });
  }

  private loadFullDashboard() {
    // Charger les données du dashboard en parallèle
    let completedRequests = 0;
    const totalRequests = 4;

    // Charger le profil
    this.studentService.getProfile().subscribe({
      next: (data: StudentProfile) => {
        this.profile = data;
        completedRequests++;
        if (completedRequests === totalRequests) {
          this.isLoading = false;
        }
      },
      error: (error: any) => {
        console.error('Erreur lors du chargement du profil:', error);
        if (error.status === 404) {
          this.error = 'Aucun profil étudiant trouvé. Veuillez d\'abord compléter votre onboarding.';
        } else {
          this.error = 'Erreur lors du chargement de certaines données du dashboard';
        }
        completedRequests++;
        if (completedRequests === totalRequests) {
          this.isLoading = false;
        }
      }
    });

    // Charger le statut mineur
    this.studentService.checkMinorStatus().subscribe({
      next: (data: MinorStatusResponse) => {
        this.minorStatus = data;
        completedRequests++;
        if (completedRequests === totalRequests) {
          this.isLoading = false;
        }
      },
      error: (error: any) => {
        console.error('Erreur lors du chargement du statut mineur:', error);
        completedRequests++;
        if (completedRequests === totalRequests) {
          this.isLoading = false;
          this.error = 'Erreur lors du chargement de certaines données du dashboard';
        }
      }
    });

    // Charger le message d'accueil
    this.studentService.getWelcomeMessage().subscribe({
      next: (data: WelcomeMessage) => {
        this.welcomeMessage = data;
        completedRequests++;
        if (completedRequests === totalRequests) {
          this.isLoading = false;
        }
      },
      error: (error: any) => {
        console.error('Erreur lors du chargement du message d\'accueil:', error);
        completedRequests++;
        if (completedRequests === totalRequests) {
          this.isLoading = false;
          this.error = 'Erreur lors du chargement de certaines données du dashboard';
        }
      }
    });

    // Charger les données du dashboard
    this.studentService.getDashboardData().subscribe({
      next: (data: DashboardData) => {
        this.dashboardData = data;
        completedRequests++;
        if (completedRequests === totalRequests) {
          this.isLoading = false;
          // Recharger les compteurs une fois que le dashboard est chargé
          setTimeout(() => {
            this.loadUnreadCounts();
          }, 100);
          // Masquer le message d'onboarding après 10 secondes
          this.startOnboardingStatusTimer();
        }
      },
      error: (error: any) => {
        console.error('Erreur lors du chargement des données du dashboard:', error);
        completedRequests++;
        if (completedRequests === totalRequests) {
          this.isLoading = false;
          this.error = 'Erreur lors du chargement de certaines données du dashboard';
        }
      }
    });
  }

  /**
   * Redirige vers l'onboarding si l'étudiant n'a pas accès complet
   */
  goToOnboarding() {
    window.location.href = '/onboarding';
  }

  /**
   * Rafraîchit les données du dashboard
   */
  refreshDashboard() {
    this.checkAccessAndLoadDashboard();
    // Forcer le rechargement des compteurs
    setTimeout(() => {
      this.loadUnreadCounts();
    }, 500);
  }

  /**
   * Vérifie si l'étudiant est mineur
   */
  isMinor(): boolean {
    return this.minorStatus?.isMinor || false;
  }

  /**
   * Vérifie si l'étudiant a besoin d'un contact avec un agent
   */
  requiresAgentContact(): boolean {
    return this.minorStatus?.requiresAgentContact || false;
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
   * Navigue vers la page des notifications
   */
  goToNotifications(): void {
    this.router.navigate(['/student/notifications']);
  }

  /**
   * Charge le statut d'activation de la messagerie
   */
  loadMessagingStatus(): void {
    this.studentService.getMessagingStatus().subscribe({
      next: (status) => {
        this.messagingActivated = status.activated || false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement du statut de la messagerie:', error);
        this.messagingActivated = false;
      }
    });
  }

  /**
   * Gère le clic sur le bouton "Accéder" de la messagerie
   */
  goToMessaging(): void {
    if (this.messagingActivated) {
      // Messagerie déjà activée, rediriger directement
      this.router.navigate(['/messaging']);
    } else {
      // Messagerie non activée, afficher le modal
      this.showActivationModal = true;
      this.activationCode = '';
      this.activationError = null;
    }
  }

  /**
   * Ferme le modal d'activation
   */
  closeActivationModal(): void {
    this.showActivationModal = false;
    this.activationCode = '';
    this.activationError = null;
  }

  /**
   * Valide et active le code d'activation
   */
  activateMessaging(): void {
    if (!this.activationCode || this.activationCode.trim().length === 0) {
      this.activationError = 'Veuillez entrer un code d\'activation';
      return;
    }

    this.isActivating = true;
    this.activationError = null;

    this.studentService.activateMessaging(this.activationCode.trim()).subscribe({
      next: (response) => {
        this.isActivating = false;
        if (response.success) {
          this.messagingActivated = true;
          this.showActivationModal = false;
          this.activationCode = '';
          // Rediriger vers la messagerie
          this.router.navigate(['/messaging']);
        } else {
          this.activationError = response.message || 'Erreur lors de l\'activation';
        }
      },
      error: (error) => {
        this.isActivating = false;
        this.activationError = error.error?.message || error.message || 'Erreur lors de l\'activation de la messagerie';
      }
    });
  }

  /**
   * Charge les types d'institutions (structures)
   */
  loadInstitutionTypes(): void {
    this.isLoadingStructures = true;
    this.studentService.getInstitutionTypes().subscribe({
      next: (institutionTypes) => {
        console.log('Structures chargées (brutes):', JSON.stringify(institutionTypes, null, 2));
        // Normaliser les données et mapper tous les champs possibles
        this.institutionTypes = institutionTypes.map((structure: any) => {
          // Vérifier toutes les variantes possibles du nom du champ
          const websiteUrl = structure.websiteUrl 
            || structure.website_url 
            || structure.webSiteUrl 
            || structure.webSite 
            || structure.website
            || structure.url
            || '';
          const imageUrl = structure.imageUrl || structure.image_url || '';
          
          console.log(`Structure "${structure.name}":`, {
            websiteUrl: websiteUrl,
            'structure.websiteUrl': structure.websiteUrl,
            'structure.website_url': structure.website_url,
            'toutes les clés': Object.keys(structure)
          });
          
          return {
            ...structure,
            websiteUrl: websiteUrl,
            imageUrl: imageUrl
          };
        });
        console.log('Structures normalisées:', this.institutionTypes);
        this.isLoadingStructures = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des structures:', error);
        this.isLoadingStructures = false;
      }
    });
  }

  /**
   * Retourne l'URL complète de l'image d'une structure
   */
  getImageUrl(imageUrl: string | null): string {
    if (!imageUrl) {
      return '';
    }
    if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
      return imageUrl;
    }
    return `${environment.apiUrl}/admin/institution-types/images/${imageUrl}`;
  }

  /**
   * Ouvre le site web d'une structure dans un nouvel onglet
   */
  openWebsite(structure: any): void {
    console.log('openWebsite appelé pour structure:', structure);
    
    // Récupérer l'URL depuis toutes les variantes possibles
    const websiteUrl = structure?.websiteUrl 
      || structure?.website_url 
      || structure?.webSiteUrl 
      || structure?.webSite 
      || structure?.website
      || structure?.url
      || '';
    
    console.log('URL extraite:', websiteUrl);
    console.log('Toutes les clés de la structure:', Object.keys(structure));
    console.log('Structure complète:', JSON.stringify(structure, null, 2));
    
    if (!websiteUrl || websiteUrl.trim() === '') {
      console.warn('URL vide pour la structure:', structure?.name);
      alert('Aucun lien disponible pour cette structure');
      return;
    }
    
    // Ouvrir le lien tel quel, sans aucune modification
    console.log('Ouverture du lien:', websiteUrl);
    window.open(websiteUrl, '_blank', 'noopener,noreferrer');
  }

  /**
   * Vérifie si le message d'onboarding a déjà été masqué
   */
  private checkOnboardingStatusDismissed(): void {
    const dismissed = localStorage.getItem(this.ONBOARDING_STATUS_KEY);
    if (dismissed === 'true') {
      this.showOnboardingStatus = false;
    }
  }

  /**
   * Démarre le timer pour masquer le message d'onboarding après 10 secondes
   */
  private startOnboardingStatusTimer(): void {
    // Vérifier si le message a déjà été masqué précédemment
    const dismissed = localStorage.getItem(this.ONBOARDING_STATUS_KEY);
    if (dismissed === 'true') {
      this.showOnboardingStatus = false;
      return;
    }

    // Afficher le message seulement si ce n'est pas la première fois
    this.showOnboardingStatus = true;

    // Réinitialiser le timer si un existe déjà
    if (this.onboardingStatusTimeout) {
      clearTimeout(this.onboardingStatusTimeout);
    }
    
    // Masquer le message après 10 secondes et enregistrer dans localStorage
    this.onboardingStatusTimeout = setTimeout(() => {
      this.showOnboardingStatus = false;
      localStorage.setItem(this.ONBOARDING_STATUS_KEY, 'true');
    }, 10000); // 10 secondes
  }
}
