import { Component, OnInit, OnDestroy } from '@angular/core';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { AuthService, UserDto } from '../../services/auth.service';
import { Observable, Subscription } from 'rxjs';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-hero',
  imports: [RouterModule, CommonModule],
  templateUrl: './hero.html',
  styleUrl: './hero.css'
})
export class HeroComponent implements OnInit, OnDestroy {
  currentUser$: Observable<UserDto | null>;
  isAuthenticated = false;
  currentUser: UserDto | null = null;
  private userSubscription?: Subscription;

  // Propriétés réactives pour le template
  welcomeMessage = 'Votre avenir en Italie commence ici';
  descriptionMessage = 'Simplifiez votre processus d\'immigration étudiant avec VisApp Famiglia. Nous vous guidons à chaque étape, de la recherche d\'université jusqu\'à l\'obtention de votre visa.';
  actionButtons: { text: string; route: string; class: string }[] = [
    { text: 'Commencer', route: '/register', class: 'btn-primary' },
    { text: 'En savoir plus', route: '/features', class: 'btn-secondary' }
  ];

  // Config hero chargée depuis l'API (valeurs par défaut identiques ci-dessus)
  heroConfig: Record<string, string> = {};
  heroBtn1Text = 'Commencer';
  heroBtn2Text = 'En savoir plus';

  // Badge, tagline et logo — configurables depuis l'admin
  badgeText = 'VISAPP FAMIGLIA';
  tagline   = "POWERED BY YONK'S LABS™";
  logoUrl   = '/favicon.ico';

  constructor(private authService: AuthService, private http: HttpClient) {
    this.currentUser$ = this.authService.currentUser$;
  }

  ngOnInit() {
    // Charger la configuration hero depuis l'API (non bloquant, fallback intégré)
    this.http.get<Record<string, string>>(`${environment.apiUrl}/reference/site-config/hero`)
      .subscribe({
        next: (config) => {
          this.heroConfig   = config;
          this.heroBtn1Text = config['hero.btn1.text'] || this.heroBtn1Text;
          this.heroBtn2Text = config['hero.btn2.text'] || this.heroBtn2Text;
          this.badgeText    = config['hero.badge.text'] || this.badgeText;
          this.tagline      = config['hero.tagline']    || this.tagline;
          this.logoUrl      = config['hero.logo.url']   || this.logoUrl;
          // Mettre à jour titre et description seulement si l'utilisateur n'est pas connecté
          if (!this.isAuthenticated) {
            this.welcomeMessage     = config['hero.title']       || this.welcomeMessage;
            this.descriptionMessage = config['hero.description'] || this.descriptionMessage;
          }
          this.updateContent();
        },
        error: () => { /* Fallback silencieux sur les valeurs par défaut */ }
      });

    this.userSubscription = this.currentUser$.subscribe(user => {
      this.isAuthenticated = !!user;
      this.currentUser = user;
      this.updateContent();
    });
  }

  ngOnDestroy() {
    if (this.userSubscription) {
      this.userSubscription.unsubscribe();
    }
  }

  private updateContent() {
    this.welcomeMessage = this.getWelcomeMessage();
    this.descriptionMessage = this.getDescriptionMessage();
    this.actionButtons = this.getActionButtons();
  }

  getWelcomeMessage(): string {
    if (!this.currentUser) return 'Votre avenir en Italie commence ici';

    const firstName = this.currentUser.firstName || this.getDefaultName();

    if (this.authService.isStudent()) {
      return `Bienvenue ${firstName} ! Votre parcours vers l'Italie vous attend`;
    } else if (this.authService.isParent()) {
      return `Bienvenue ${firstName} ! Accompagnez votre enfant dans son projet italien`;
    } else if (this.authService.isGuarantor()) {
      return `Bienvenue ${firstName} ! Votre soutien fait la différence`;
    } else if (this.authService.isAgent()) {
      return `Bienvenue ${firstName} ! Gérez efficacement les dossiers étudiants`;
    } else if (this.authService.isAdmin()) {
      return `Bienvenue ${firstName} ! Tableau de bord administrateur`;
    }

    return `Bienvenue ${firstName} !`;
  }

  getDescriptionMessage(): string {
    if (!this.isAuthenticated) {
      return 'Simplifiez votre processus d\'immigration étudiant avec VisApp Famiglia. Nous vous guidons à chaque étape, de la recherche d\'université jusqu\'à l\'obtention de votre visa.';
    }

    if (this.authService.isStudent()) {
      return 'Accédez à votre tableau de bord pour suivre votre dossier, uploader vos documents et communiquer avec nos agents.';
    } else if (this.authService.isParent()) {
      return 'Suivez le parcours de votre enfant, consultez ses documents et restez informé de l\'avancement de son dossier.';
    } else if (this.authService.isGuarantor()) {
      return 'Gérez vos engagements de garantie et suivez les dossiers pour lesquels vous vous êtes porté garant.';
    } else if (this.authService.isAgent()) {
      return 'Gérez efficacement les dossiers étudiants, validez les documents et accompagnez les étudiants dans leur démarche.';
    } else if (this.authService.isAdmin()) {
      return 'Supervisez l\'ensemble de la plateforme, gérez les utilisateurs et analysez les statistiques du système.';
    }

    return 'Accédez à votre espace personnel pour gérer votre compte et vos informations.';
  }

  getActionButtons(): { text: string; route: string; class: string }[] {
    if (!this.isAuthenticated) {
      return [
        { text: this.heroBtn1Text, route: '/register', class: 'btn-primary' },
        { text: this.heroBtn2Text, route: '/features', class: 'btn-secondary' }
      ];
    }

    if (this.authService.isStudent()) {
      return [
        { text: 'Mon Tableau de Bord', route: '/student/dashboard', class: 'btn-primary' },
        { text: 'Mes Documents', route: '/student/documents', class: 'btn-secondary' }
      ];
    } else if (this.authService.isParent()) {
      return [
        { text: 'Mes Enfants', route: '/parent/children', class: 'btn-primary' },
        { text: 'Suivi des Dossiers', route: '/parent/dossiers', class: 'btn-secondary' }
      ];
    } else if (this.authService.isGuarantor()) {
      return [
        { text: 'Tableau de Bord', route: '/guarantor/dashboard', class: 'btn-primary' },
        { text: 'Mon Profil', route: '/guarantor/profile', class: 'btn-secondary' }
      ];
    } else if (this.authService.isAgent()) {
      return [
        { text: 'Tableau de Bord', route: '/agent', class: 'btn-primary' },
        { text: 'Dossiers', route: '/agent', class: 'btn-secondary' }
      ];
    } else if (this.authService.isAdmin()) {
      return [
        { text: 'Administration', route: '/admin', class: 'btn-primary' },
        { text: 'Gestion Utilisateurs', route: '/admin/students', class: 'btn-secondary' }
      ];
    }

    return [
      { text: 'Mon Profil', route: '/profile', class: 'btn-primary' },
      { text: 'Paramètres', route: '/settings', class: 'btn-secondary' }
    ];
  }

  private getDefaultName(): string {
    if (this.authService.isStudent()) return 'Étudiant';
    if (this.authService.isParent()) return 'Parent';
    if (this.authService.isGuarantor()) return 'Garant';
    if (this.authService.isAgent()) return 'Agent';
    if (this.authService.isAdmin()) return 'Administrateur';
    return 'Utilisateur';
  }
}
