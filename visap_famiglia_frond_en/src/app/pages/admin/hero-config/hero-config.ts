import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

interface HeroForm {
  'hero.title':          string;
  'hero.description':    string;
  'hero.badge.text':     string;
  'hero.tagline':        string;
  'hero.logo.url':       string;
  'hero.btn1.text':      string;
  'hero.btn2.text':      string;
  'social.whatsapp.url': string;
}

interface NavItem {
  text: string;
  url: string;
}

@Component({
  selector: 'app-hero-config',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './hero-config.html',
  styleUrl: './hero-config.css'
})
export class HeroConfigComponent implements OnInit {
  isLoading       = true;
  isSaving        = false;
  isNavSaving     = false;
  isTickerSaving  = false;
  isUploadingLogo = false;

  success:          string | null = null;
  error:            string | null = null;
  navSuccess:       string | null = null;
  navError:         string | null = null;
  tickerSuccess:    string | null = null;
  tickerError:      string | null = null;
  logoUploadError:  string | null = null;
  logoUploadSuccess: string | null = null;

  // Ticker
  tickerVisible    = 'true';
  tickerBadgeText  = 'ACTU FLASH';
  tickerBadgeColor = '#f59e0b';
  tickerItems: string[] = [''];             // rétrocompatibilité
  tickerItemsFull: { text: string; url: string }[] = [{ text: '', url: '' }];

  heroForm: HeroForm = {
    'hero.title':          '',
    'hero.description':    '',
    'hero.badge.text':     '',
    'hero.tagline':        '',
    'hero.logo.url':       '',
    'hero.btn1.text':      '',
    'hero.btn2.text':      '',
    'social.whatsapp.url': ''
  };

  navItems: NavItem[] = [
    { text: 'Accueil',           url: '/' },
    { text: 'Services',          url: '/services' },
    { text: 'Blog & Actualités', url: '/blog' },
    { text: 'Médiathèque',       url: '/mediatheque' },
    { text: 'Codice Fiscale',    url: '/codice-fiscale' },
    { text: 'Zio Fabrizio',      url: '/zio-fabrizio' },
    { text: 'VisApp TOLCs',      url: '/tolcs' },
    { text: 'Visa Premium',      url: '/visa-premium' }
  ];

  constructor(private http: HttpClient) {}

  ngOnInit() {
    // Charger config hero + social (le GET /hero renvoie aussi social.*)
    this.http.get<Record<string, string>>(`${environment.apiUrl}/reference/site-config/hero`)
      .subscribe({
        next: (config) => {
          this.heroForm['hero.title']          = config['hero.title']          || '';
          this.heroForm['hero.description']    = config['hero.description']    || '';
          this.heroForm['hero.badge.text']     = config['hero.badge.text']     || 'VISAPP FAMIGLIA';
          this.heroForm['hero.tagline']        = config['hero.tagline']        || "POWERED BY YONK'S LABS™";
          this.heroForm['hero.logo.url']       = config['hero.logo.url']       || '/favicon.ico';
          this.heroForm['hero.btn1.text']      = config['hero.btn1.text']      || '';
          this.heroForm['hero.btn2.text']      = config['hero.btn2.text']      || '';
          this.heroForm['social.whatsapp.url'] = config['social.whatsapp.url'] || config['hero.whatsapp.url'] || '';
          this.isLoading = false;
        },
        error: () => {
          this.error = 'Impossible de charger la configuration.';
          this.isLoading = false;
        }
      });

    // Charger config ticker
    this.http.get<Record<string, string>>(`${environment.apiUrl}/reference/site-config/ticker`)
      .subscribe({
        next: (config) => {
          this.tickerVisible    = config['ticker.visible']    || 'true';
          this.tickerBadgeText  = config['ticker.badge.text']  || 'ACTU FLASH';
          this.tickerBadgeColor = config['ticker.badge.color'] || '#f59e0b';
          const items: { text: string; url: string }[] = [];
          for (let i = 1; i <= 10; i++) {
            const text = config[`ticker.item.${i}.text`];
            const url  = config[`ticker.item.${i}.url`] || '';
            if (text?.trim()) items.push({ text, url });
          }
          this.tickerItemsFull = items.length ? items : [{ text: '', url: '' }];
        },
        error: () => {}
      });

    // Charger config navbar
    this.http.get<Record<string, string>>(`${environment.apiUrl}/reference/site-config/navbar`)
      .subscribe({
        next: (config) => {
          const items: NavItem[] = [];
          for (let i = 1; i <= 8; i++) {
            const text = config[`navbar.item.${i}.text`];
            const url  = config[`navbar.item.${i}.url`];
            if (text !== undefined && url !== undefined) {
              items.push({ text, url });
            }
          }
          if (items.length > 0) {
            this.navItems = items;
          }
        },
        error: () => { /* Fallback silencieux sur les valeurs par défaut */ }
      });
  }

  addTickerItem()    { if (this.tickerItemsFull.length < 10) this.tickerItemsFull.push({ text: '', url: '' }); }
  removeTickerItem(i: number) { this.tickerItemsFull.splice(i, 1); if (!this.tickerItemsFull.length) this.tickerItemsFull = [{ text: '', url: '' }]; }

  saveTicker() {
    this.isTickerSaving = true;
    this.tickerSuccess  = null;
    this.tickerError    = null;

    const payload: Record<string, string> = {
      'ticker.visible':    this.tickerVisible,
      'ticker.badge.text':  this.tickerBadgeText,
      'ticker.badge.color': this.tickerBadgeColor,
    };

    for (let i = 1; i <= 10; i++) {
      const item = this.tickerItemsFull[i - 1];
      payload[`ticker.item.${i}.text`] = item?.text?.trim() || '';
      payload[`ticker.item.${i}.url`]  = item?.url?.trim()  || '';
    }

    this.http.put(`${environment.apiUrl}/admin/site-config/ticker`, payload)
      .subscribe({
        next: () => {
          this.isTickerSaving = false;
          this.tickerSuccess  = 'Bandeau sauvegardé avec succès.';
          setTimeout(() => this.tickerSuccess = null, 4000);
        },
        error: (err) => {
          this.isTickerSaving = false;
          this.tickerError = err?.error?.message || 'Erreur lors de la sauvegarde du bandeau.';
        }
      });
  }

  onLogoFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (!input.files?.length) return;

    const file = input.files[0];
    this.logoUploadError   = null;
    this.logoUploadSuccess = null;

    // Validation taille côté client
    if (file.size > 5_000_000) {
      this.logoUploadError = 'Le fichier dépasse 5 MB.';
      return;
    }

    const formData = new FormData();
    formData.append('file', file);

    this.isUploadingLogo = true;
    this.http.post<{ url: string }>(`${environment.apiUrl}/admin/site-config/upload-logo`, formData)
      .subscribe({
        next: (res) => {
          this.isUploadingLogo = false;
          this.heroForm['hero.logo.url'] = res.url;
          this.logoUploadSuccess = 'Logo uploadé avec succès.';
          setTimeout(() => this.logoUploadSuccess = null, 4000);
          // Réinitialiser l'input
          input.value = '';
        },
        error: (err) => {
          this.isUploadingLogo = false;
          this.logoUploadError = err?.error?.error || 'Erreur lors de l\'upload.';
        }
      });
  }

  saveHero() {
    this.isSaving = true;
    this.success  = null;
    this.error    = null;

    // Le PUT /hero accepte maintenant les clés hero.* et social.*
    const payload: Record<string, string> = {
      'hero.title':          this.heroForm['hero.title'],
      'hero.description':    this.heroForm['hero.description'],
      'hero.badge.text':     this.heroForm['hero.badge.text'],
      'hero.tagline':        this.heroForm['hero.tagline'],
      'hero.logo.url':       this.heroForm['hero.logo.url'],
      'hero.btn1.text':      this.heroForm['hero.btn1.text'],
      'hero.btn2.text':      this.heroForm['hero.btn2.text'],
      'social.whatsapp.url': this.heroForm['social.whatsapp.url']
    };

    this.http.put<Record<string, string>>(
      `${environment.apiUrl}/admin/site-config/hero`,
      payload
    ).subscribe({
      next: () => {
        this.isSaving = false;
        this.success  = 'Configuration hero et WhatsApp sauvegardée avec succès.';
        setTimeout(() => this.success = null, 4000);
      },
      error: (err) => {
        this.isSaving = false;
        this.error = err?.error?.message || 'Erreur lors de la sauvegarde.';
      }
    });
  }

  saveNavbar() {
    this.isNavSaving = true;
    this.navSuccess  = null;
    this.navError    = null;

    const payload: Record<string, string> = {};
    this.navItems.forEach((item, index) => {
      payload[`navbar.item.${index + 1}.text`] = item.text;
      payload[`navbar.item.${index + 1}.url`]  = item.url;
    });

    this.http.put<Record<string, string>>(
      `${environment.apiUrl}/admin/site-config/navbar`,
      payload
    ).subscribe({
      next: () => {
        this.isNavSaving = false;
        this.navSuccess  = 'Navigation sauvegardée avec succès.';
        setTimeout(() => this.navSuccess = null, 4000);
      },
      error: (err) => {
        this.isNavSaving = false;
        this.navError = err?.error?.message || 'Erreur lors de la sauvegarde de la navigation.';
      }
    });
  }
}
