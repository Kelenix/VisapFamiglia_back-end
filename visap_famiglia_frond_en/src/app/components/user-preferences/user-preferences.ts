import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PreferencesService, UserPreferences } from '../../services/preferences.service';

/**
 * Composant réutilisable de gestion des préférences utilisateur
 * (notifications email/SMS/push, thème, langue).
 * Intégrable dans n'importe quelle page profil.
 */
@Component({
  selector: 'app-user-preferences',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="preferences-section">
      <h2><i class="fas fa-sliders-h"></i> Préférences</h2>

      <div *ngIf="success" class="pref-success">
        <i class="fas fa-check-circle"></i> {{ success }}
      </div>
      <div *ngIf="error" class="pref-error">
        <i class="fas fa-exclamation-triangle"></i> {{ error }}
      </div>

      <div *ngIf="loading" class="pref-loading">
        <i class="fas fa-spinner fa-spin"></i> Chargement…
      </div>

      <form *ngIf="!loading && prefs" (ngSubmit)="save()">
        <h3 class="pref-subtitle">Notifications</h3>

        <label class="pref-toggle">
          <input type="checkbox" name="emailNotifications" [(ngModel)]="prefs.emailNotifications" [disabled]="saving" />
          <span>Notifications par email</span>
        </label>

        <label class="pref-toggle">
          <input type="checkbox" name="smsNotifications" [(ngModel)]="prefs.smsNotifications" [disabled]="saving" />
          <span>Notifications par SMS</span>
        </label>

        <label class="pref-toggle">
          <input type="checkbox" name="pushNotifications" [(ngModel)]="prefs.pushNotifications" [disabled]="saving" />
          <span>Notifications dans l'application</span>
        </label>

        <h3 class="pref-subtitle">Affichage</h3>

        <div class="form-group">
          <label for="pref-theme">Thème</label>
          <select id="pref-theme" name="theme" class="form-control" [(ngModel)]="prefs.theme" [disabled]="saving">
            <option value="light">Clair</option>
            <option value="dark">Sombre</option>
          </select>
        </div>

        <div class="form-group">
          <label for="pref-language">Langue</label>
          <select id="pref-language" name="language" class="form-control" [(ngModel)]="prefs.language" [disabled]="saving">
            <option value="fr">Français</option>
            <option value="en">English</option>
            <option value="it">Italiano</option>
          </select>
        </div>

        <button type="submit" class="btn btn-primary" [disabled]="saving">
          <i class="fas fa-spinner fa-spin" *ngIf="saving"></i>
          <i class="fas fa-save" *ngIf="!saving"></i>
          {{ saving ? 'Enregistrement…' : 'Enregistrer mes préférences' }}
        </button>
      </form>
    </div>
  `,
  styleUrls: ['./user-preferences.css']
})
export class UserPreferencesComponent implements OnInit {
  prefs: UserPreferences | null = null;
  loading = true;
  saving = false;
  error: string | null = null;
  success: string | null = null;

  constructor(private preferencesService: PreferencesService) {}

  ngOnInit() {
    this.load();
  }

  load() {
    this.loading = true;
    this.error = null;
    this.preferencesService.getMyPreferences().subscribe({
      next: (prefs) => {
        this.prefs = prefs;
        this.loading = false;
      },
      error: () => {
        // Valeurs par défaut en cas d'échec, l'utilisateur peut quand même enregistrer
        this.prefs = {
          emailNotifications: true,
          smsNotifications: false,
          pushNotifications: true,
          theme: 'light',
          language: 'fr'
        };
        this.loading = false;
      }
    });
  }

  save() {
    if (this.saving || !this.prefs) return;
    this.saving = true;
    this.error = null;
    this.success = null;

    this.preferencesService.updateMyPreferences(this.prefs).subscribe({
      next: (updated) => {
        this.prefs = updated;
        this.saving = false;
        this.success = 'Préférences enregistrées avec succès.';
        setTimeout(() => this.success = null, 5000);
      },
      error: (err) => {
        this.saving = false;
        this.error = err?.error?.error || err?.error?.message || 'Erreur lors de l\'enregistrement des préférences.';
      }
    });
  }
}
