import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-parent-nav',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <nav class="parent-nav">
      <div class="nav-container">
        <!-- Logo et titre — clique pour retourner à l'accueil du site -->
        <div class="nav-brand">
          <a routerLink="/" class="brand-link">
            <img class="brand-logo" src="logo.png" alt="VisApp Famiglia">
            <i class="fas fa-home"></i>
            <span>VisApp Famiglia</span>
          </a>
        </div>

        <!-- Navigation principale -->
        <div class="nav-menu">
          <a routerLink="/" class="nav-link home-link" title="Page d'accueil du site">
            <i class="fas fa-globe"></i>
            <span>Accueil</span>
          </a>

          <a routerLink="/parent/dashboard" routerLinkActive="active" class="nav-link">
            <i class="fas fa-tachometer-alt"></i>
            <span>Mon espace</span>
          </a>

          <a routerLink="/parent/children" routerLinkActive="active" class="nav-link">
            <i class="fas fa-users"></i>
            <span>Mes Enfants</span>
          </a>

          <a routerLink="/parent/dossiers" routerLinkActive="active" class="nav-link">
            <i class="fas fa-folder-open"></i>
            <span>Dossiers</span>
          </a>

          <a routerLink="/parent/profile" routerLinkActive="active" class="nav-link">
            <i class="fas fa-user-cog"></i>
            <span>Mon Profil</span>
          </a>
        </div>

        <!-- Actions de navigation -->
        <div class="nav-actions">
          <!-- Avatar cliquable → profil -->
          <a routerLink="/parent/profile" class="nav-user-link" title="Accéder à mon profil">
            <div class="user-avatar">
              <i class="fas fa-user-circle"></i>
            </div>
            <div class="user-details">
              <span class="user-name">{{ currentUser?.firstName }} {{ currentUser?.lastName }}</span>
              <span class="user-role">Parent</span>
            </div>
          </a>

          <!-- Bouton desktop -->
          <button class="btn btn-outline-secondary desktop-logout" (click)="logout()">
            <i class="fas fa-sign-out-alt"></i>
            Déconnexion
          </button>

          <!-- Select mobile -->
          <select class="mobile-action-select" (change)="onMobileActionSelect($event)">
            <option value="">Actions...</option>
            <option value="/parent/dashboard">Mon espace</option>
            <option value="/parent/children">Mes Enfants</option>
            <option value="/parent/dossiers">Suivi des dossiers</option>
            <option value="/parent/profile">Mon Profil</option>
            <option value="/">Accueil du site</option>
            <option value="logout">Déconnexion</option>
          </select>
        </div>
      </div>
    </nav>
  `,
  styleUrls: ['./parent-nav.css']
})
export class ParentNavComponent implements OnInit {
  currentUser: any = null;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
    });
  }

  isActiveRoute(route: string): boolean {
    return this.router.url.startsWith(route);
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/']);
  }

  /**
   * Gère la sélection d'action dans le menu mobile
   */
  onMobileActionSelect(event: Event) {
    const select = event.target as HTMLSelectElement;
    const value = select.value;
    
    if (value === 'logout') {
      this.logout();
    } else if (value && value.startsWith('/')) {
      this.router.navigate([value]);
    }
    
    // Réinitialiser le select
    select.value = '';
  }
}
