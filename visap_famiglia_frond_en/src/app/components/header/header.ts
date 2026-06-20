import { Component, OnInit } from '@angular/core';
import { RouterModule, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';
import { SseNotificationService } from '../../services/sse-notification.service';
import { environment } from '../../../environments/environment';
import { NewsTickerComponent } from '../news-ticker/news-ticker';

interface NavItem {
  text: string;
  url: string;
  fragment?: string;
}

const DEFAULT_NAV_ITEMS: NavItem[] = [
  { text: 'Accueil',          url: '/' },
  { text: 'Services',         url: '/', fragment: 'services' },
  // V2 : { text: 'Blog & Actualités', url: '/blog' },
  // V2 : { text: 'Médiathèque',       url: '/mediatheque' },
  // V2 : { text: 'Codice Fiscale',    url: '/codice-fiscale' },
  // V2 : { text: 'Zio Fabrizio',      url: '/zio-fabrizio' },
  { text: 'VisApp TOLCs',     url: '/tolcs' },
  { text: 'Visa Premium',     url: '/visa-premium' }
];

@Component({
  selector: 'app-header',
  imports: [RouterModule, CommonModule, NewsTickerComponent],
  templateUrl: './header.html',
  styleUrl: './header.css'
})
export class HeaderComponent implements OnInit {
  isLoggedIn = false;
  currentUser: any = null;
  isAdmin = false;
  isAgent = false;
  isStudent = false;
  isParent = false;
  isGuarantor = false;

  navItems: NavItem[] = DEFAULT_NAV_ITEMS;
  navOpen       = false;
  unreadCount   = 0;

  constructor(
    private authService: AuthService,
    private router: Router,
    private http: HttpClient,
    public  sseNotif: SseNotificationService
  ) {}


  ngOnInit() {
    // Écouter les changements d'état de connexion
    this.authService.currentUser$.subscribe(user => {
      this.isLoggedIn   = !!user;
      this.currentUser  = user;
      this.isAdmin      = this.authService.isAdmin();
      this.isAgent      = this.authService.isAgent();
      this.isStudent    = this.authService.isStudent();
      this.isParent     = this.authService.isParent();
      this.isGuarantor  = this.authService.isGuarantor();
    });

    // Abonnement au compteur de notifications non lues (badge)
    this.sseNotif.unreadCount$.subscribe(count => this.unreadCount = count);

    // Charger les items de navigation depuis l'API
    this.http.get<Record<string, string>>(`${environment.apiUrl}/reference/site-config/navbar`)
      .subscribe({
        next: (config) => {
          const items: NavItem[] = [];
          for (let i = 1; i <= 20; i++) {
            const text = config[`navbar.item.${i}.text`];
            const rawUrl = config[`navbar.item.${i}.url`];
            if (text && rawUrl) {
              // Detecter les URLs avec ancre : "/#section" → url="/", fragment="section"
              const anchorMatch = rawUrl.match(/^(\/[^#]*)#(.+)$/);
              if (anchorMatch) {
                items.push({ text, url: anchorMatch[1] || '/', fragment: anchorMatch[2] });
              } else {
                items.push({ text, url: rawUrl });
              }
            }
          }
          if (items.length > 0) {
            this.navItems = items;
          }
        },
        error: () => { /* Fallback silencieux sur les valeurs par défaut */ }
      });
  }

  toggleNav() {
    this.navOpen = !this.navOpen;
  }

  closeNav() {
    this.navOpen = false;
  }

  navigateTo(item: NavItem) {
    this.closeNav();
    if (item.fragment) {
      // Si on est deja sur la page d'accueil, scroller directement
      if (this.router.url === '/' || this.router.url.startsWith('/#')) {
        const el = document.getElementById(item.fragment);
        if (el) {
          el.scrollIntoView({ behavior: 'smooth' });
          return;
        }
      }
      // Sinon naviguer vers la page d'accueil puis scroller
      this.router.navigate([item.url], { fragment: item.fragment }).then(() => {
        setTimeout(() => {
          const el = document.getElementById(item.fragment!);
          if (el) {
            el.scrollIntoView({ behavior: 'smooth' });
          }
        }, 300);
      });
    } else {
      this.router.navigate([item.url]);
    }
  }

  logout() {
    this.authService.logout();
    this.closeNav();
  }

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

  onMobileAuthSelect(event: Event) {
    const select = event.target as HTMLSelectElement;
    const value = select.value;

    if (value && value.startsWith('/')) {
      this.router.navigate([value]);
    }

    // Réinitialiser le select
    select.value = '';
  }
}
